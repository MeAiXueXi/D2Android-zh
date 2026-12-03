# D2Android-zh

**《暗黑破坏神 2：毁灭之王》1.13d 安卓端中文汉化分支（基于 [N1v0k/D2Android-Releases](https://github.com/N1v0k/D2Android-Releases)）。**

专为手机触屏与手柄打造的暗黑 2 原汁原味运行环境：拇指友好的虚拟摇杆与技能弧形按键、宽屏适配、自动拾取/喝药辅助、流派攻略与公式书浮层，以及完整的简体中文界面与 CJK 字体渲染支持。

- **汉化作者**：`@tapapk`（[B站主页](https://b23.tv/hDsX3wi)）
- **开源仓库**：https://github.com/MeAiXueXi/D2Android-zh
- **上游原项目**：https://github.com/N1v0k/D2Android-Releases

> **版权声明：** 本开源仓库**不包含任何暴雪娱乐（Blizzard Entertainment）的游戏版权文件**。本项目为开源爱好者移植与汉化分支，与暴雪娱乐无任何关联或官方授权。使用前请自行准备正版《暗黑破坏神 2》与《毁灭之王》1.13d 游戏文件（*《暗黑破坏神 2：狱火重生》不适用*）。

## 汉化版新增特性（基于上游 1.6.2）

- **全套简体中文界面**：完整翻译启动台、角色列表、游戏设置、流派攻略、公式书、存档管理与开源协议说明。
- **全链路 CJK 中文渲染**：
  - `D2GameFont`：启动台石板按钮、角色卡与提示文案支持中文自动回退与换行排版。
  - `D2Hud`：游戏内小字/大字/HUD 提示、伤害飘字、物品名称支持中文显示。
  - `D2Layer` / `OP_MONO`：打通 C 原生层 1-bit 单色位图字模管线，支持游戏内 `公式书`、`状态效果`、`材料`、`输入弹窗` 等原生浮层的中文渲染。
- **启动体验优化**：
  - 启动默认直接进入角色主界面，不自动弹出更新日志。
  - 底部提供高亮可点击的汉化作者 B 站入口与本开源仓库链接。
  - 支持 `D2BundledGame`（可选将 `game_113d.zip` 打入 `assets/d2/` 实现本地离线直装包自动解压）。

## 实机截图

<table align="center">
<tr>
  <td align="center" width="33%"><img src="screenshots/01-start-page-zh.png" alt="简体中文启动主界面" width="230"><br><sub>启动主界面：角色列表、汉化署名与仓库入口</sub></td>
  <td align="center" width="67%"><img src="screenshots/06-settings-zh.png" alt="简体中文游戏设置界面" width="460"><br><sub>游戏设置：支持中文分组与关键词搜索</sub></td>
</tr>
<tr>
  <td align="center" colspan="2"><img src="screenshots/03-ingame-menu-zh.png" alt="游戏内汉化菜单" width="460"><br><sub>游戏内菜单：设置、流派攻略、公式书、功能提示、键盘与切换角色</sub></td>
</tr>
</table>

### 上游核心功能演示

<table align="center">
<tr><td align="center" width="50%"><img src="media/clip-1-start.webp" alt="点击角色直接进入游戏" width="410"><br><sub>点击角色直接进入游戏</sub></td><td align="center" width="50%"><img src="media/clip-2-combat.webp" alt="摇杆与技能按键战斗" width="410"><br><sub>左摇杆 + 右侧攻击与 F1–F8 技能按键</sub></td></tr>
<tr><td align="center" width="50%"><img src="media/clip-3-teleport.webp" alt="传送落点指示圈" width="410"><br><sub>传送（Teleport）：实时显示落点指示圈</sub></td><td align="center" width="50%"><img src="media/clip-4-save-exit.webp" alt="保存并退出回到主界面" width="410"><br><sub>保存并退出直接回到启动台</sub></td></tr>
</table>

## 主要功能

- **触屏操控**：左侧虚拟摇杆（可隐藏或跟随拇指），右侧攻击键、拾取键（长按弹出周围目标/NPC 对话圆环）、F1–F8 技能键（支持副手武器自动切换如战争召唤 CTA）及肩键自定义。
- **智能辅助（可逐项开关）**：近战/远程双距离自动瞄准、背后盲区保护、地面显物与掉落过滤、快捷喝药、经验条与状态栏（FPS/电量/人数/DPS/金币）。
- **手柄支持**：支持蓝牙 / USB 手柄即插即用，按键布局贴近《暗黑破坏神 2：狱火重生》。
- **存档管理**：支持一键导出/分享存档压缩包，或从手机 `Download` 目录导入 1.13c / 1.13d `.d2s` 存档。

## 源码编译说明

1. 在 WSL2 Ubuntu 中构建运行时与原生 Mod（详见 `source/tools/build-runtime.sh` 与 `source/tools/build-mod.sh`），生成 `runtime.txz` 与 `d2android-mod.dll`。
2. 使用 JDK 17 与 Android SDK（NDK）进入 `source/winlator/` 执行：
   ```bash
   ./gradlew assembleRelease -Pd2VersionName=1.6.2-zh -Pd2VersionCode=10610
   ```
3. 使用 `zipalign` 与 `apksigner` 对 `app-release-unsigned.apk` 进行对齐与签名即可安装。

## 反馈与常见问题

- **闪退 / 1~2 分钟后自动关闭（部分机型如传音/荣耀等）**：请在手机「开发者选项」中开启**停用子进程限制（Disable child process restrictions）**后重启应用。
- **联机说明**：本应用仅面向单机体验，战网（Battle.net）与 TCP/IP 联机不可用。
- **问题反馈**：请在 [Issues](https://github.com/MeAiXueXi/D2Android-zh/issues) 提交机型、安卓版本与复现步骤（请勿上传暴雪游戏本体或他人 CD Key）。

## 开源协议与致谢

本项目基于 [N1v0k/D2Android-Releases](https://github.com/N1v0k/D2Android-Releases) 进行汉化与本地化适配，使用了 Wine、Box64、DXVK、Mesa (Turnip)、D2DX、PlugY、ALSA 及 Winlator 等开源项目。完整第三方许可声明可在应用内 **设置 → 帮助与信息 → 开源协议** 或启动台底部 **开源协议** 中查看。
