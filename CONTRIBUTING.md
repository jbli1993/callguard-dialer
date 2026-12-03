# 参与贡献

感谢你愿意为 Guard Dialer 提供帮助。

## 提交 Issue

提交新 Issue 前，请先搜索现有的 open issues，确认问题或功能建议还没有被提出。

## 报告 Bug

- 每个 Bug 单独开一个 Issue。
- 请尽量写清楚复现步骤、预期结果和实际结果。
- 请附上设备型号、ROM/Android 版本、Guard Dialer 版本。
- 如果是通话、通知或默认拨号盘相关问题，请说明是否安装了 CallGuard、是否已授予通知权限、是否已设为默认拨号盘。
- 有日志时请附上相关 `logcat`；涉及通知时可以提供 `dumpsys notification` 的相关片段。
- 截图或录屏会非常有帮助，尤其是通知栏、锁屏和来电界面问题。

## 确认 Bug

如果你能复现已有 Issue，欢迎给该 Issue 点赞（👍）。

只有在能提供有效调试信息时才建议评论，避免刷屏。

## 功能建议

每个功能建议单独开一个 Issue，并尽量说明使用场景、期望行为和可能的替代方案。

涉及通知、通话接管、默认拨号盘或 CallGuard 联动的建议，请先说明目标场景，避免与现有的通知所有权设计冲突。

## Pull Request

- 从 `callguard` 分支切出功能分支，不要直接向默认分支提交。
- 每个 PR 聚焦一个主题，避免把无关的格式化或重构混在一起。
- 提交前至少完成一次 `:app:assembleDebug`。
- 用户可见字符串必须放在 Android string resources 中，不要在 Kotlin、XML 或 Compose 里硬编码。
- 通知、通话和权限相关改动请在 PR 中说明测试设备、测试场景和结果。
- UI 改动建议附截图或录屏。
- Commit message 使用 [Conventional Commits](https://www.conventionalcommits.org/) 格式。
- 不要提交 `guarddialer.keystore`、密码、`local.properties` 或其他本地凭据。

## 代码审查

欢迎对别人的 PR 给出建设性反馈，尤其是通知、通话状态机、权限和 ROM 兼容性相关部分。

## 翻译

本 fork 主要面向中文用户，中文文案直接在 `values-zh` 中维护。

上游 OpenDialer 的翻译仍通过 [Crowdin](https://crowdin.com/project/opendialer) 协作；如果改动涉及上游共享文案，请同时考虑上游的翻译流程。

## 许可

提交贡献即表示你同意该贡献以本仓库的 [Apache License 2.0](LICENSE) 许可发布。
