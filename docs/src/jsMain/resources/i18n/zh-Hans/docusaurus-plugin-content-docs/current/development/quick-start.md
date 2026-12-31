---
sidebar_position: 1
title: 快速开始
---

# 快速开始

本页讲仓库本身的开发：构建、测试、跑演示页与文档站。

## 环境要求

- JDK 21 或更高；Gradle wrapper 已随仓库提供（9.4.1）。
- Node 与 npm 由 Kotlin Gradle 插件下载和驱动，不需要记 `npm install`；`kotlin.js.yarn=false` 保证包管理器是 npm。
- 第一次跑浏览器测试时由 Playwright 下载 Chromium。

## 构建、测试、组装

```bash
./gradlew build                    # 编译、Detekt、浏览器测试
./gradlew :ktjs-vtable:jsBrowserTest
./gradlew :demo:e2eTest            # Playwright 打打包后的 demo 页面
./gradlew :docs:docusaurusBuild    # 文档站
./gradlew pagesSite                # 文档在根目录、demo 在 /demo/、Dokka 在 /api/
```

`build` 不跑 demo 的端到端套件，也不组装 Pages 站点：两者都需要浏览器，在 CI 里是单独的步骤。

## 开发

```bash
./gradlew :docs:docusaurusStart          # 本站的开发服务器
./gradlew :demo:jsBrowserDevelopmentRun  # demo 页的开发服务器
```

Docusaurus 监听站点目录，改 Markdown 会自动刷新；改 Kotlin 需要先跑一次
`./gradlew :docs:docusaurusSite`，因为站点引用的是编译产物。

## 锁文件

整个 workspace 的 npm 依赖只解析一次，钉在 `kotlin-js-store/package-lock.json`。新增或升级 npm 依赖、或者
改了模块版本之后要重新生成：

```bash
./gradlew kotlinUpgradePackageLock
```

CI 会校验提交的锁文件，忘了重新生成会构建失败，而不是悄悄漂移。
