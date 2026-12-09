# 简·血压记录

一个完全离线的 Android 血压记录 App，Kotlin + Jetpack Compose 原生实现，界面采用 **ColorOS 17 流体云** 设计语言，同时提供浅色 / 深色两套主题。

> 数据只保存在本机，可选通过 WebDAV（坚果云、Nextcloud 等）自动备份。

## 功能

- **快速记录**：首页一键录入高压 / 低压 / 心率与备注，超标数值实时标红（高压 ≥140、低压 ≥90、心率 >100 或 <60）
- **历史记录**：按天分组，7 / 30 / 90 天 / 全部筛选，支持单条删除与导出 CSV
- **趋势图**：收缩压、舒张压、心率折线，带 140 / 90 / 100 / 60 参考线，点按查看数值
- **服药打卡**：多药品管理，每日打卡、取消需二次确认，桌面小部件同步显示今日服药状态
- **云端备份**：WebDAV 手写 HTTP 实现，记录后可自动备份，支持一键恢复
- **桌面小部件**：最近一次血压 + 今日服药状态，点击直达记录
- **快捷方式**：长按图标「快速记录」直接打开录入弹窗
- **更新检测**：读取 GitHub Releases，发现新版本弹窗提示下载

## 设计语言

| 元素 | 规范 |
| --- | --- |
| 主色 | 浅色 `#0FB981` / 深色 `#35DCA4` |
| 背景 | 浅色 `#EFF4F2` / 深色 `#070C0B`，叠两团径向光晕 |
| 卡片 | 26dp 圆角、垂直微渐变、1dp 描边，**无投影** |
| 按钮 | 28dp 实心胶囊，按压缩放 0.96 + 透明度 0.88，全局无涟漪 |
| 导航 | 浮动胶囊底栏，选中项主色实心胶囊 + 反白线性图标 |
| 图标 | 统一 0~24 网格、1.9px 圆头描边；启动图标为扁平绿底圆角方块 + 白色粗描边心形心电 |

## 构建

环境：JDK 17、Android SDK 34、Gradle 8.2.1。

```bash
# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-17
set ANDROID_HOME=C:\Android\sdk
gradlew.bat :app:assembleRelease
```

产物：`app/build/outputs/apk/release/app-release.apk`（当前使用 debug 证书签名，覆盖安装旧版本需先卸载）。

## 下载

- 最新版本：[v1.1.0](https://github.com/jerryzwj/blood-pressure-app/releases/latest)
- 应用站：<https://winjun.page.gd>

## 版本

- **v1.1.0**（2026-12-09）全面重做视觉：流体云双主题、浮动胶囊导航、线性描边图标、全新扁平绿底启动图标、重绘记录 / 确认 / 更新弹窗、桌面小部件圆角化与深色适配
- **v1.0.1**（2026-11-12）服药打卡取消加二次确认、小部件显示服药状态、修复快捷方式无法直达录入
- **v1.0.0**（2026-11-11）Kotlin + Compose 原生重写，包名沿用 `com.bloodpressure.app`

## 目录

```
app/src/main/java/com/bloodpressure/app/
├── MainActivity.kt          # 壳层：光晕背景 + 底部导航
├── app/                     # 导航条与线性图标
├── data/                    # 存储、WebDAV、导出、更新检测
├── model/                   # 数据模型
└── ui/
    ├── HomeScreen.kt        # 首页
    ├── HistoryScreen.kt     # 历史
    ├── StatsScreen.kt       # 趋势
    ├── SettingsScreen.kt    # 我的
    ├── components/          # 卡片、胶囊、弹窗、折线图
    └── theme/               # 流体云主题与双配色
```