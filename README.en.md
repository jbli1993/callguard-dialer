# Guard Dialer

**Guard Dialer** is an Android phone app maintained as the dialer companion for [CallGuard](https://github.com/jbli1993/callguard). It is a fork of [OpenDialer](https://github.com/oxcened/opendialer) based on upstream `v0.3.4`, with a focus on mainland China (+86) usage.

The main repository documentation is in Chinese: [README.md](README.md).

Latest release: [GitHub Releases](https://github.com/jbli1993/callguard-dialer/releases).

## Highlights

- Displays CallGuard offline region/carrier labels and online spam marks in the in-call UI and incoming-call banner.
- Owns only Telecom-managed call notifications. Self-managed VoIP calls stay with their app or Telecom, so one call never produces two notifications.
- Grouped missed-call notifications sourced from `CallLog` (summary + per-call children), with stable tags and read-state handling.
- Separate silent notification group for blocked calls, so blocked calls do not inflate the missed-call count.
- Hides the Voicemail tab when the carrier exposes no visual-voicemail service.
- No Firebase/Crashlytics telemetry.
- Apache-2.0, with upstream attribution in [NOTICE](NOTICE).

## Requirements

Guard Dialer must be set as the default phone app. It targets LineageOS / Android 13+ (`minSdk` 24) and is primarily tested on a OnePlus 15 running LineageOS 24 / Android 17.

## Build

Use JDK 25 for Gradle and a JDK 21 toolchain for the Android modules:

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-25'
$env:GRADLE_USER_HOME = 'D:\code\opendialer\.gradle-home'
.\gradlew.bat :app:assembleDebug "-Dorg.gradle.java.installations.paths=C:\path\to\jdk-21"
```

## Release signing

Set `ANDROID_KEYSTORE_PATH`, `ANDROID_KEY_ALIAS`, `ANDROID_KEYSTORE_PASSWORD` and `ANDROID_KEY_PASSWORD`, then run `:app:assembleRelease`.

The maintainer keystore is `guarddialer.keystore`; its password is stored in Windows Credential Manager under `GuardDialer/Keystore` and is not committed. Release certificate SHA-256:

```text
f87d733226a69b85a82bbb7ac2aaf985ad63aa8fd78018bf1d0f2fc1724e2059
```

## Documentation

- [CALLGUARD-PATCH.md](CALLGUARD-PATCH.md) — fork-specific changes and notification design (Chinese)
- [CONTRIBUTING.md](CONTRIBUTING.md) — contribution guide (Chinese)
- [NOTICE](NOTICE) — upstream attribution
- [README.md](README.md) — primary Chinese documentation

## License

Apache License 2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE). This is a modified fork, not an official OpenDialer release.
