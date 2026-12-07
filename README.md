# 云联音乐（StemDeck 中文版）

StemDeck 是一款开源的音乐练习与音轨分离工具，可将歌曲拆分为人声、鼓、贝斯等独立音轨，并提供变速、变调、节拍器、循环练习、录音与导出等功能。本仓库基于上游 [stemdeckapp/stemdeck](https://github.com/stemdeckapp/stemdeck)，本中文版本面向中文用户提供简体中文界面，软件名称为“云联音乐”。

> 本项目遵循 GNU AGPL-3.0 开源许可证。上游项目及其作者保留原有版权与署名；本仓库的修改以本仓库提交记录为准。

## 获取与运行

请参阅英文版 [README.en.md](README.en.md) 和 [`docs/`](docs/) 目录了解安装、配置及从源码运行方式。应用会根据浏览器或系统语言自动选择简体中文；也可以在应用设置中切换语言。

## Windows 云端构建

仓库的 **Actions → Windows Build** 是唯一的 Actions 工作流。进入后点击 **Run workflow**，填写版本号（默认 `0.1.0`）并手动启动。该流程在 Windows x64 云端分别构建 NVIDIA 兼容版和 CPU-only 便携包；推送代码不会自动编译。

构建完成后，在该次运行页面下载 `YunLianMusic-Windows-<版本号>` Artifact，其中包含 `StemDeck-Windows-x64.NVIDIA.zip`、`StemDeck-Windows-x64.zip`、SHA-256 校验文件及应用更新所需的附属文件。Artifacts 保留 14 天。本流程只上传构建文件，不创建或发布 GitHub Release。

## 上游项目

- 源代码：[stemdeckapp/stemdeck](https://github.com/stemdeckapp/stemdeck)
- 上游英文说明：[README.en.md](README.en.md)
- 许可证：[AGPL-3.0](LICENSE)
