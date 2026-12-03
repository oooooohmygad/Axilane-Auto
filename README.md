# Axilane Auto

**车机端 CarPlay 接收应用。** 装在 Android 车机上，接收 iPhone 的画面并显示在本机屏幕，触控回传给手机。

与手机端 [Axilane](https://github.com/oooooohmygad/Axilane) 共用同一套品牌：石墨底色、电蓝与柔青双轨的 AX 标记、系统无衬线排版。设计规范见 [DESIGN.md](DESIGN.md)。

![Axilane Auto 标识](Branding/Axilane-Auto/identity.svg)

## 车机端效果参考

比亚迪 DiLink 车机上的实际运行画面（参考实现 DiPlay，1920×1080 实机截图）：

![车机主页](docs/screenshots/diplay-home.png)

*主页：左侧连接状态与入口，中间主卡片。1920×1080 原生分辨率。*

![CarPlay 画面](docs/screenshots/diplay-carplay.png)

*CarPlay 完整投射到车机屏幕。这是车机端应用的核心成果。*

![设置页](docs/screenshots/diplay-settings.png)

*设置页：连接、显示、音频、导航、车辆、诊断分组。*

## 技术架构

车机端要做的事是把 iPhone 的 CarPlay 接过来。这需要一整套 Apple 私有协议：

```
iPhone ──AirPlay/CarPlay──► Android 车机
         Wi-Fi Direct / 热点 / USB
```

Axilane Auto 复用 [DiPlay](https://github.com/shihabal3amri/DiPlay) 的协议栈（GPL-3.0），以独立 Gradle 模块 `diplay/shared` 引入：

| 层 | 内容 | 行数 |
|---|---|---|
| AirPlay 协议栈 | RTSP 握手、SRP-6a 配对、ChaCha20 加密、H.264/HEVC 解码、HID 输入 | 8,237 |
| MFi 认证 | 本地/远程配件身份认证、IAP2 隧道 | 1,124 |
| 传输层 | USB、Wi-Fi Direct、NCM 网桥、iAP2 链路 | 9,838 |
| 网络层 | 车机热点、同一局域网、Bonjour、信道选择 | 8,431 |
| BYD 特化 | 仪表导航、HUD 引导、车速/电池/胎压 | 8,528 |
| 媒体与编排 | 音视频管线、会话控制 | 13,181 |

合计约 **4.9 万行**协议代码（含 BYD 特化）。Axilane Auto 自己的品牌层与 UI 在这之上。

## 设计要点

- **深色为默认。** 车机装在夜间车厢，浅色只用于白天强光。
- **青色只用来说明"正在流动的东西"**：已连接、传输中、当前选中。
- **状态不靠颜色单独表意**，每个状态点旁都有文字。
- **正文不小于 14 sp**，触控目标不小于 48 dp。
- **启动序列 900 ms**，冷启动播一次，Reduce Motion 时跳过编排。

![启动动画](Branding/Axilane-Auto/startup.svg)

## 构建

需要 JDK 21、Android SDK 37（API 37.0）与 NDK 28.2。

```sh
cd android
./gradlew :app:assembleDebug
```

产物在 `android/app/build/outputs/apk/debug/app-debug.apk`。

## MFi 身份

协议栈需要配件认证材料（`certificate.p7b`、`leaf.cer`、`private.x963`）。这些**不进入 Git**，构建时由本地目录或 CI Secrets 提供。没有身份仍可编译，但无法建立真实 CarPlay 会话。

## 来源与许可

协议栈来自 [DiPlay](https://github.com/shihabal3amri/DiPlay)，GPL-3.0，全文见 [LICENSE-DiPlay-GPL-3.0.txt](diplay/LICENSE-DiPlay-GPL-3.0.txt)。原作者 shihabal3amri 及贡献者的版权与许可声明保留。DiPlay 基于 [xcertplay](https://github.com/shilapi/xcertplay)，UI 参考 [DiAuto](https://github.com/shihabal3amri/DiAuto)（AGPL-3.0）。

品牌一致性思路参考 [Impeccable](https://github.com/pbakaus/impeccable)，文档结构参考 [Awesome DESIGN.md](https://github.com/VoltAgent/awesome-design-md)。

本项目为 [Axilane](https://github.com/oooooohmygad/Axilane) 体系的车机端组件。

**不是 Apple 认证产品。** 其中的配件身份来自公开固件提取，并非为 Axilane Auto 签发。部分车机仍可能卡顿或无法应用图标大小设置。
