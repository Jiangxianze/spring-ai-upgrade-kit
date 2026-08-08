# Spring AI Upgrade Kit

[![Build](https://github.com/Jiangxianze/spring-ai-upgrade-kit/actions/workflows/build.yml/badge.svg)](https://github.com/Jiangxianze/spring-ai-upgrade-kit/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00.svg)](https://adoptium.net/)

A fast, read-only migration scanner for Spring AI applications. It finds dependencies, configuration keys, Java APIs, and database changes that require attention when moving from Spring AI 1.x to 2.0.x.

Spring AI Upgrade Kit never compiles, executes, or modifies the scanned project. It produces human-readable findings, JSON, SARIF for GitHub Code Scanning, and an actionable Markdown migration plan.

> English first. [中文说明在下方](#spring-ai-upgrade-kit-中文)

## Why this exists

A Spring AI 2.0 upgrade crosses several boundaries at once: Spring Boot 4 compatibility, renamed artifacts, a new tool-calling lifecycle, immutable options, flattened configuration, moved memory repositories, and provider-specific removals. Compiler errors reveal part of the work, but they do not catch silently ignored configuration keys or required database preparation.

This project turns the official migration notes into deterministic checks that can run before and during an upgrade.

## What it checks

Version 0.1.0 enables 41 checks for a 2.0.1 target:

| Area | Examples |
|---|---|
| Platform | Spring AI 2.x paired with Spring Boot 3.x; Java below 17 |
| Dependencies | Vector Store Advisor, Redis chat memory, Azure OpenAI, OpenAI SDK, OCI GenAI, HANA, Cosmos DB, Cloud Bindings |
| Tool calling | `internalToolExecutionEnabled`, `ToolCallAdvisor`, `FunctionCallback`, `toolNames`, `streamToolCallResponses` |
| Options | Removed `copy()` / `fromOptions()`, deprecated `getDefaultOptions()`, renamed `N()` |
| Configuration | Removed tool-execution keys, flattened `.options` keys, Ollama `think`, Redis memory prefix |
| JSON and MCP | `JsonParser`, removed `ModelOptionsUtils` methods, `McpJsonParser`, MCP elicitation type references |
| Chat memory | Repository artifact/package names and the JDBC `sequence_id` migration |
| Provider/API changes | Mistral moderation split, Google GenAI embedding package, removed provider modules |

Rules are based on the official [Spring AI upgrade notes](https://docs.spring.io/spring-ai/reference/upgrade-notes.html) and [supported-version documentation](https://docs.spring.io/spring-ai/reference/getting-started.html). Rule IDs are stable so CI and SARIF consumers can track them.

## Quick start

Requirements: JDK 21 or later to build and run this tool. The scanned application may use an older JDK; that is one of the checks.

```bash
git clone https://github.com/Jiangxianze/spring-ai-upgrade-kit.git
cd spring-ai-upgrade-kit
./mvnw --batch-mode --no-transfer-progress package

java -jar target/spring-ai-upgrade-kit.jar /path/to/your/project
```

Try the intentionally outdated example:

```bash
java -jar target/spring-ai-upgrade-kit.jar examples/legacy-spring-ai-app \
  --target 2.0.1 \
  --write-plan target/migration-plan.md
```

Example output:

```text
Spring AI Upgrade Kit: target 2.0.1, 3 files, 41 rules, 14 findings
ERROR SAK001 pom.xml:6 [COMPATIBILITY]
  Spring AI 2.0.x supports Spring Boot 4.0.x and 4.1.x, but this project still declares Spring Boot 3.x.
  Migrate: Upgrade Spring Boot to a compatible 4.0.x or 4.1.x release and follow the Spring Boot migration guide.
```

Exit codes are CI-friendly: `0` means nothing met the failure threshold, `2` means at least one finding met it, and `1` means invocation or I/O failed.

## CLI

```text
Usage: spring-ai-upgrade-kit [-hV] [--list-rules] [--fail-on=<failOn>]
       [--format=<format>] [--output=<output>] [--target=<target>]
       [--write-plan=<planOutput>] [PATH...]
```

Useful options:

- `--target 2.0.0|2.0.1` selects the enabled migration set. Default: `2.0.1`.
- `--format text|json|sarif` selects report output. Default: `text`.
- `--output FILE` writes the selected report instead of standard output.
- `--write-plan FILE` writes a grouped Markdown checklist alongside the report.
- `--fail-on info|warning|error` sets the CI failure threshold. Default: `error`.
- `--list-rules` prints all enabled rule IDs without scanning.

The scanner accepts one or more project directories or individual supported files. It scans `pom.xml`, Gradle build files, Java/Kotlin sources, properties, YAML, and SQL while ignoring `.git`, `target`, `build`, `.gradle`, IDE metadata, and `node_modules`.

## CI examples

Generate SARIF in GitHub Actions:

```yaml
- name: Build Spring AI Upgrade Kit
  run: ./mvnw --batch-mode --no-transfer-progress package

- name: Scan migration risks
  run: |
    java -jar target/spring-ai-upgrade-kit.jar . \
      --format sarif \
      --output target/spring-ai-upgrade.sarif \
      --fail-on warning

- name: Upload SARIF
  if: always()
  uses: github/codeql-action/upload-sarif@v3
  with:
    sarif_file: target/spring-ai-upgrade.sarif
```

To evaluate first without failing a build, use `--fail-on error` and allow the scan step to continue while reviewing the generated migration plan.

## Design and safety

- Deterministic regex rules run only against supported text files.
- The target application is never loaded or executed.
- No source file is rewritten; only explicitly requested report/plan paths are written.
- Findings include stable IDs, severity, category, exact file and line, evidence, migration guidance, and an official reference.
- Text output is for developers, JSON is for automation, and SARIF is for code-scanning systems.

## Scope and limitations

This is a migration preflight tool, not a compiler or an automatic refactoring engine. Static text rules can miss dynamically assembled configuration, version catalogs, custom build plugins, YAML keys split across nested blocks, reflection, generated code, and semantic behavior changes. A finding means “review this location,” not “blindly replace this string.”

Always read the official upgrade notes, follow the Spring Boot migration guide, run the full test suite, and exercise tool calling and persisted chat memory before production deployment.

## Roadmap

- Spring AI 2.1 rule pack when official upgrade guidance is published
- Gradle version-catalog awareness
- Suppression file with justification and expiration
- Optional OpenRewrite recipe export for rules that are safe to automate
- Maven and Gradle plugins for zero-install CI usage

Contributions are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

MIT

---

# Spring AI Upgrade Kit 中文

[![构建状态](https://github.com/Jiangxianze/spring-ai-upgrade-kit/actions/workflows/build.yml/badge.svg)](https://github.com/Jiangxianze/spring-ai-upgrade-kit/actions/workflows/build.yml)
[![MIT 许可证](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00.svg)](https://adoptium.net/)

Spring AI Upgrade Kit 是一个快速、只读的 Spring AI 应用迁移扫描器。它能在 Spring AI 1.x 升级到 2.0.x 时，找出需要处理的依赖、配置项、Java API 和数据库变更。

它不会编译、运行或修改被扫描的项目，只会输出适合开发者阅读的文本报告、适合自动化处理的 JSON、适合 GitHub Code Scanning 的 SARIF，以及可执行的 Markdown 迁移清单。

## 为什么需要它

Spring AI 2.0 升级会同时涉及多个层面：Spring Boot 4 兼容性、依赖改名、工具调用生命周期调整、Options 不可变、配置层级扁平化、聊天记忆仓库移动，以及部分模型提供方模块移除。编译错误只能暴露其中一部分问题，无法发现被静默忽略的旧配置项，也不会提醒你提前处理数据库结构。

本项目把官方升级说明转换成确定性的静态检查，让团队可以在升级前和升级过程中重复执行。

## 检查内容

当目标版本为 2.0.1 时，0.1.0 版本会启用 41 项检查：

| 领域 | 示例 |
|---|---|
| 平台兼容 | Spring AI 2.x 搭配 Spring Boot 3.x；Java 版本低于 17 |
| 依赖 | Vector Store Advisor、Redis 聊天记忆、Azure OpenAI、OpenAI SDK、OCI GenAI、HANA、Cosmos DB、Cloud Bindings |
| 工具调用 | `internalToolExecutionEnabled`、`ToolCallAdvisor`、`FunctionCallback`、`toolNames`、`streamToolCallResponses` |
| Options | 已移除的 `copy()` / `fromOptions()`、已弃用的 `getDefaultOptions()`、改名后的 `N()` |
| 配置 | 已移除的工具执行配置、扁平化的 `.options` 配置、Ollama `think`、Redis 记忆前缀 |
| JSON 和 MCP | `JsonParser`、已移除的 `ModelOptionsUtils` 方法、`McpJsonParser`、MCP elicitation 类型引用 |
| 聊天记忆 | Repository 依赖和包名，以及 JDBC `sequence_id` 数据库迁移 |
| 提供方/API 变化 | Mistral 审核类别拆分、Google GenAI Embedding 包移动、已移除的提供方模块 |

规则依据 Spring AI 官方的[升级说明](https://docs.spring.io/spring-ai/reference/upgrade-notes.html)和[版本支持文档](https://docs.spring.io/spring-ai/reference/getting-started.html)。规则 ID 保持稳定，方便 CI 和 SARIF 消费方持续跟踪。

## 快速开始

构建和运行本工具需要 JDK 21 或更高版本。被扫描的应用可以使用旧 JDK，因为这正是工具的检查项之一。

```bash
git clone https://github.com/Jiangxianze/spring-ai-upgrade-kit.git
cd spring-ai-upgrade-kit
./mvnw --batch-mode --no-transfer-progress package

java -jar target/spring-ai-upgrade-kit.jar /你的项目路径
```

扫描仓库中故意保留旧写法的示例：

```bash
java -jar target/spring-ai-upgrade-kit.jar examples/legacy-spring-ai-app \
  --target 2.0.1 \
  --write-plan target/migration-plan.md
```

退出码适合 CI 使用：`0` 表示没有发现达到失败阈值的问题，`2` 表示至少一个问题达到阈值，`1` 表示命令参数或 I/O 执行失败。

## 命令行参数

- `--target 2.0.0|2.0.1` 选择启用的迁移规则集，默认是 `2.0.1`。
- `--format text|json|sarif` 选择报告格式，默认是 `text`。
- `--output 文件` 把报告写入文件，而不是标准输出。
- `--write-plan 文件` 同时生成按类别分组的 Markdown 迁移清单。
- `--fail-on info|warning|error` 设置 CI 失败阈值，默认是 `error`。
- `--list-rules` 不扫描项目，只打印当前启用的全部规则 ID。

扫描器支持一个或多个项目目录，也支持单独传入文件。它会检查 `pom.xml`、Gradle 构建文件、Java/Kotlin 源码、properties、YAML 和 SQL，并自动忽略 `.git`、`target`、`build`、`.gradle`、IDE 元数据和 `node_modules`。

## CI 示例

在 GitHub Actions 中生成 SARIF：

```yaml
- name: Build Spring AI Upgrade Kit
  run: ./mvnw --batch-mode --no-transfer-progress package

- name: Scan migration risks
  run: |
    java -jar target/spring-ai-upgrade-kit.jar . \
      --format sarif \
      --output target/spring-ai-upgrade.sarif \
      --fail-on warning

- name: Upload SARIF
  if: always()
  uses: github/codeql-action/upload-sarif@v3
  with:
    sarif_file: target/spring-ai-upgrade.sarif
```

如果希望先观察结果而不阻断构建，可以保留默认的 `--fail-on error`，并允许扫描步骤继续执行，再审阅生成的迁移清单。

## 设计与安全

- 确定性的正则规则只读取支持的文本文件。
- 不加载、不执行目标应用。
- 不重写任何源码，只在用户明确指定报告或计划路径时写文件。
- 每个问题都包含稳定 ID、严重程度、类别、精确文件和行号、证据、迁移建议和官方参考链接。
- 文本适合开发者查看，JSON 适合自动化，SARIF 适合代码扫描系统。

## 范围与限制

这是迁移前置检查工具，不是编译器，也不是自动重构引擎。静态文本规则可能无法识别动态拼装的配置、版本目录、自定义构建插件、拆成多层的 YAML 配置、反射、生成代码和语义行为变化。发现问题表示“请检查这里”，不表示“直接进行字符串替换”。

生产升级前仍应阅读官方升级说明，遵循 Spring Boot 迁移指南，运行完整测试，并重点验证工具调用流程和持久化聊天记忆。

## 后续计划

- 官方升级指南发布后增加 Spring AI 2.1 规则包
- 支持 Gradle Version Catalog
- 支持带原因和过期时间的忽略配置
- 为安全可自动化的规则导出 OpenRewrite Recipe
- 提供 Maven/Gradle 插件，实现零安装 CI 使用

欢迎贡献。请阅读 [CONTRIBUTING.md](CONTRIBUTING.md) 和 [SECURITY.md](SECURITY.md)。

## 许可证

MIT
