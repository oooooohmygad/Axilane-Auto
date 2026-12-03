import java.io.File

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}


// Local-only accessory identity. CI and ordinary builds ship none, and the app still
// compiles and runs: without it the protocol stack simply cannot authenticate.
//
// Set AXILANE_AUTO_MFI_DIR to a directory containing identity.pk8 (PKCS8 EC private
// key) and certificate.p7b (Apple accessory certificate). The files are copied into
// assets/mfi/ so IdentityInstaller can stage them into noBackupFilesDir at runtime.
// Never commit or publish them.
val mfiAssets = layout.buildDirectory.dir("mfi-assets").get().asFile
val mfiSource = providers.environmentVariable("AXILANE_AUTO_MFI_DIR").orNull?.let(::file)
if (mfiSource != null) {
    require(mfiSource.isDirectory) { "AXILANE_AUTO_MFI_DIR is not a directory: $mfiSource" }
    listOf("identity.pk8", "certificate.p7b").forEach {
        require(File(mfiSource, it).isFile) { "Missing $it in AXILANE_AUTO_MFI_DIR" }
    }
    // assets.srcDir points at the assets ROOT, so identity files must sit under mfi/.
    val mfiTarget = File(mfiAssets, "mfi").apply { mkdirs() }
    listOf("identity.pk8", "certificate.p7b", "leaf.cer").forEach { name ->
        val src = File(mfiSource, name)
        if (src.isFile) src.copyTo(File(mfiTarget, name), overwrite = true)
    }
}
android {
    namespace = "com.axilane.auto"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.axilane.auto"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "1.0.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val revision = providers.environmentVariable("GITHUB_SHA").orNull?.take(12)?.takeIf { it.matches(Regex("[0-9a-f]{12}")) } ?: "local"
        buildConfigField("String", "SOURCE_REVISION", "\"$revision\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    sourceSets.getByName("main").assets.srcDir(mfiAssets)
}

dependencies {
    implementation(project(":axilane-carplay"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material:material-icons-core:1.7.8")
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
