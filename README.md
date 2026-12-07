# 云联音乐（StemDeck 中文版）

StemDeck 是一款开源的音乐练习与音轨分离工具，可将歌曲拆分为人声、鼓、贝斯等独立音轨，并提供变速、变调、节拍器、循环练习、录音与导出等功能。本仓库基于上游 [stemdeckapp/stemdeck](https://github.com/stemdeckapp/stemdeck)，本中文版本面向中文用户提供简体中文界面，软件名称为“云联音乐”。

> 本项目遵循 GNU AGPL-3.0 开源许可证。上游项目及其作者保留原有版权与署名；本仓库的修改以本仓库提交记录为准。

## 获取与运行

桌面端请参阅英文版 [README.en.md](README.en.md) 和 [`docs/`](docs/) 目录了解安装、配置及从源码构建方式。应用会根据浏览器或系统语言自动选择简体中文；也可以在应用设置中切换语言。

## Android 伴侣客户端

Android 客户端源码位于 [`android-companion` 分支](https://github.com/Yunconnect/Yunstemdeck/tree/android-companion/android)。它以原生 Android 外壳加载项目现有的移动网页，首次打开时填写正在运行的云联音乐服务端地址；手机与服务端应能够互相访问。音轨分离仍由服务端上的 Python/Demucs/FFmpeg 完成，APK 不包含离线分离引擎。

构建 APK：进入仓库 **Actions → Android APK Build → Run workflow**，源码分支保持 `android-companion`；完成后在该次运行页面下载 `YunLianMusic-Android-debug` Artifact。构建仅由手动触发，不会因推送自动启动，也不会发布 GitHub Release。此 debug APK 用于测试安装，不是 Play Store 发布包。

## Actions 工作流

仓库仅保留一个手动 Android APK 构建工作流。其他上游平台发布、自动检查和 Dependabot 工作流已移除；构建产物保留在 Actions Artifact 中 14 天。

## 上游项目

- 源代码：[stemdeckapp/stemdeck](https://github.com/stemdeckapp/stemdeck)
- 上游英文说明：[README.en.md](README.en.md)
- 许可证：[AGPL-3.0](LICENSE)
