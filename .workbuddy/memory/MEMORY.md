# MEMORY.md - FlappyCow 项目记忆

## 项目概述
FlappyCow 是一个 Android 平台的飞行射击类游戏，基于 SurfaceView 开发。

## 最近更新 (2026-05-12)
完成了游戏的双模式系统重构：
- 新增无限模式 (Infinite Mode) 和关卡模式 (Level Mode)
- 新增 MainMenuActivity 主菜单界面
- 新增 LevelSelectActivity 关卡选择界面
- 新增 LevelCompleteDialog 过关弹窗
- 新增 LevelManager 关卡管理器
- 新增 GameMode 枚举类

## 技术架构
- 包名: com.team17.flappycow
- 主界面: MainMenuActivity (重定向自 MainActivity)
- 游戏核心: Game + GameView (SurfaceView)
- 关卡进度: LevelManager (SharedPreferences)

## Bug修复 (2026-05-12 11:05)
1. **最佳纪录不更新** - Game.java 的 showGameOverDialog() 现在会调用 saveInfiniteHighScore()
2. **喇叭图标问题** - 创建了 speaker.xml 和 speaker_off.xml (vector drawable)，布局调整独立一行
3. **关卡按钮太大** - 按钮从 120dp 缩小到 60dp，实现分页功能 (每页25关，共4页)
