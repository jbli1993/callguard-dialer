# 代理开发说明

- 新依赖必须通过 Gradle version catalog 添加，禁止在模块 `build.gradle` 中硬编码坐标。
- 所有 git commit 必须使用 [Conventional Commits](https://www.conventionalcommits.org/) 格式。
- 不要在 Kotlin、XML 布局或 Compose UI 中硬编码用户可见字符串；放到 Android string resources，并在需要时使用格式化或 plural 资源。
- Compose 中使用 `stringResource` 读取 `<string>`，使用 `pluralStringResource` 读取 `<plurals>`；不要用 `stringResource` 读取 plural 资源。
- 不要在 composable 中调用 `LocalContext.current.getString()` 或读取 `LocalContext.current.resources`。使用 `stringResource` / `pluralStringResource`；需要动态解析时使用 `LocalResources.current`，以便配置变化能触发重组。
- 翻译 UI 文案时考虑可用空间：按钮和导航标签等紧凑控件在不牺牲清晰度的前提下尽量短。
- 添加图标时不要硬编码；把图标加入 `AppIcons` 并通过 `AppIcon` 显示，方便项目级配置扩展或覆盖。
- 仓库主文档、README、Issue 模板和发布说明使用中文；代码标识符、API 名称以及 Conventional Commits 的 type/scope 保持英文。

## 代码组织

- 屏幕文件只负责 UI 组合和事件连接。可复用或非 UI 的辅助逻辑（匹配、格式化、数据转换等）放到命名清晰的独立文件。

## Git 流程

- 仓库默认分支为 `callguard`。GitHub release changelog 依赖 merge commit；改动通过 pull request 合并到 `callguard`，不要直接提交到默认分支。
- 每个 pull request 只聚焦一个主题。
- 创建分支时不要使用 `codex/` 前缀。
