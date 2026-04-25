# Aircraft War Android

一个使用原生 Android Java 实现的竖屏飞机大战游戏。项目从课堂版射击游戏继续扩展，加入了多难度、Boss 战、道具系统、连击与成就、本地 SQLite 排行榜、在线中心、系统诊断页、音效开关、高帧率选项和局域网联机雏形。

## 项目亮点

- 多难度战斗：简单、普通、困难三档入口，难度类集中在 `difficulty_setting` 包中。
- 丰富敌机体系：普通敌机、精英敌机、超级精英、Boss、自爆机、狙击机、坦克机等，通过工厂类生成。
- 道具与技能：回血、炸弹、火力增强、护盾、散射、激光等道具，配合闪避与爆炸能力增强战斗节奏。
- 战斗反馈：连击统计、成就解锁、粒子爆炸、屏幕震动、Boss 血条、敌机血条和阶段变化。
- 本地排行榜：使用 SQLite 保存战绩，按分数、时间和记录 ID 排序。
- 在线中心：提供联网健康检查、演示在线榜单、战区情报和本地最佳战绩上传演示。
- 系统诊断：可在应用内检查音效、BGM、网络状态和本地数据快照。
- 局域网联机：基于 Android NSD 发现房间，提供创建房间、加入房间和基础网络会话能力。
- 音频系统：集中管理主 BGM、Boss BGM、射击、命中、爆炸、补给和游戏结束音效。

## 技术栈

- Android Gradle Plugin 9.1.0
- Java 11
- AppCompat
- Material Components
- ConstraintLayout
- SQLite
- Android NSD
- JUnit

## 目录结构

```text
app/src/main/java/edu/hitsz/
├── MainActivity.java              # 主菜单、难度入口、设置入口
├── GameActivity.java              # 游戏承载 Activity 与结算流程
├── RankActivity.java              # 本地排行榜页面
├── OnlineActivity.java            # 在线中心页面
├── DiagnosticsActivity.java       # 音频、网络、本地数据诊断页
├── MultiplayerActivity.java       # 局域网联机入口
├── application/                   # SurfaceView 游戏主循环、资源加载
├── aircraft/                      # 英雄机与敌机模型
├── bullet/                        # 子弹模型
├── prop/                          # 道具模型
├── factory/                       # 敌机与道具工厂
├── difficulty_setting/            # 难度策略
├── BulletStrategy/                # 射击策略
├── record/                        # SQLite 排行榜持久化
├── online/                        # 演示在线服务与榜单映射
├── network/                       # NSD 与局域网网络会话
├── audio/                         # 游戏音频管理
├── combo/                         # 连击管理
├── achievement/                   # 成就系统
├── ability/                       # 技能能力
└── effect/                        # 粒子与爆炸效果
```

## 运行方式

1. 使用 Android Studio 打开项目根目录。
2. 等待 Gradle 同步完成。
3. 连接 Android 设备或启动模拟器。
4. 运行 `app` 模块。

也可以在终端构建调试包：

```bash
./gradlew assembleDebug
```

运行单元测试：

```bash
./gradlew testDebugUnitTest
```

## Release 签名配置

仓库不会提交真实签名密钥。需要构建 release 包时，在项目根目录创建本地文件 `keystore.properties`：

```properties
storeFile=app/your-release-key.jks
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

然后执行：

```bash
./gradlew assembleRelease
```

## 页面与玩法

- 主菜单：选择难度、修改飞行员代号、打开排行榜、在线中心、系统诊断或局域网联机。
- 游戏内：拖动英雄机移动，击毁敌机获得分数，道具掉落后碰撞拾取。
- 排行榜：游戏结束后保存战绩，可查看和删除本地记录。
- 在线中心：刷新网络状态、查看演示在线榜单、上传本地最佳战绩。
- 系统诊断：逐项测试音效、BGM、联网状态和本地数据。

## 设计模式与实现要点

- 工厂模式：统一创建不同敌机和道具。
- 策略模式：拆分直射、散射、环形、激光等射击方式。
- DAO 思路：通过 `DAO` 接口隔离排行榜存储实现。
- 观察者式爆炸处理：爆炸效果与游戏对象清理解耦。
- SurfaceView 主循环：独立线程负责刷新、碰撞检测、绘制和游戏状态推进。

## 说明

在线中心目前使用公开演示接口完成网络检测、榜单映射和上传演示，不是正式生产后端。局域网联机能力适合同一 WiFi 下的课程演示和功能验证，后续可以继续扩展同步协议、房间状态和断线重连。
