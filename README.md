# ImmichCtrl-m3

[ImmichCtrl](https://github.com/VoidedKN0X/ImmichCtrl)（自托管照片服务器 Immich 的安卓客户端）的 **Material Design 3 Expressive 改版**，界面全部中文。

- **功能与上游完全一致**：时间轴、备份、相册、搜索、人物/地点/地图、服务器管理、应用锁、只读模式等，一个不少。
- **界面重做**：去掉上游 Ctrl Island 风格的自研视觉（毛玻璃模糊、浮动玻璃底栏、玻璃浮岛、Pulse 壁纸辉光、自研调色板），全部换成官方 Material 3 组件：
  - 底部导航：标准 `NavigationBar`（胶囊指示器）
  - 查看器/幻灯片/多选条：实色 `surfaceContainerHigh` 浮层（无模糊）
  - 开关：M3 `Switch` + 勾（✓）/叉（✗）拇指图标
  - 按钮：`FilledTonalIconButton`、`Button`、`Card`、`Badge` 等官方组件
  - 配色：标准 M3 `ColorScheme`，支持动态取色（壁纸取色）与系统/深色/浅色/纯黑主题
- **中文界面**：完整翻译上游 982 条字符串（含复数），跟随系统语言。
- **包名** `com.oinanleo.immichctrl.m3`：可与官方版共存对比（OAuth 回调同为 `app.immich` scheme）。

## 与 ImmichCtrl-zh 的关系

- [ImmichCtrl-zh](https://github.com/oinanleo/ImmichCtrl-zh)：只加中文、自动跟随上游出新包。
- 本仓库：中文 + MD 改版，**脱离上游独立维护**，不自动追新版。
- 两者签名相同，可互相覆盖安装。

## 安装

1. [Actions](../../actions) 里最新一次成功构建的 Artifacts 下载 `ImmichCtrl-m3.apk`（或 Releases，如有）。
2. 首次安装需先卸载官方版（签名不同）。
3. 服务器上的照片不受影响。

## 构建

上游用 GPL-3.0 发布；本仓库同样以 GPL-3.0 发布。代码快照 + 改动全在本仓库，可自行复现。
