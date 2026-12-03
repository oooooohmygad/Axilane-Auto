package com.axilane.auto.core

import android.content.Context
import com.shilapi.xcertplay.mfi.LocalMfiAuthenticationClient
import java.io.File

/**
 * Stages an accessory identity from the APK assets into the private directory the
 * CarPlay protocol stack reads.
 *
 * The stack loads `offline-mfi/identity.pk8` plus `certificate.p7b` from
 * `noBackupFilesDir`, never from assets directly, so a bundled identity has to be
 * copied once on first launch. Files are written mode-private and are never backed up.
 *
 * An identity is only staged when BOTH files are present in assets:
 * `certificate.p7b` alone cannot sign a challenge, so a half-populated directory is
 * removed rather than left for the stack to fail on later.
 */
object IdentityInstaller {
    private const val ASSET_DIR = "mfi"
    private const val CERTIFICATE = "certificate.p7b"
    private const val PRIVATE_KEY = "identity.pk8"

    /** Asset names this build understands. `leaf.cer` is carried for reference only. */
    private val required = listOf(CERTIFICATE, PRIVATE_KEY)

    /**
     * @return the directory holding a usable identity, or null when this build has none.
     */
    fun stage(context: Context): File? {
        val target = File(context.noBackupFilesDir, LocalMfiAuthenticationClient.DIRECTORY)
        val assets = context.assets

        val available = required.all { name ->
            runCatching { assets.open("$ASSET_DIR/$name").use { it.read() } }.isSuccess
        }
        if (!available) {
            // Never leave a partial identity behind: the stack treats a present-but-broken
            // directory as a hard failure instead of falling back to generated pairing.
            target.deleteRecursively()
            return null
        }

        target.mkdirs()
        required.forEach { name ->
            val dest = File(target, name)
            assets.open("$ASSET_DIR/$name").use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            dest.setReadable(false, false)
            dest.setReadable(true, true)
            dest.setWritable(false, false)
            dest.setWritable(true, true)
        }

        // Optional leaf certificate, used only for diagnostics.
        runCatching {
            assets.open("$ASSET_DIR/leaf.cer").use { input ->
                File(target, "leaf.cer").outputStream().use { out -> input.copyTo(out) }
            }
        }

        return target
    }

    /** True when this APK ships an identity, used to explain the state on screen. */
    fun hasBundledIdentity(context: Context): Boolean =
        required.all { name ->
            runCatching { context.assets.open("$ASSET_DIR/$name").use { it.read() } }.isSuccess
        }
}
