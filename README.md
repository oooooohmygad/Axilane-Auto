# Axilane Auto

**车机端 CarPlay 接收应用。** 装在 Android 车机上，接收 iPhone 的画面并显示在本机屏幕，触控回传给手机。

与手机端 [Axilane](https://github.com/oooooohmygad/Axilane) 共用同一套品牌：石墨底色、电蓝与柔青双轨的 AX 标记、系统无衬线排版。设计规范见 [DESIGN.md](DESIGN.md)。

## 当前状态

这是设计先行版本：品牌资产、设计令牌、启动动画、Home 与 Settings 已完成并可编译运行。**连接部分目前是状态模型与界面契约，传输实现待接入**；本版不能建立真实的 CarPlay 会话。

## 功能范围

| 能力 | 状态 |
|---|---|
| 品牌标识、图标、启动动画 | 完成 |
| Home 状态面板（状态、分辨率、帧率、编码、延迟） | 完成 |
| 连接方式选择（Wi-Fi Direct / 车机热点 / 同一局域网 / USB / CarLife） | 界面完成，传输未接入 |
| Settings（外观、显示、关于） | 完成 |
| CarPlay 会话、MFi 认证、视频解码 | 未实现 |

## 构建

需要 JDK 21 与 Android SDK 37（API 37.0）。

```sh
cd android
./gradlew :app:assembleDebug
```

产物在 `android/app/build/outputs/apk/debug/app-debug.apk`。Debug 签名可直接侧载。

## 设计要点

- **深色为默认。** 车机装在夜间车厢，浅色只用于白天强光。
- **青色只用来说明"正在流动的东西"**：已连接、传输中、当前选中。
- **状态不靠颜色单独表意**，每个状态点旁都有文字。
- **正文不小于 14 sp**，触控目标不小于 48 dp。
- **启动序列 900 ms**，冷启动播一次，Reduce Motion 时跳过编排。

## 来源与许可

功能范围参考 [DiPlay](https://github.com/shihabal3amri/DiPlay)（GPL-3.0）与 CarLife 车机端交互；品牌一致性思路参考 [Impeccable](https://github.com/pbakaus/impeccable)，文档结构参考 [Awesome DESIGN.md](https://github.com/VoltAgent/awesome-design-md)。本项目不含上述项目的源代码、美术素材或配件身份材料。

本项目为 [Axilane](https://github.com/oooooohmygad/Axilane) 体系的车机端组件，遵循 AGPL-3.0。
