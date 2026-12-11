# Guard Dialer

Guard Dialer 是面向中国大陆使用场景的 Android 拨号盘，作为 [CallGuard](https://github.com/jbli1993/callguard) 的配套应用维护。项目基于 [OpenDialer](https://github.com/oxcened/opendialer) `v0.3.4` 分支，保留上游的 Apache-2.0 许可与归属。

- `applicationId`：`com.callguard.dialer`
- 主要验证环境：OnePlus 15 / LineageOS 24（Android 17）
- 上游基础版本：OpenDialer `v0.3.4`
- 当前版本：`0.4.0`（versionCode `400000`）
- 下载：[GitHub Releases](https://github.com/jbli1993/callguard-dialer/releases)

## 主要特性

- 在通话界面和来电横幅中显示 CallGuard 的离线归属地/运营商标签与在线骚扰标记
- 只接管 Telecom managed 通话通知；self-managed VoIP 通话通知只归 VoIP 应用或 Telecom，避免同一通电话出现双通知
- 未接来电通知以 `CallLog` 为唯一数据源，按“汇总 + 每通 child”的方式展示；重复刷新不会生成重复通知
- 被拦截来电使用独立的静默通知组，不混入未接数量；支持汇总数量、每通记录和已读状态
- 运营商没有可视语音信箱服务时隐藏 Voicemail 标签页，并重新调整底部导航
- 不启用 Firebase / Crashlytics 遥测
- 使用独立的 release keystore 签名

## 下载与安装

从 [GitHub Releases](https://github.com/jbli1993/callguard-dialer/releases) 下载最新 APK 和 `SHA256SUMS`。安装后需要把 Guard Dialer 设为默认电话应用，并授予通话、通话记录、联系人和通知权限。

升级安装时保持使用同一签名证书，否则 Android 会拒绝覆盖安装。

## 适用环境

Guard Dialer 需要被设为默认拨号盘，才能正常接听、拨打电话并接管通话通知。

项目主要面向 LineageOS / Android 13 及以上版本；`minSdk` 为 24。中国大陆的 CMCC/Unicom 目前普遍没有可视语音信箱，因此 Voicemail 标签页在真机上通常会被隐藏。

## 构建

Gradle 使用 JDK 25，Android 模块使用 JDK 21 toolchain。

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-25'
$env:GRADLE_USER_HOME = 'D:\code\opendialer\.gradle-home'
.\gradlew.bat :app:assembleDebug "-Dorg.gradle.java.installations.paths=C:\path\to\jdk-21"
```

在 Android Studio 中，将 Gradle JDK 设为 25，并确保 JDK 21 路径通过 `org.gradle.java.installations.paths` 传入。

## 签名 Release

Release 构建需要以下环境变量：

```powershell
$env:ANDROID_KEYSTORE_PATH = 'D:\code\opendialer\guarddialer.keystore'
$env:ANDROID_KEY_ALIAS = 'guarddialer'
$env:ANDROID_KEYSTORE_PASSWORD = '<keystore password>'
$env:ANDROID_KEY_PASSWORD = '<key password>'
.\gradlew.bat :app:assembleRelease
```

维护者的 keystore 文件为 `guarddialer.keystore`，密码存放在 Windows 凭据管理器 `GuardDialer/Keystore` 中，不提交到仓库。Release 证书 SHA-256：

```text
f87d733226a69b85a82bbb7ac2aaf985ad63aa8fd78018bf1d0f2fc1724e2059
```

## 文档

- [CALLGUARD-PATCH.md](CALLGUARD-PATCH.md)：本 fork 的改动、通知归属、未接/拦截通知设计与调试记录
- [CONTRIBUTING.md](CONTRIBUTING.md)：参与贡献的方式
- [docs/CallReliabilityChecklist.md](docs/CallReliabilityChecklist.md)：发版前的通话与通知检查清单
- [docs/releases.md](docs/releases.md)：版本号、签名和 GitHub Release 流程
- [NOTICE](NOTICE)：上游归属与修改说明
- [README.en.md](README.en.md)：英文简介

## 上游与许可

本项目是 OpenDialer 的修改版分支，不是 OpenDialer 官方项目。OpenDialer 及其贡献者不对本 fork 负责。

代码以 [Apache License 2.0](LICENSE) 发布；上游版权与修改说明见 [NOTICE](NOTICE)。

## English

A short English overview is available in [README.en.md](README.en.md).
