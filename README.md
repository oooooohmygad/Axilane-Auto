# Axilane-Auto

面向 Android 车机的双协议互联接收端项目，与手机端 [Axilane](https://github.com/oooooohmygad/Axilane) 共享品牌体系。

![Axilane-Auto 品牌识别](Branding/Axilane-Auto/identity.svg)

## 手机互联架构

- Apple 手机：CarPlay。
- Android 手机：自研 Axilane Link，参考 CarLife 的多通道、能力协商和连接管理设计，不要求安装 CarLife 客户端。

协议与 USB、Wi-Fi 直连、车机热点、局域网等传输方式分别管理。当前保留底层协议及传输模型，两个协议的完整接收会话尚未接入。Android 手机需要配套发送端，不能仅凭车机 APK 实现投屏。

详见 [Axilane Link 协议设计](docs/AXILANE-LINK.md)。

## 中文车机界面

采用石墨黑底色、电光蓝主操作、柔光青实时信号和独立状态色。横屏设置采用左侧分类、右侧列表、底部“完成并返回”的结构。连接设置仅展示配件认证、无线 CarPlay、无线 Axilane Link、Wi-Fi 直连 / 车机热点、同一局域网 / USB 五项，不展示协议选择器。

![中文车机设置设计示意](Branding/Axilane-Auto/settings.svg?layout=2)

以上为本项目设计示意，不是实机截图。当前已实现品牌展示、主页状态模型、中文设置界面及深浅色切换；实际 CarPlay 接收会话及其他设置模块仍待接入。未接入的功能不伪装为可用操作。

## 启动动画

![中文启动动画设计示意](Branding/Axilane-Auto/startup.svg)

冷启动约 900 毫秒，关闭系统动画时采用约 400 毫秒静态展示。详细规范见 [DESIGN.md](DESIGN.md)。

## 构建

需要 JDK 21、Android SDK 37 与 NDK 28.2。

```sh
cd android
./gradlew :app:assembleDebug
```

构建产物：`android/app/build/outputs/apk/debug/app-debug.apk`。

## 技术来源与许可

底层协议源码来自 [DiPlay](https://github.com/shihabal3amri/DiPlay)，GPL-3.0，见 [原始许可证](protocols/carplay/LICENSE-DiPlay-GPL-3.0.txt)。源码隔离于 `protocols/carplay/`，构建模块为 `:axilane-carplay`。保留原作者及贡献者版权、上游包名和协议兼容标识。底层项目基于 [xcertplay](https://github.com/shilapi/xcertplay)，界面布局参考 [DiAuto](https://github.com/shihabal3amri/DiAuto)（AGPL-3.0）。

品牌一致性参考 [Impeccable](https://github.com/pbakaus/impeccable)，设计文档参考 [Awesome DESIGN.md](https://github.com/VoltAgent/awesome-design-md) 与 [Apple 人机界面指南](https://developer.apple.com/design/human-interface-guidelines/)。

本项目不是 Apple 认证产品。公开构建不包含私有配件认证材料。

## 安装包识别

GitHub Actions 生成带提交编号的 APK、包信息和 SHA-256 校验文件。安装后在设置 → 关于核对版本及构建来源；本地构建显示 `local`。应用包名保持 `com.axilane.auto`。签名一致时可覆盖安装；签名不同需先备份配置，再自行决定是否卸载旧包。
