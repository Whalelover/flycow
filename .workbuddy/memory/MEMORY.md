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
- 包名: com.quchen.flappycow
- 主界面: MainMenuActivity (重定向自 MainActivity)
- 游戏核心: Game + GameView (SurfaceView)
- 关卡进度: LevelManager (SharedPreferences)
