# 计划表 · NewWhiteTower-plan

极简安卓计划表：**日课 · 备忘 · 奖励**。

界面照「新白塔」的设计语言来——白纸、墨字、朱批，衬线标题配朱红点缀。

整个应用只有 **46 KB**：全部界面逻辑写在一个 HTML 里，外面套一层极薄的 Android WebView 壳，数据存本地，不联网。

## 功能

- **日课**：每天的计划清单，每条自己设定「完成后得多少虚拟奖励」，打卡即加币，取消勾选扣回；头一天没做完的计划第二天自动顺延，历史按天保留。
- **月历**：日课页下方常驻当月日历，某天计划**全部完成**就打上朱红小点；点任意日期跳到那天。
- **备忘**：随手记，点文字可改，× 删除。
- **奖励铺**：自己上架想换的东西、自己定价，攒够虚拟奖励点「兑换」，记录最近兑换。
- **桌面小组件**：2×2 显示今日进度和奖励余额，拖大到 4×2 多显示两条待办；点计划区进日课，点余额区进奖励。
- **备份**：设置里导出 / 导入 JSON，换手机不丢。

## 安装

下载仓库里的 `计划表.apk`，发到手机点击安装（安卓 5.0 及以上）。

## 构建

不需要 Gradle。准备：

1. JDK 17 放进 `tools/jdk17/`（或运行时用 `-Jdk` 指定）
2. Android SDK（commandline-tools + platform-34 + build-tools 34.0.0）放进 `tools/android-sdk/`（或用 `-Sdk` 指定）

然后：

```powershell
.\build.ps1
```

产物为 `PlanSchedule.apk`。

> 签名密钥 `build/release.jks` 是本地私有，没有提交。自己构建时会自动生成一个。

## 目录

```
app/                     Android 应用源码
  assets/index.html      全部界面与逻辑（单文件）
  src/                    MainActivity、ScheduleWidgetProvider、存储桥
  res/                    图标、小组件布局与配置
build.ps1                构建脚本（aapt2 → javac → d8 → zipalign → apksigner）
计划表.apk                已签名安装包
```
