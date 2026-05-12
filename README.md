# Flutter Cow

> Flappy Bird 风格的 Android 竖版飞行游戏，使用纯 Java 开发，无外部依赖。

![Banner](/graphics/funktionsgrafik.png)

## 游戏玩法

- **点击屏幕** → 让奶牛向上飞，躲避障碍物
- **达到指定分数** → 解锁吐司（Toast）道具，变为 Nyan Cat 角色
- **收集金币** → 用于复活续命
- **获得奖牌** → 铜牌 10 分 / 银牌 50 分 / 金牌 100 分

## 项目结构

```
FlappyCow/
├── app/src/main/java/com/quchen/flappycow/
│   ├── MainActivity.java          # 启动界面（闪屏 + 按钮）
│   ├── Game.java                  # 游戏主 Activity（生命周期、音乐、分数）
│   ├── GameView.java             # 游戏主视图（SurfaceView 循环、碰撞检测）
│   ├── GameOverDialog.java        # 结算对话框（分数、奖牌、复活）
│   ├── AccomplishmentBox.java    # 成就系统 & 本地存档
│   ├── StartscreenView.java      # 闪屏绘制（按钮区域、触摸事件）
│   ├── About.java                 # 关于页面
│   ├── Util.java                  # 工具类（位图加载、缩放）
│   └── sprites/                   # 游戏精灵
│       ├── Sprite.java            # 基类（位置、移动、碰撞矩形）
│       ├── PlayableCharacter.java # 可操控角色基类
│       ├── Cow.java               # 奶牛（主角）
│       ├── NyanCat.java           # Nyan Cat（道具变身）
│       ├── Obstacle.java          # 障碍物（木桩）
│       ├── Background.java        # 背景
│       ├── Frontground.java       # 前景
│       ├── Coin.java              # 金币道具
│       ├── Toast.java             # 吐司道具（变身触发器）
│       ├── Tutorial.java          # 教程提示
│       ├── PauseButton.java       # 暂停按钮
│       ├── Accessory.java         # 配饰（Nyan Cat 彩虹尾）
│       └── Rainbow.java           # 彩虹特效
├── app/src/main/res/
│   ├── drawable-*/                # 分辨率适配图片资源
│   ├── raw/                       # Nyan Cat 背景音乐
│   ├── layout/gameover.xml        # 结算对话框布局
│   └── values/                    # 字符串、颜色、样式
└── BaseGameUtils/                 # Google Play Games 基础库（已停用）
```

## 技术要点

| 模块 | 技术选型 |
|---|---|
| 游戏循环 | `SurfaceView` + `Timer` / `TimerTask`（20 FPS） |
| 图形绘制 | `Canvas.drawBitmap()`，Alpha8 位图节省内存 |
| 碰撞检测 | AABB 矩形碰撞 |
| 角色动画 | 帧序列图 + 行切割 |
| 音频播放 | `SoundPool`（音效）+ `MediaPlayer`（背景音乐） |
| 存档 | `SharedPreferences`（分数、成就、金币） |
| 主题 | `AppCompatActivity` + `Theme.AppCompat.NoActionBar` |

## 构建与运行

### 环境要求
- JDK 8+
- Android Studio（Bumblebee 或更高版本）
- Android SDK（API 21+）

### 构建步骤

```bash
# 1. 用 Android Studio 打开项目根目录
# 2. 等待 Gradle 同步完成
# 3. 同步后点击 Run 即可在模拟器或真机上运行
```

### 打包 APK

```bash
# Gradle 构建
./gradlew assembleDebug   # 生成调试 APK

# 发布签名（需配置 keystore）
./gradlew assembleRelease
```

> ⚠️ **注意**：原版集成了 Google Play Games 排行榜/成就功能，对应的 App ID 配置在 `res/values/ids.xml`。当前代码库中该功能已移除，如需重新集成请在 Google Play Console 创建游戏并填入对应 ID。

## 版本历史

| 版本 | 说明 |
|---|---|
| 3.0 | 最终版本 |
| 2.x | 陆续加入道具、Nyan Cat、成就系统等 |

## 许可证

本项目采用 [MIT](LICENSE) 开源许可证。

> Nyan Cat 角色版权归 Christopher Torres 所有，背景音乐由 daniwell 混音。

## 作者

**Lars Harmsen (Quchen)**
- 主页：[0quchen.de](http://0quchen.de)
- GitHub：[github.com/cubei/FlappyCow](https://github.com/cubei/FlappyCow)
