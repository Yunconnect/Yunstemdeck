# 云联音乐（StemDeck 中文版）

StemDeck 是一款开源的音乐练习与音轨分离工具，可将歌曲拆分为人声、鼓、贝斯等独立音轨，并提供变速、变调、节拍器、循环练习、录音与导出等功能。本仓库基于上游 [stemdeckapp/stemdeck](https://github.com/stemdeckapp/stemdeck)，本中文版本面向中文用户提供简体中文界面，软件名称为“云联音乐”。

> 本项目遵循 GNU AGPL-3.0 开源许可证。上游项目及其作者保留原有版权与署名；本仓库的修改以本仓库提交记录为准。

## 获取与运行

请从上游项目的 [Releases](https://github.com/stemdeckapp/stemdeck/releases) 获取适合你系统的预编译版本。也可参阅英文版 [README.en.md](README.en.md) 和 [`docs/`](docs/) 目录了解安装、配置及从源码构建方式。

启动后，应用会根据浏览器或系统语言自动选择简体中文；也可以在应用设置中切换语言。语言选择仅影响界面显示。

## Actions 云端构建与检查

所有会编译或生成构建产物的 GitHub Actions 工作流都仅支持手动触发；推送代码、创建标签或发布 Release 都不会自动启动云端编译。需要构建时，请进入仓库的 **Actions** 页面，选择对应的 Linux/macOS/Windows、桌面检查或 Docker 工作流，点击 **Run workflow** 并按提示填写参数。部分 Release 工作流要求先在 GitHub 创建与提交对应的草稿 Release。

常规代码检查与测试工作流（CI）仍会按其配置自动运行；它不发布构建产物。运行记录和日志可在 Actions 页面查看。

## 上游项目

- 源代码：[stemdeckapp/stemdeck](https://github.com/stemdeckapp/stemdeck)
- 上游英文说明：[README.en.md](README.en.md)
- 许可证：[AGPL-3.0](LICENSE)
