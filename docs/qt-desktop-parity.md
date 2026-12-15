# Qt 桌面端 1:1 移植对照

基准源码：`/home/user/OpenNOW-fork/opennow-qt`
Android 目标：`OpenNOW-Android-桌面壳`

## 已搬资源

所有文件保持 Qt `res` 原目录结构，放在 `android/app/src/main/assets/opennow/`，运行时由 Coil 的 SVG 解码器读取，避免按密度生成多份 PNG。

| Qt 源 | Android 目标 | 数量 | 说明 |
|---|---|---|---|
| `res/icons/*.svg` | `assets/opennow/icons/` | 97（96 SVG + 1 来源说明） | 桌面导航、设置分类、商店平台标志、功能标志 |
| `res/input-prompts/*.svg` | `assets/opennow/input-prompts/` | 212 | Xbox/PS/键盘/飞行外设提示，明暗两套 |
| `res/brand/*` | `assets/opennow/brand/` | 3 | `opennow-mark.png`、`desktop-renew.jpg`、`signin-hero.jpg`（后两张 MD5 相同） |
| `res/onboarding/*` | `assets/opennow/onboarding/` | 2 | 桌面与 Console 的真实预览图 |
| `res/sounds/*.wav` | `assets/opennow/sounds/` | 2 | 启动音效 |
| `res/fonts/*.ttf` | `res/font/` | 4 | Nunito 可变、IBM Plex Mono 三档；Noto Sans KR 可变另存 |
| `res/fonts/NotoSansKR-OFL.txt` | `assets/opennow/fonts/` | 1 | 授权文本 |

## 已落地的设计 token

`DesktopDesign.kt` 对应 `DesktopTokens.qml` / `Theme.qml`：

- 侧栏 232 / 72，顶栏 64，状态栏 52，行高 60，控件高 38
- 设置内容 inset 20，标签 inset 76，控件宽 300，紧凑断点 760
- 海报 112×168，库卡片 146×214，封面 132×198
- 字号 26/17/15/13/12/11/10/9
- Nocturne 主色 `#0B0F1A`，focus `#7FD4FF`，mint `#6EE7B7`
- 8 套主题包的背景、强调色、浅色背景
- `scaleForWindow`：`min(width/1440, height/900)` clamp 0.95–1.15

## 已复刻组件

- `DesktopBackdrop.kt`：按 `DesktopBackdrop.qml` 的层序复刻 Hero、签名页双层遮罩、accent 渐变、横向玻璃遮罩、底部压暗。
- `QtDesktopRail.kt`：72dp 图标栏 / 232dp 覆盖展开，28px 品牌区、40×28 展开按钮、44dp 导航行、Console 模式底座、账户底座。

## 仍待接入

1. 桌面壳顶栏 64dp：标题 + 副标题 + 右侧搜索框。
2. `DesktopHomeScreen`：24dp 外边距，Hero 5:16 最大 344dp，货架间距 24，卡片间距 14，最多 10 列。
3. `DesktopLibraryScreen`：36dp 工具条、40dp 筛选按钮、网格 156dp 基准、右侧 460dp 详情栏。
4. `DesktopSettingsScreen`：272dp 分类栏、64dp 分类行、设置行 64dp、搜索框 44dp。
5. Console 壳：1920×1080 设计基准、60dp 状态区、52dp 导航胶囊、左右 64dp 输入提示。
6. 登录/引导页：`DesktopSignInScreen`、`DesktopOnboarding*`。
7. 背景动态取目录第一张游戏的 Hero；当前 Android 需把 `state.games.firstOrNull()` 的 hero 传入 `DesktopBackdrop`。
