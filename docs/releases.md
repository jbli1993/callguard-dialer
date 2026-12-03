# 发布流程

Guard Dialer 以签名 APK 的形式发布到 GitHub Releases。每个正式版本应包含：

- `GuardDialer-<version>.apk`
- `SHA256SUMS`
- 对应源码 tag（例如 `v0.4.0`）

## 版本号

`gradle.properties` 中的 `appVersionName` 和 `appVersionCode` 独立维护：

- `appVersionName`：展示给用户的语义化版本，例如 `0.4.0`
- `appVersionCode`：Android 用于升级排序的正整数，例如 `400000`

发布前确认两者已更新并提交。tag 必须与 `appVersionName` 一致，并带 `v` 前缀，例如 `v0.4.0`。

## 构建签名 APK

使用维护者的 release keystore。密码保存在 Windows 凭据管理器 `GuardDialer/Keystore`，不要写入仓库。

```powershell
$env:JAVA_HOME = 'D:\code\opendialer\.tooling\jdk-25'
$env:GRADLE_USER_HOME = 'D:\code\opendialer\.gradle-home'
$env:ANDROID_KEYSTORE_PATH = 'D:\code\opendialer\guarddialer.keystore'
$env:ANDROID_KEY_ALIAS = 'guarddialer'
$env:ANDROID_KEYSTORE_PASSWORD = '<keystore password>'
$env:ANDROID_KEY_PASSWORD = '<key password>'
.\gradlew.bat :app:assembleRelease
```

将 `app/build/outputs/apk/release/app-release.apk` 复制为 `release/GuardDialer-<version>.apk`，并生成校验和：

```powershell
Get-FileHash release/GuardDialer-0.4.0.apk -Algorithm SHA256
```

把结果写入 `release/SHA256SUMS`，格式为“哈希 + 两个空格 + 文件名”。

## 验证 APK

```powershell
& "$env:JAVA_HOME\bin\java.exe" -jar "$env:ANDROID_HOME\build-tools\36.0.0\lib\apksigner.jar" `
  verify --print-certs release/GuardDialer-0.4.0.apk
```

确认证书 SHA-256 为维护者证书：

```text
f87d733226a69b85a82bbb7ac2aaf985ad63aa8fd78018bf1d0f2fc1724e2059
```

## 打 tag 并发布

真机完成通话、未接、拦截、进程被杀和默认拨号盘回归后：

```bash
git tag v0.4.0
git push origin v0.4.0
```

在 GitHub 上创建对应的 Release，上传 APK 和 `SHA256SUMS`，并写明主要变更。也可以使用 GitHub CLI：

```bash
gh release create v0.4.0 release/GuardDialer-0.4.0.apk release/SHA256SUMS \
  --title "Guard Dialer 0.4.0" --notes-file <release-notes.md>
```

## 用户校验

```bash
sha256sum -c SHA256SUMS
```

## 注意事项

- 不要提交 `guarddialer.keystore`、密码、`local.properties` 或任何 CI secret。
- 丢失 keystore 会导致后续版本无法覆盖安装升级，请保留离线备份。
- 发布后不要替换已上传的 APK；需要修复时发布新的 `appVersionCode` 和 tag。
- 如果使用 GitHub Actions 构建，确保签名 secret 只存在于仓库设置中，不写入 workflow 文件。
