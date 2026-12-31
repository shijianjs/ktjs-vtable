# AGENTS.md

本文件记录跨会话需要保留的项目约定：构建方式、模块结构、发布流程和容易踩的坑。只与某个目录强相关的
说明放在该目录下的 `AGENTS.md`，这里保留指向它的简短索引。

## 本地开发环境

- 仓库按 `<workspace>/<owner>/<repo>` 存放；目录约定、自有项目清单与可参考的第三方克隆见上级目录的
  `AGENTS.md`，查资料前先读它。
- 上游资料一律读本地克隆，**不要访问 `raw.githubusercontent.com`，也不要用网页抓取 GitHub**：本机所在的
  国内网络访问这些域名经常超时。
- 本地还没有需要的仓库时，按 `gh repo clone <owner>/<repo> <workspace>/<owner>/<repo>` 克隆后再读，
  不要逐个抓网页。
- 查上游 API 的语义信息（某个类型的父类型链、谁实现了某个接口、某个方法覆盖了谁）优先走 IDE 的 MCP
  server，而不是只 grep 源码目录：两个 server 的分工、`scope: project_and_libraries` 之类的坑与现成脚本见
  [`.agents/skills/intellij-mcp-plugins/`](.agents/skills/intellij-mcp-plugins/SKILL.md)。

## 项目概况与模块结构

`ktjs-vtable` 为 [VisActor VTable](https://github.com/VisActor/VTable) 的开源（MIT）部分提供 Kotlin/JS
wrapper：`@visactor/vtable`（表格主体）及 `-editors` / `-export` / `-search` / `-plugins` / `-gantt` /
`-sheet` / `-calendar` 七个子包。只封装开源免费包；React / Vue / OpenInula 绑定明确不做。类型声明由上游
自己的 `.d.ts` 生成（`scripts/generate-api.py`），日常构造走手写薄 DSL（`.../vtable/dsl/`）。

- 生成目录 `ktjs-vtable/src/jsMain/kotlin/io/github/shijianjs/ktjs/vtable/` 禁止手改：生成器每次清掉
  除 `dsl/` 外的全部 `*.kt`，并按上游目录划分 Kotlin 子包。核心包 `@visactor/vtable/es` 镜像上游目录
  （`core`、`components`、`tsTypes`、`bodyHelper`、`headerHelper` 等，连字符目录转小驼峰）；
  `-editors` / `-export` / `-search` / `-plugins` / `-gantt` / `-sheet` / `-calendar` 各占一个扁平的
  Kotlin 子包（`editors`、`export`、`search`、`plugins`、`gantt`、`sheet`、`calendar`），同包内重名文件用
  上游目录段前缀消歧。手写代码放 `dsl/` 子包。
- 上游版本统一在根 `package.json`；`ktjs-vtable/build.gradle.kts` 从那里读版本并声明全部 8 个 npm 依赖。
  版本形如 `1.26.9-kt.1`。
- 重新生成：

  ```powershell
  python scripts/generate-api.py --types build/js/node_modules/@visactor/vtable/es `
      --editors-types build/js/node_modules/@visactor/vtable-editors/es `
      --extra-types export=build/js/node_modules/@visactor/vtable-export/es `
      --extra-types search=build/js/node_modules/@visactor/vtable-search/es `
      --extra-types plugins=build/js/node_modules/@visactor/vtable-plugins/es `
      --extra-types gantt=build/js/node_modules/@visactor/vtable-gantt/es `
      --extra-types sheet=build/js/node_modules/@visactor/vtable-sheet/es `
      --extra-types calendar=build/js/node_modules/@visactor/vtable-calendar/es --emit
  ```

  规则与理由见 `docs/development/technical-decisions.md`，生成结果的缺口见
  `docs/development/api-surface-report.md`。

- `ktjs-vtable`：发布模块（一个 Gradle 模块，Kotlin 子包镜像上游目录）。
  `version = {上游 npm 版本}-kt.{修订号}`。
- `demo`：演示页，发布在 Pages 的 `/demo/`，不发布到 Maven、也不进入 Dokka。
- `docs`：文档站，也是 Pages 的主体。它同样是 Kotlin/JS 模块——站点配置与侧边栏是 Kotlin、页面是
  Markdown，由 [ktjs-docusaurus](https://github.com/shijianjs/ktjs-docusaurus) 的 Gradle 插件组装并调用
  Docusaurus CLI。`pagesSite` 把它放在 Pages **根目录**，demo 在 `/demo/`、API 在 `/api/`：`baseUrl`
  （`/ktjs-vtable/`）和导航里那两个跳转都由 `Config.kt` 顶部的常量推出来，改布局要一起改。
  不发布、也不进 Dokka。版本在 `gradle/libs.versions.toml`：`ktjs-docusaurus` 是 wrapper klib 的，
  `ktjs-docusaurus-gradle-plugin` 是插件的，`ktjs-docusaurus-kit` 是工具箱的（那个项目每个
  模块各有 `-kt.N` 修订号）；写 SNAPSHOT 时从 `mavenLocal` 解析。首页的 `<ktjs-hero>` / `<ktjs-features>` /
  `<ktjs-next-steps>` 来自工具箱：浏览器那一半不是独立 Maven 产物，而是 kit klib 里的
  `ktjs-client/ktjs-docusaurus-kit-browser.js`，`docs/build.gradle.kts` 用 `extractKitBundle` 从 klib
  解出来交给插件放到 `static/ktjs-client/`，再由 `ClientModule.kt` 在 hydrate 之后按 locale 的
  `baseUrl` 加载。Node 会读配置文件，所以这个 bundle 绝不能进 `docs` 的 Kotlin 依赖图。
  Logo 只有一份（`docs/src/jsMain/resources/static/img/`），demo 用 `brandAssets` 任务拷进自己的资源。

Kotlin 包名统一以账号的 GitHub Pages 域名倒写为前缀：`io.github.<owner>.ktjs.<name>`。不要用裸根包
（`vtable`、`echarts`、`iconify` 之类），否则项目间以及与其他库容易在同一 classpath 上撞包。新增模块时
沿用该前缀，再按 npm 包加子包（如 `io.github.shijianjs.ktjs.vtable.gantt`）。

按「上游发版节奏」而不是「npm 包数量」划分子模块：上游版本号相同、总是一起发版的包放在同一个 Gradle
模块里，避免每个包都产生一个 Maven 版本和一次 Central 发布。终端应用打包时本来就会摇树，模块内多出的
声明不会进入最终产物。

### 长期任务跟踪

本仓库的封装范围跨多个会话，按 [`.agents/skills/long-task-tracking/`](.agents/skills/long-task-tracking/SKILL.md)
组织进度（开始工作先读它，再按它第 4 节的顺序恢复状态）：

- 根目录 `TODO.md` 只放目标、总数统计、当前待办与注意事项，不放大清单。
- 明细清单在 `docs/development/`：`api-coverage.md`（按 npm 包 + 生成质量 + demo + 文档分组的逐项状态）、
  `api-surface-report.md`（生成器输出，不手改）、`technical-decisions.md`（生成器规则与理由）。
- 三种状态：已完成 / 明确不做（必须写具体理由）/ 待完成；任何时刻 `总数 = 已完成 + 明确不做 + 待完成`。
- 每完成一批就把统计与明细一起改；没有验证过的实现不能标已完成。用户要求「自动提交」时，随进度一起提交。

### 上游 API 建模约定

wrapper 的目标是让上游 npm 包暴露的公开 API 在 Kotlin/JS 侧都能用，而不是只覆盖几个常用组件。动手前先
看上游源码仓库（本地克隆优先，不要反复用网络请求抓源码）：包列表、每个包的入口文件、导出列表，以及
`custom-elements.json` 一类的 manifest（若有）就是范围清单。按项目约定排除收费/私有包后，其余全部要。

- 完整度：组件、mixin、静态成员、模块级函数与变量、事件、属性名常量、主题入口（CSS 文件路径、
  `registerStyles` / `unsafeCSS` 等）和图标集注册函数都要在 Kotlin 侧可用。
- 每个 npm 包对应一个同名 Kotlin 包，文件放在 `src/jsMain/kotlin/<包路径>/`。这是包划分，不产生新的
  Gradle 模块。包很大时继续按上游目录拆分文件，不要把所有声明堆进一个文件。
- mixin 用 `external interface` 建模，继承关系照抄上游；元素类声明为
  `abstract external class XxxElement : web.html.HTMLElement, MixinA, MixinB`，类体只重复自己声明的
  成员。上游官方框架绑定（如 Java/Flow 组件）如何组合这些能力，可以作为建模参考。
- 调用方应能把实例赋给任一能力接口（如 `val field: InputFieldMixin = textField`），因此不要把 mixin
  成员摊平进元素类，也不要退化成 `dynamic`。
- 元素类不能 `final`：Kotlin/JS 不允许外部类实现接口。静态成员放进
  `private external interface XxxStaticMembers`，再用同名 `object` 暴露为普通函数。
- 成员与 `HTMLElement` 同名且类型一致时省略（由 DOM 提供）；同名但类型不同（如 `hidden`、
  `autocapitalize`、`inputMode`）加 `Property` 后缀并用 `@JsName` 映射回原名。只有来自 mixin 或生成
  父类的成员才加 `override`。
- 模块级函数/变量导出拆成两个文件：`XxxExports.kt`（`@file:JsModule` + 只含 external 声明）与
  `XxxValues.kt`（公开 object 的属性访问器），避免同名变量在同一包内冲突。
- 有 manifest 时优先生成而不是手抄。生成文件加 `// Generated by ... Do not edit.` 标记，重跑脚本时
  删除带标记的旧文件；没有 manifest、只能手写的包在脚本里列成专门集合，重跑时不覆盖。
- 修改生成器后重新生成并跑浏览器测试；升级上游版本先刷新 npm 依赖（如 `./gradlew kotlinNpmInstall`），
  让 manifest 更新后再生成。

### 类型映射与 `dynamic`

上游 TypeScript 声明了类型的成员必须映射成 Kotlin 类型，`dynamic` 只保留给 Kotlin 无法表达语义的情况：

- `any`、`unknown`、`object`、manifest 里缺类型的成员：`kotlin.js.JsAny`，可能为 `null` 时用
  `kotlin.js.JsAny?`。用 `JsAny` 而不是 `dynamic`，调用与赋值才会被编译器检查。
- 数组、集合、字典、日期、Promise 映射到对应类型：`Array<...>`、`js.collections.JsSet<...>`、
  `js.objects.Record<...>`、`kotlin.js.Date`、`kotlin.js.Promise<T>`。
- 回调按上游签名展开成 Kotlin 函数类型；manifest 只写 `function` 而上游 `.d.ts` 有签名的，按 `.d.ts`
  手工补上。
- manifest 里只有名字、没有结构信息的具名类型，在对应包内手写 `XxxTypes.kt`（`external interface` /
  `typealias`，不带生成标记），生成器通过别名表引用，重跑生成不会丢。
- 联合类型映射为不透明 `external interface` + 每个成员一个同名工厂函数，照搬 kotlin-wrappers 的
  `web.http.BodyInit` 写法（`external interface BodyInit` + `BodyInit(value: String)` 等）。例如
  `string | number` → `StringOrDouble`，`HTMLElement | string` → `HTMLElementOrString`，调用方显式包装。
  同一个联合按 Kotlin 包去重，写进生成的 `XxxUnions.kt`；联合里出现 `JsAny` 时直接收敛为 `JsAny`。
- 只有确实没有任何类型信息时才保留 `dynamic`（例如上游只写裸 `Function`，且实现与 `.d.ts` 都无法推断
  签名）。能按实现补签名的，优先在生成器的签名覆盖表里补上，不要用 `dynamic` 表示「懒得写类型」。
- 除联合类型外，`external interface` 不要写 `: JsAny` 父类型：external 类型本身就属于 `JsAny`，多写
  一层只是噪声。字符串字面量用 `sealed external interface` + `Xxx(String)` 工厂 + `Xxxs` 常量对象；
  CSS 语义的字段优先用 `web.cssom` / `web.canvas` 现成类型；普通对象用 `js.objects.unsafeJso`，
  不要自造 builder 或用 `js("({})")`。

`kotlin.js.JsAny` 需要 `kotlin.js.ExperimentalWasmJsInterop` opt-in；在根构建脚本里对所有 KMP 子模块
统一添加 `compilerOptions { optIn.add("kotlin.js.ExperimentalWasmJsInterop") }`。

### 类型安全封装指南

上游类型到 Kotlin 类型的完整对照与写法整理在技能 `ktjs-type-mapping`，本仓库已安装到
[`.agents/skills/ktjs-type-mapping/`](.agents/skills/ktjs-type-mapping/SKILL.md)（入口 `SKILL.md`，
完整规范在其 `references/type-mapping.md`）：联合类型的同名工厂模式、字符串字面量的
`sealed external interface` + 常量对象、`web.cssom` / `web.canvas` 值类型、`js.objects.unsafeJso`、
上游 mixin 与 Kotlin 公共基接口的取舍、`JsAny` / `dynamic` 的边界、上游 `Omit<...> & { ... }` /
`data` 收窄 / 元组 / `T | "none"` 这些 Kotlin 表达不了的写法的固定处理方式、包与文件划分、落地检查
清单和反模式速查。新增或修改 wrapper 声明前先读它。

该技能由 [`shijianjs/dev-agent-skills`](https://github.com/shijianjs/dev-agent-skills) 统一维护，
所有 `ktjs-*` 仓库共用同一份。**不要在本仓库新建或手改副本**：要改内容就改 skill 仓库，再在本仓库执行
`npx skills update ktjs-type-mapping` 让副本与 `skills-lock.json` 同步；本机没有该技能时先执行
`npx skills add shijianjs/dev-agent-skills --skill ktjs-type-mapping`。由本模板派生的新项目同样安装它，
不要再各自复制一份正文。

`dynamic` 只留给「上游自己也没写类型、实现也无法推断」的情况；上游写了 `any` / `unknown` 才用 `JsAny`，
且要在 KDoc 里注明「上游类型是 `unknown`」。退化到这两者之前，先按 `ktjs-type-mapping` 技能第 12 节过一遍。

### 新增模块

模板没有骨架目录，`ktjs-vtable` 就是骨架：复制整个模块目录，再把它改成新的名字与包。

1. 复制 `ktjs-vtable` 为 `ktjs-vtable-<name>`，改 `build.gradle.kts` 里的
   `npmVersions.getValue("<包名>")` 与 `description`，以及 `src/*/kotlin` 下的包路径与 `package` 行。
2. `settings.gradle.kts` 加 `include(":ktjs-vtable-<name>")`。
3. `package.json` 的 `dependencies` 加 npm 包版本；`wrapper-revisions.properties` 加 `ktjs-vtable-<name>=1`。
4. `demo/build.gradle.kts` 的 `jsMain.dependencies` 加 `implementation(project(":ktjs-vtable-<name>"))`，
   并在 demo 里实际使用它。
5. 同步检查 Dependabot 分组（`.github/dependabot.yml` 的 `upstream` patterns）、README 模块表与站点页面；
   Dokka 按 `publishedPrefix` 自动收集，无需改。

模块名、`wrapper-revisions.properties` 的 key、目录名三者必须完全一致，否则配置阶段会失败。

## 浏览器 DOM 类型体系

统一使用 JetBrains `kotlin-browser`（`org.jetbrains.kotlin-wrappers:kotlin-browser`）的 `web.*` 类型，
不要在公开 API 中混用 `org.w3c.dom.*`（Kotlin/JS 自带）或 `kotlinx.browser.*`：

- DOM 元素：`web.html.HTMLElement`
- 全局 document：`web.dom.document`
- 创建元素：`document.createElement(<Project>TagName.xxx)`，无需 `unsafeCast`
- 所有自定义元素标签名集中在根包的单个对象里，每个元素一个
  `inline val xxx: TagName<XxxElement>`；不要在组件包里各自声明 `XxxTagName`，同一标签名只能有一处声明。

两套类型运行时指向同一个对象，但编译器不视为同一类型；wrapper 的公开 API 一旦用 `org.w3c.dom.*`，
kotlin-browser 项目就无法直接使用。

`build` / `check` 会执行 Detekt 的 `ForbiddenImport` 规则：根脚本为所有子模块应用 `dev.detekt` 并分析
`src`，根目录 `detekt.yml` 禁止 `org.w3c.dom.*` 与 `kotlinx.browser.*`。新增模块无需单独配置。该规则
只拦截 import，代码里直接写全限定名（如 `kotlinx.browser.window`）不会被发现。

Detekt 版本固定为 `2.0.0-alpha.6`：1.23.8 在 JDK 25 下直接失败，而 2.0 alpha 明确支持 Kotlin 2.4 /
Gradle 9 / JDK 25。升级时注意 2.0 的插件 ID 是 `dev.detekt`，规则配置项也已改名
（如 `imports` → `forbiddenImports`）。

## Kotlin/JS 模块格式与测试运行时

- 所有 `js` 目标统一 `useEsModules()`，新增模块沿用，不要退回 CommonJS/UMD。klib 不携带 moduleKind，
  消费方在链接时自行选择格式；这里的选择只影响本仓库的测试产物与 demo bundle。
- `@JsModule` 声明必须按 ESM 语义书写：`@file:JsModule` 的顶层函数/类会生成具名导入，安全；但顶层
  `external val` 配 `@JsName` 会生成 default import，对只有具名导出的包必须写成 `@JsModule` +
  `external object` + 具名属性。
- **可调用的模块导出（导出的是函数对象，属性挂在同一个函数上，如 `loadjs`）分两半写**：把 `operator fun
  invoke` 声明在 `external interface` 上**不会**编译成调用——Kotlin/JS 生成的是 `obj.invoke(...)`
  属性查找，运行时 `TypeError: ….invoke is not a function`（2026-11 在 Kotlin 2.4.21 + es2015 上实测）。
  正确写法：成员留在接口上（`@JsName("default") external val loadjs: Loadjs`），调用声明成
  `internal external fun`（同样 `@JsName("default")`；参数用 `Any?` 配 `definedExternally` 默认值原样
  透传，省略的参数才会是 `undefined` 而不是 `null`），对外的可调用性由**扩展** `operator fun
  Loadjs.invoke(...)` 提供，调用点照旧写 `loadjs(...)`。接口上不要再留 `invoke` 成员：成员优先于扩展，
  会又退回属性查找。
- 同一个 `@JsName("default")` 只保留**一份**声明：声明两份时编译器只给其中一份混淆后的别名
  （`default_0`），另一份引用成裸 `default`（保留字），webpack 直接报
  `Module parse failed: Unexpected token`。函数对象那种「成员 + 调用」的拆分正好落在两份声明里，所以调用
  声明要一份吃下所有形态，靠参数类型（`Any?`）透传。
- ESM-only 的 Node 包（`exports` 里没有 `require`/`default` 条件）要导入具体子路径，例如
  `@scope/package/lib/index.js`，不要写包名；子路径对 CommonJS 与 ESM 链接都可用。
- 浏览器测试使用新版测试 DSL：`@OptIn(ExperimentalJsTestDsl::class) browser { test { chromium() } }`，
  由 Playwright 驱动并按需安装浏览器。Karma 已废弃，不要新增 `testTask { useKarma { ... } }`。
- Playwright 默认从官方 CDN（`cdn.playwright.dev`）下载 Chrome / FFmpeg，国内经常 0 速度。本机可把下载源
  指到国内镜像：设环境变量 `PLAYWRIGHT_DOWNLOAD_HOST=https://npmmirror.com/mirrors/playwright/`
  （**就用这个地址**；`https://cdn.npmmirror.com/binaries/playwright` 看似可用、实测会直接报错，别用）。
  先 `./gradlew --stop` 让新 daemon 继承变量，再跑安装任务，实测 20 多秒装完。
  `kotlinInstallPlaywrightChromium` 是 `DefaultTask`、内部用 `ExecOperations` 起 node，任务本身不接受
  `environment` 配置，所以只能靠环境变量注入，不能用 `init.d` 脚本改任务。**只在本机生效，不要提交到仓库，
  也不要写进工作流——CI 走官方源。**
- 大文件或网络盘上 Gradle 的文件监听可能漏掉改动，`compileTestKotlinJs` 会误报 UP-TO-DATE；本机加
  `-Dorg.gradle.vfs.watch=false` 强制重新检测即可（同样只是本机 workaround，不进仓库）。
- Node 侧的 `jsNodeTest` 同样按 ESM 产物运行。
- 根构建脚本用 `NpmExtension.override("webpack", ...)` 固定一份 webpack：npm workspace 会为
  `source-map-loader` 的 peer dependency 装第二份，测试包只引到其中一份时构建会报
  `The 'compilation' argument must be an instance of Compilation`。

## 测试覆盖

目标是「除明确不做的功能外，覆盖全部 wrapper 代码」，完整度按下面五条判定：

1. **覆盖全部 Kotlin 代码**：`src/jsMain` 里每个包都要有对应测试目录，覆盖公开 API——工厂/注册函数、
   标签名常量、attribute / event 常量、静态入口对象、mixin 类型归属、同名属性改名映射、不透明类型与
   联合类型边界、模块级导出与手写包。只有「明确放弃的功能」允许没有用例。
2. **优先翻译官方测试**：上游源码树里每个包的 `test/*.test.js` 是首选用例来源。Kotlin 测试目录与子模块、
   包名对齐（`src/jsTest/kotlin/<包>/`），文件名与上游文件对应（`<name>.test.js` → `<Name>Test.kt`），
   测试函数名对应上游 `it(...)`，KDoc 注明上游文件路径。上游的测试辅助库用模块内等价的辅助函数替代
   （挂载、下一帧、等待更新、等待 resize、超时、按键、事件监听、输入、点击、shadow 查询、计算样式等），
   不要在用例里重复实现。
3. **按锁定版本写断言**：上游源码树可能比 `package.json` 锁定的 npm 版本新（例如源码树是
   `25.4.0-alpha4`、锁的是 `25.3.4`），属性名与默认值会不一样（`headingLevel` vs `titleHeadingLevel`、
   哪些属性反射到 attribute、哪些属性默认是 `undefined`）。写用例前先用 `custom-elements.json` 核对锁定
   的版本，KDoc 里注明差异，不要把源码树的行为当成断言。
4. **上游没覆盖、或 wrapper 独有的部分必须补测**，数量不少于上游同类用例；**明确放弃的功能**要写进项目
   自己的说明，避免反复讨论。常见放弃项：视觉/截图测试、shadow DOM 结构快照、依赖私有成员（`_foo`、`$`）
   的内部测试、上游模板语法专用的入口（如 Lit 指令）、需要真实键鼠序列（`sendKeys`、指针拖拽）或真实
   文件上传的用例。
5. **异步用例**：Kotlin/JS 的 `@Test` 函数直接返回 `Promise<Unit>`，不要 sleep，也不要引入协程测试库。
6. **测试里的 DOM 访问走类型安全 API**：优先用 kotlin-browser 的 `web.dom` 类型（`element.shadowRoot`、
   `querySelector`、`getAttribute`、`textContent`）和测试辅助里的 `shadowQuery` / `shadowQueryAll` /
   `shadowQueryNode` / `query` / `queryAll`，不要在 `js(...)` 里手写 DOM 查询——测试代码同样受编译期检查，
   这是对 wrapper 类型的一次校验。`js(...)` 只留给确实没有类型包装的地方（浏览器 API、受保护成员、
   对象字面量 / 事件 init）。注意 `Element.id` 的类型是 `ElementId` 而非 `String`，且强转到
   `HTMLButtonElement` 之类的原生接口会在运行时校验（自定义元素会抛 CCE），要按需改用 `getAttribute` /
   `hasAttribute`。

**测试发现 bug 时修 wrapper，不改断言**：能定位到生成器的问题就修生成器并重新生成，提交信息里说明。
上游新增或修改测试时同步翻译，保持用例名可追溯。

## UI 编程约定

以下为维护者的通用 UI 编码偏好。新增任何 UI 代码（Web Component 包装、演示页）都按此执行。
规范正文以 [`.agents/skills/ui-code-style/`](.agents/skills/ui-code-style/SKILL.md) 为准（由
[`shijianjs/dev-agent-skills`](https://github.com/shijianjs/dev-agent-skills) 分发），本节是它的摘要加本类
项目的落地方式。

### 包划分：一个包一个概念

一个 API 放在它所属的概念下面，不按实现方式分类。只有存在明确的归属关系才建子包：父子级（一个类型与它的各种实现），或一对多（一张表与写它时的各种语法糖）。没有独立概念就不要重复分层，也不要为了目录整齐制造抽象层级。包名表达归属，文件名表达具体能力：不要让包结构蜕化成按文件类型、实现细节或代码规模划分的目录树。

### 保留模式：对原生 DOM 做面向对象封装

不要引入 React / Vue / Lit 的「状态 → render → 重建 DOM」模型。组件应表现为持有内部 DOM 对象的普通类，
按以下优先级裁决（上面的赢）：

1. 保留 DOM 节点：节点长期存在，不随状态重建。
2. 类/对象字段持有 DOM 引用。
3. 直接修改 DOM：property / attribute / text / class / 事件监听。
4. 只做局部更新。
5. 必要时才替换局部集合。
6. 禁止整组件 re-render。
7. 禁止用响应式 state 驱动 render。
8. 禁止引入 Lit / React / Vue 等 UI runtime 或其设计模式。

### 禁止拼 HTML 字符串

不许 `innerHTML = "..."`、`insertAdjacentHTML`，也不许任何「模板字符串生成标记再塞进 DOM」的写法。
节点用 `document.createElement`（Kotlin/JS 中优先用 kotlin-browser 的类型化 API）逐个构造并组装。

### DOM 用对象操作，字段持有引用

需要反复访问的节点一律存成字段，直接对字段调方法；不要用 `querySelector` 当组件内部的状态管理方式。
`querySelector` 只允许用于「从外部挂载点找目标」这类不属于组件自身结构的场景。

### 优先用类型化 DOM 属性，`setAttribute` 只作兜底

绑定提供了类型化属性时，直接给属性赋值，不要用 `setAttribute` 传字符串：

- 标准属性：`element.id = ElementId("status")`、`button.type = ButtonType.button`、
  `element.className = ClassName("chart")`、`element.hidden = true`、`element.title = "..."`。
- ARIA：`element.role = "img"`、`element.ariaLabel = "..."`、`element.ariaLive = "polite"`。
- 内联样式：`element.style.width = "400px"`、`element.style.height = "300px"`，不要拼一整条
  `style` 字符串。
- 只有绑定里没有类型化包装的属性（`data-*`、自定义 attribute、上游组件声明的 attribute）才用
  `setAttribute` / `removeAttribute`。

这样属性名和值类型都由编译器检查；`setAttribute` 里的字符串拼错不会报错。演示页和测试辅助代码同样
适用这条规则。

### 更新局部、直接、明确，不设通用刷新机制

状态变化只改相关的那几个节点，用命名的领域 setter 表达（如 `setResult` / `setLoading`），而不是把整个
UI 当成 data 的函数重算。用标准 DOM API 直说：`textContent`、类型化属性赋值、`classList.add/remove/toggle`、
`hidden`、`disabled`、`value`、`href` / `src` 赋值等；只有找不到类型化属性时才退回 `setAttribute` /
`removeAttribute`。

禁止实现 `render()` / `rebuild()` / `rerender()` 这类通用刷新入口；禁止因为一个字段变化就重建整个子树；
禁止用「替换子树」模拟响应式更新：

```ts
set data(value) { this.#data = value; this.render(); }        // 禁止
update(data) { this.replaceChildren(); this.render(data); }   // 禁止
```

### `replaceChildren()` 分级使用

它本身不是禁品，禁的是把它当整组件的通用 render 机制：

- 允许：确实需要整体更新的局部集合（一次性静态组装、整批新条目、固定的「图标 + 文本」组合）。
- 禁止：清空组件自己的根子树再重建。

变长列表能增量就增量：按数据长度增删条目、复用已有条目对象，只有条目语义整体失效时才整批替换。

### 内容入口：命名的领域 setter

组件不接受整份 data blob，也不提供通用 `render` / `apply` / `update` 入口。每个组件暴露一组领域 setter，
一个方法只碰它负责的那部分节点：

- setter 只做 mutation；变长集合按新长度增删条目、复用已有对象。
- setter 只写自己持有的节点，因此在元素尚未连接、甚至尚未插入文档时调用也安全。
- 不做 attribute reflection：不把 setter 的值镜像回 attribute。
- 新增字段就加对应 setter，不要回头引入 `setData()` / `update()`。

**例外（attribute 种子）**：由构建期插件生成、没有挂载点可调 setter 的元素，可在 `connectedCallback()`
里从 attribute 读一次作初始种子；这与「读取用于初始化」不冲突，仍属保留模式。手写挂载的元素仍走 setter。

### 生命周期：构造时建树

- 静态结构优先在 `constructor()` 中创建并组装完毕，`connectedCallback()` 只做必要的一次性初始化，
  不要把 `connectedCallback() → rebuild() → build()` 当标准生命周期。
- Custom Elements 规范限制：构造函数里不得给 `this` 加属性或子节点（`this.append(...)`、
  `this.setAttribute(...)` 都不行）；`attachShadow()` 合法，所以结构挂进 shadow root，light DOM 保持为空。
- 监听器按归属决定挂在哪：挂在自有节点上的写在构造函数里，无需清理；挂在 `document` / `window` /
  `matchMedia` 等外部对象上的，必须在 `disconnectedCallback()` 里移除，注册用幂等标志
  （元素移动或框架重挂载会再次触发 `connectedCallback()`）。

### 组件用 class，但不建通用组件基类

一个组件一个类，自带字段、构造时组装、自己的 setter；不做 `create()` / `apply()` 之类的模板方法抽象，
那会把状态驱动刷新重新引进来。非元素的小部件（折叠控件、卡片等）同样是 class；函数式导出只留给真正的
纯工具。

### 样式默认私有，外提要有理由

样式先落在它自己身上：能用一条普通声明表达的写内联，内联表达不了的（`:hover`、`::before`、`@media`）写成这个组件自己的小段 CSS。不要顺手提取共享样式。全都共享，共享就不再共享：每段样式都允许多个组件依赖，改动影响面就无法判断；反过来全是私有，真正共享的那份也找不出来。私有样式一旦长在共享文件里，就只敢加不敢改。共享本身是一份承诺（reset、主题 token、父容器布局），改它等于同时改所有组件，说不清这份承诺就不该共享。

### 默认 Shadow DOM

- 组件默认渲染进 `shadow root`（`mode: 'open'`），样式通过 `adoptedStyleSheets` 或 shadow 内样式注入，
  避免与宿主页面互相污染。
- 主题靠 CSS 自定义属性继承穿过 shadow 边界；这些变量必须声明在文档的 `:root` / `[data-theme]` 上。
  组件内部不要写 `[data-theme]` 选择器，也不要依赖宿主 class。
- 只有继承属性穿得过边界：`box-sizing` 不是继承属性，shadow 内必须在自己的作用域重新声明
  `box-sizing` 重置，不要依赖宿主的 `* { box-sizing: border-box }`。
- 万不得已才退回 light DOM（仅当必须直接复用宿主的 CSS 规则时），类名加项目前缀，新增例外要在评审里
  说明依赖了宿主的哪条规则。混合形态（部分 shadow、部分 light）要划清边界并记录原因。

### 无 document 环境安全

- 可能被 Node（SSR、`jsNodeTest`）加载的模块，类字段初始化器不要碰 `document` / `window` /
  `customElements`；这些入口要么带守卫，要么由调用方在浏览器环境触达。
- `CSSStyleSheet` 等浏览器对象必须惰性创建（在构造函数里），不要在模块级初始化。
- 浏览器专用的重依赖用动态 `import()` 按需加载，业务纯数据模块不要反向依赖重依赖。

### React 19 自定义元素

- 对象 prop 不会在 SSR/hydration 阶段设到自定义元素上，挂载用 callback ref 显式喂内容。
- `mount*()` 助手必须是纯 setter 调用（幂等）：StrictMode 双调用、元素移动后重挂载会重复喂同样的数据，
  重复执行必须无副作用。
- 预渲染 HTML 里自定义元素是空壳是已知取舍；light DOM 恒为空可以顺带消除 hydration mismatch。若控制台
  出现 hydration 报错指向自定义元素，说明有代码把节点挂回了 light DOM，修原因而不是用
  `suppressHydrationWarning` 掩盖。

## 库产物的 DCE

Kotlin/JS 的 library 链接默认开 IR DCE，入口只有该模块自己的 `@JsExport`。wrapper 模块通常一个都没有，
于是 `.mjs` 会被削成一百多字节，消费方按文件 import 时拿到 `undefined`（`... is not a function`、
`Cannot read properties of undefined`）。

所以在 JS target 上统一加 `freeCompilerArgs.add("-Xir-dce=false")`：库不能假设自己一定被打进最终
bundle，而消费方打包时本来就会摇树，保留 public API 没有额外风险。

判断信号：`build/compileSync/js/main/productionLibrary/kotlin/<模块>.mjs` 只有一百多字节，而源码里有
非 external 的实现代码。注意 executable 消费方不受影响——依赖 klib 的代码会被打进它的单文件 bundle。
## 版本约定

每个子模块独立版本，格式为 `{上游 npm 版本}-kt.{修订号}`。上游 npm 版本只在根目录 `package.json` 的
`dependencies` 中声明；每个模块的修订号在根目录 `wrapper-revisions.properties` 中维护。根
`build.gradle.kts` 解析这两份数据，分别放入 `extra["npmVersions"]` 与 `extra["wrapperRevisions"]`，
各子模块读取后声明 `npm(...)` 并推导版本。禁止在模块脚本里硬编码 npm 版本或 `kt.N`。

- 只发布带 `-kt.N` 后缀的版本，不存在不带后缀的版本。
- **工作树里的版本一律再带 `-SNAPSHOT`**：推导出的 `X-kt.N` 是「下一个要发的版本」，Central 上还没有，
  所以开发构建不冒用这个名字（本地发布也不会遮蔽真实版本，消费方能一眼分辨）。`-Pktjs.release=true`
  去掉后缀，`release.yml` 的两处 Gradle 调用都带着它；本地要发真版本时自己加。
- 每个模块的修订号独立递增，永不重置为 `kt.1`。它表示该模块的第 N 次 wrapper 发布，与上游 npm 版本
  各自独立演进。
- wrapper 代码或该模块的已发布元数据变化时，只把 `wrapper-revisions.properties` 中对应模块的修订号加一；
  其他模块保持原版本，发布时命令里不列它们，因此不会为它们产生新版本、新文件。
- 仅上游 npm 版本变化、wrapper 代码没变时，修订号保持不变；Dependabot 改 `package.json` 后，受影响模块的
  基础版本自动跟随（如 `3.0.4-kt.3` → `3.0.5-kt.3`），该模块作为新版本发布。
- 模块间的 `api(project(...))` 会解析到依赖模块当前的版本。一次提交同时变更多个模块时，必须在同一条发布
  命令里上传所有缺失版本；不要分多次只发布其中一个，否则 POM 可能指向尚未上传的依赖版本。
- 新增发布模块时，在 `wrapper-revisions.properties` 里从 `1` 开始加一行；缺少条目会在配置阶段直接失败。
- 消费方不必为了上游补丁等 wrapper 发版：在根构建脚本里用 `NpmExtension.override(...)` 覆盖 klib 记录的
  npm 版本即可（根 `overrides` 对 workspace 内所有包生效）。不要用第二个 `npm(...)` 声明去改版本：它只改
  声明它的模块的 `package.json`，其他模块仍固定 wrapper 的版本，npm 可能装出两份。
- `override` 改完必须重建锁文件：Gradle 用的是 npm 11，`overrides` 变化不会让旧锁失效，`npm install` 会
  认为 `up to date` 并继续装旧版本。删掉 `kotlin-js-store/package-lock.json` 后跑
  `./gradlew kotlinNpmInstall`，再用 `./gradlew kotlinUpgradePackageLock` 把新锁写回。
- `-kt.N` 在 SemVer 中是预发布标识，优先级低于同基础版本的无后缀版本；因为永不发布无后缀版本，发布序列
  内部不会冲突。

## 仓库与本地镜像

仓库里提交的构建配置只使用官方源：`settings.gradle.kts` 用 Gradle Plugin Portal 与 Maven Central，
`gradle/wrapper/gradle-wrapper.properties` 用 `services.gradle.org`。这样 GitHub Actions 和任何克隆仓库的
人行为一致。

国内加速只在本机生效，通过 `~/.gradle/init.d/aliyun-mirror.gradle` 注入阿里云镜像，不提交到仓库；不要在
`settings.gradle.kts` 或 wrapper 配置里写镜像地址。用 Groovy 而不是 `.gradle.kts`：IDEA 同步时会对
`init.d` 下的 Kotlin DSL 脚本做独立编译，`beforeSettings` 等隐式接收者解析不了，会报一堆
`Unresolved reference`（命令行构建却正常）。

npm 包下载（`kotlinNpmInstall`、`:docs:docusaurusStart` 之前那次安装）同理走本机用户配置
`~/.npmrc` 的 `registry=https://registry.npmmirror.com/`，不写进仓库：仓库里没有 `.npmrc`，CI 只用官方源。
**已锁定的条目不会因此变脏**——npm 只把 `resolved` 里指向 `registry.npmjs.org` 的主机换成当前 registry 去下载，
写回锁文件仍是原值（npm 12 默认 `replace-registry-host=npmjs`），所以 `kotlin-js-store/package-lock.json`
和 `kotlinStorePackageLock` 的校验都不受影响。**例外是锁里没有的包**：它们按当前 registry 解析，写进锁就是
`registry.npmmirror.com`，CI 用官方源重装后立刻报 `Lock file was changed`。所以刷新锁一律先切回官方源：

```powershell
$env:npm_config_registry = 'https://registry.npmjs.org/'   # 只对本会话生效，覆盖 ~/.npmrc
./gradlew --stop                                            # daemon 在启动时抓环境变量，必须重启
./gradlew kotlinUpgradePackageLock --rerun-tasks
```

两条别再踩的细节：`replace-registry-host` 保持默认的 `npmjs`，改成 `always` 就真会把镜像地址写进锁文件；
registry 是全局的，将来真要 `npm publish` 某个包时得显式 `--registry=https://registry.npmjs.org/`
（npmmirror 是只读镜像，发布会被拒）。

`kotlin-wrappers` 同步滞后，且有时只有 POM 没有 klib，而 Gradle 一旦在某个仓库找到元数据就不会回退到
下一个仓库。`settings.gradle.kts` 因此用 `exclusiveContent` 把 `org.jetbrains.kotlin-wrappers` 和
`kotlin-js-plain-objects` 固定到 Maven Central；新增 wrapper 依赖时如遇 `Could not find ... .klib`，把
对应 group/module 加进去。

## CI 与依赖更新

- `.github/workflows/ci.yml` 只在**所有 PR** 和手动触发时运行 `./gradlew build`（JDK 21，Ubuntu），
  **不被 push 触发**：能进默认分支的提交已经在 PR 上跑过同一套构建。`pull_request.branches` 同时列了
  `main` 和 `master`，因为派生项目两者都有；漏掉实际默认分支会让 CI 静默不跑，连带 Dependabot 的
  自动合并永不触发。需要验证默认分支现状时用 `gh workflow run ci.yml`。
- **本仓库和派生项目跑的是同一套构建**：没有「模板仓库特殊、跳过」的分支。以前有个「占位符还在就跳过
  所有步骤」的检查步骤，占位符去掉之后一起删了；现在 `ci.yml` 第一步就是装浏览器测试依赖。
- `.github/workflows/dependabot-auto-merge.yml` 在 CI 成功后自动 squash 合并 Dependabot 的 PR。它用
  `workflow_run` 而不是直接由 Dependabot PR 触发，因为后者拿到的 `GITHUB_TOKEN` 只读。下载 CI 产出的
  `npm-lock` artifact 是 `continue-on-error`：Dependabot 的 PR 可能没有需要刷新的锁文件，缺这个 artifact
  不该卡住合并。
- `.github/dependabot.yml` 覆盖 `gradle`、`npm`（根目录 `package.json`）和 `github-actions` 三个生态。
  npm 版本由 Dependabot 改 `package.json`，Gradle 自动读取，不再手工改 `npm(...)`。`upstream` 分组里列
  着本仓库包装的包（目前是 `@vaadin/button`），派生项目按自己的包替换。
- Gradle wrapper 固定在 `9.4.1`，并在 Dependabot 里忽略 `gradle-wrapper`：IntelliJ IDEA 2026.2.3
  同步 Gradle 9.8.x 项目时会报 `ExternalSystemPartialResolutionException`（消息为空），回退到 9.4.1
  即恢复正常。等 IDEA 修复后再删除这条 ignore 并升级。
- Dependabot 的 npm PR 不会带 Gradle 生成的锁文件更新，所以 CI 对 Dependabot PR 先跑
  `kotlinUpgradePackageLock` 再构建，并把校验过的锁文件作为 `npm-lock` artifact 上传；自动合并 job
  下载该 artifact、提交到 PR 分支，然后 squash 合并。普通 PR 仍然严格校验锁文件。
- `kotlin-js-store` 里只有 Gradle 生成的锁文件，没有也不应该有 `package.json`；根目录的
  `package.json` 才是版本清单。
- 本地增量构建后，`jsPackageJson` / `rootPackageJson` 可能残留旧输出（模块版本变成
  `0.0.0-unspecified`、漏掉 `packages_imported/*`），此时 CI 会报 `Lock file was changed`。执行
  `./gradlew kotlinUpgradePackageLock --rerun-tasks` 重新生成锁文件并提交。
- 提升 `wrapper-revisions.properties` 的修订号也会改生成的 workspace 包版本，必须同时跑
  `./gradlew kotlinUpgradePackageLock` 并提交 `kotlin-js-store/package-lock.json`，否则 CI 在
  `:kotlinStorePackageLock` 报 `Lock file was changed`。
- **新增 npm 依赖**同样要刷锁：`npm(...)` 声明、根 `package.json`、以及给站点加主题插件
  （`@docusaurus/theme-mermaid` 这类）都会改变依赖图。只跑 `kotlinNpmInstall` 不算数——它不写回
  `kotlin-js-store`，所以提交里没有锁文件更新，`./gradlew build` 就在 `:kotlinStorePackageLock` 失败
  （2026-11 给站点加 mermaid 主题时漏了这一步，锁里少了 115 个包，`@docusaurus/theme-mermaid`、
  `@mermaid-js/parser`、chevrotain、d3 类型等）。修法：在官方源下跑 `kotlinUpgradePackageLock`
  （见「仓库与本地镜像」），确认 `git diff` 里只有新增条目（不应出现版本变化）再一起提交。

## 发布到 Maven Central

发布配置统一在根 `build.gradle.kts` 的 `subprojects {}` 里，使用 `com.vanniktech.maven.publish`，
group 固定为 `io.github.shijianjs`。`subprojects` 的 group 必须单独设置，根项目的 `group` 不会自动继承。

发布是两段式，Central 只在第二段被触及：

1. 本仓库 `.github/workflows/release.yml`（只有 `workflow_dispatch`）：解析版本 → 用仓库里的签名密钥
   签名 → 发布到模块内的 `build/hub-staging` 文件仓库 → `scripts/hub-release.py` 为**每个 Maven 坐标**
   打一个 `.tar.xz` 并生成注册 → 创建/更新 GitHub Release 并上传归档 → 把注册推到 hub → 触发 hub 的
   `upload=false` dry run 并等待它结束。
2. hub（`shijianjs/maven-central-publishing`）手动 dispatch 且勾选 `upload=true`，才真正上传 Central，
   并在成功后删除已满足的注册。

```bash
gh workflow run release.yml -f release=release-1 \
  -f modules=ktjs-vtable
```

- `release`：`release-<数字>`，tag 由工作流创建；工作流不会移动已有 tag。
- `modules`：逗号分隔；留空表示全部发布模块。只列本次修订号变化的模块。
- `register`（默认 true）：把注册推到 hub；关掉则只做构建和 GitHub Release。
- `verify`（默认 true）：触发 hub 的 dry run 并等待；关掉则到 Release 为止。

重跑同一 `release`：已存在的 Release 用 `gh release upload --clobber` 覆盖同名归档，注册按 sha256 覆盖
旧文件。归档时间戳固定为 1980-01-01、条目顺序固定，但 Gradle 产出的 klib/jar/module 本身不是逐字节可
复现的，所以重跑会得到新的 sha256 并改写注册；覆盖是幂等的，不要把归档 sha256 当成构建输入的指纹。

版本仍完全由 `package.json` 与 `wrapper-revisions.properties` 推导，工作流不重复 `-kt.N` 规则：
`./gradlew -q printPublishedVersions` 输出 `模块=版本`，只把 `modules` 选中的模块传给
`hub-release.py`。

### 一次性准备

1. 在 [Central Portal](https://central.sonatype.com/) 注册账号并验证 `io.github.shijianjs` namespace
   （GitHub 方式）。
2. 生成 GPG 密钥并发布公钥到 `keys.openpgp.org` / `keyserver.ubuntu.com`。
3. 在本仓库 Settings → Secrets 配置 `MAVEN_CENTRAL_SIGNING_KEY`、`MAVEN_CENTRAL_SIGNING_KEY_PASSWORD`
   与 `HUB_RELEASE_TOKEN`（fine-grained PAT：hub 的 Contents + Actions 读写）。Central User Token 配在
   hub 仓库，不放在本仓库。
4. **若沿用 hub：新增 KMP 模块（产生新的 `*-js` 坐标）时，先在 hub 的 `artifactOverrides` 里补
   `jar: false` 并关闭 `verifyPom`**。JReleaser 的 PomChecker 不认 klib packaging，且它把 pom/aar/war/zip
   以外的 packaging 都当成必须有同名 `.jar`；漏配会让 hub 整批失败。
5. 第一次发布用 `release-1`，`modules` 留空（发布全部模块）；之后只列修订号变化的模块。

### 本地预演

```bash
ORG_GRADLE_PROJECT_signingInMemoryKey="$(< ~/central-signing-key.txt)" \
ORG_GRADLE_PROJECT_signingInMemoryKeyPassword=... \
./gradlew :ktjs-vtable:publishAllPublicationsToHubStagingRepository

python3 scripts/hub-release.py --project shijianjs/ktjs-vtable --release release-1 \
  --module ktjs-vtable=<version> --repository . \
  --archives build/hub-release/archives --registrations build/hub-release
```

每个归档只含一个 Maven 坐标、含 `.asc`、不含 `.md5` / `.sha1`。还可以在 hub 仓库执行
`python3 scripts/collect.py --local <本仓库>/build/hub-release` 再 `python3 scripts/stage.py` 做离线预检。

### 发布额度

Central 社区版按月限制 Release Count、File Count 与 Release Size：

- **Release Count 按 deployment 计**，不按模块或坐标计。所有待发布构件必须在同一次上传里；不要按模块
  循环调用 `publishToMavenCentral`，那会把 1 次 deployment 拆成 N 次。
- **只发变更模块**：未提升修订号的模块不要列进发布命令，减少 File Count、Release Size 和无意义的版本号。
- **javadoc 空包**：`configureBasedOnAppliedPlugins(javadocJar = JavadocJar.Empty())`，API 文档由 Pages
  统一部署，不在每个构件里重复 Dokka 的静态资源。
- **不传签名校验文件**：`excludeSignatureChecksums()` 保证不会为 `.asc` 上传 `.md5` / `.sha1`。

### klibs.io 自动发现

klibs.io 从 Maven Central 与 GitHub 自动抓取，无需提交元数据文件。条件：项目开源且托管在 GitHub；至少
一个构件发布到 Maven Central 且已同步到 Google 的镜像；至少一个构件是 KMP 并发布
`kotlin-tooling-metadata.json`；POM 的 `url` 或 `scm.url` 是有效的 GitHub 仓库链接。改仓库地址时要同步
修改根 `build.gradle.kts` 的 POM 配置。

## 演示页面与 GitHub Pages

- `demo` 只消费公共 API，不发布、也不进入 Dokka。根 `build.gradle.kts` 的发布与 Dokka 配置按
  `ktjs-vtable-` 前缀过滤子模块，新增非发布模块时沿用该约定。
- 演示页的外壳（`.brandAssets` 拷贝 logo / Lumo 样式、导航、语言与外观菜单、面包屑）来自
  `ktjs-demo-kit`，本仓库只写内容：`demo/src/jsMain/kotlin/demo/` 下的 `Main.kt`（`DemoLayout.NAME` +
  `LayoutConfig`）、`SiteMenu.kt`（分组与页面路由）、`SiteTexts.kt`（外壳文案），页面在 `page/<组>/` 里。
  `entry` 不再带图标：菜单只有最外层与分组行有图标，子菜单的图标由 kit 忽略。
- `demo/build.gradle.kts` 的 `jsMain.dependencies` 里是 `ktjs-demo-kit` / `ktjs-vaadin-web-components` /
  `ktjs-iconify-icon` 与 `:ktjs-vtable`；`gradle/libs.versions.toml` 只写 `*-SNAPSHOT`，不写成品版本号。
- 页面：`newPage()` → `sectionBlock()` → `exampleBox(null, host)`，宿主是
  `<div data-table="basic" style="height:320px">`。**VTable 画 canvas**，构造时按宿主当时的尺寸建画布：
  宽度还是 0 时得到一张永远补不上来的空白且 console 不报错，所以每页都 `createOnceMounted()` 等
  `host.clientWidth >= 200`。
- 换语言 / 换主题都要**重建**表格：列标题、分组标题、主题 token 都在构造时烘进画布，没有可改的节点。
  顺序固定为 `table.release()` → `table = null` → `host.replaceChildren()` → `createOnceMounted()`。
- **VTable 的样式要搬进 shadow DOM**：上游把 `vtable-style-styleSheet` / `vtable-menu-styleSheet` /
  `vtable-tooltip-styleSheet` 注入 `document.head`，而 demo 页面级内容在 `ktjs-demo-page` 的 shadow root 里，
  全局 CSS 进不去——`.vtable .input-container` 不再是 `position: absolute`，会把 canvas 顶下一行并溢出
  固定高度的宿主（demo 的“布局错位”就是这个）。`demo/page/VTableStyles.kt` 在 `createOnceMounted()` 里把
  已注入的 `<style>` 复制进宿主所在的 shadow root，不要手抄 VTable 的 CSS。
- 透视表维度/指标对象的键是 `dimensionKey` / `indicatorKey`，聚合规则在 `dataConfig.aggregationRules`
  （`indicatorKey` + `field` + `aggregationType`）；写成 `field` 或把 `aggregationType` 放在 indicator 上
  会让表格只剩表头。
- `listTableOptions { … }` 的 `theme` 是 `ITableThemeDefine?`；在收块里写 `this.theme = VTable.themeOr(name)`
  时**不要**再给页面加一个叫 `theme` 的字段——收块的隐式接收者会先命中它，参数类型立刻对不上（KT 报
  `ITableThemeDefine?` 传给 `String`）。页面里的字段叫 `themeName`。
- 端到端测试是 `demo` 的 JVM 目标里的 Playwright JUnit 5 套件（`demo/src/jvmTest/kotlin/demo/e2e`）：
  Playwright 驱动打包后的 `demo/build/dist/js/productionExecutable`，`DemoServer` 用 Hutool 的
  `SimpleServer` 在测试 JVM 内提供静态文件。运行 `./gradlew :demo:e2eTest`；它不在 `check` 里，CI 在
  `pagesSite` 之后单独执行。`jvmTest` 本身被禁用，避免 `build` / `check` 依赖浏览器。Playwright 与
  Chromium 复用第一个 wrapper 模块的 `kotlinInstallPlaywrightChromium`，因此
  `com.microsoft.playwright:playwright` 的版本必须与 KGP 安装的 npm `playwright` 一致（当前都是
  1.61.0），升级 KGP 后若浏览器版本不匹配，重新跑安装任务。
- 端到端断言用的选择器都在 shadow 树里（Playwright 的 CSS 能穿 shadow，`document.querySelector` 不能）：
  页面标题 `ktjs-demo-page h1`、菜单项 `vaadin-side-nav-item[data-route=<id>]`、语言菜单
  `[data-menu='lang']`（命中两个元素，取 `.first()`）、主题按钮 `[data-theme-action=<name>]`、表格宿主
  `[data-table=<route>]`、事件日志 `[data-log]`。
- 根 `package.json` 的 `browserslist` 是构建必需项，不是装饰：Babel 从生成的站点目录往上找到它才有编译
  目标。没有它 `@babel/preset-env` 按 ES5 处理，`async/await` 被翻成 regenerator 状态机，
  `@docusaurus/theme-mermaid` 里 `if (__DOCUSAURUS_MERMAID_LAYOUT_ELK_ENABLED__)` 这个守卫就不再是死代码，
  webpack 会去解析那个**故意没装**的可选 peer `@mermaid-js/layout-elk`，`docusaurusBuild` 停在
  `Can't resolve '@mermaid-js/layout-elk'`（派生项目加 mermaid 主题时踩过）。顺带产物也不再降级到 ES5。
- `./gradlew pagesSite` 把文档站、demo 与 `build/dokka/html` 组装到 `build/pages`：文档站在根目录，
  演示页在 `demo/`，API 文档在 `api/`。演示页内部链接使用相对路径，所以挪到子目录不影响它；文档站要跳
  出去的两个地址是绝对的（相对路径会落到 locale 前缀下）。
- Dokka 2.2.0 同时应用到根项目和所有 wrapper 子模块；聚合入口是根项目的 `dependencies { dokka(...) }`，
  任务为 `dokkaGeneratePublicationHtml`（2.x 已移除旧的 `dokkaHtmlMultiModule`）。
- `.github/workflows/pages.yml` 只有 `workflow_dispatch`：站点更新在内容值得上线后手动执行
  `gh workflow run pages.yml`（或 Actions 页面点 Run workflow）。它每次都重新跑 `pagesSite`，所以线上
  内容始终对应触发时 `main` 的提交。仓库 Pages 的 Source 用 CLI 开启（不用手点 Settings）：

  ```powershell
  gh api -X POST repos/shijianjs/ktjs-vtable/pages -f build_type=workflow
  ```

  `build_type=workflow` 就是 GitHub Actions 源；已开启时该调用报 409，改用
  `gh api -X PUT repos/shijianjs/ktjs-vtable/pages -f build_type=workflow`。
- 本地预览：执行 `./gradlew pagesSite` 后给 `build/pages` 起任意静态服务器。直接开 `file://` 会因相对
  路径与 CORS 导致资源加载异常。

## 文档约定

- 需要跨会话、跨上下文感知的信息（环境约定、构建方式、模块结构、容易踩的坑）记录在本文件。
- 只与某个目录强相关、篇幅较长的说明，放在该目录下的 `AGENTS.md`，根文件只保留指向它的简短索引。
- 公开声明都要有 KDoc：上游源码或 README 有说明的，翻译并改写过来；没有的按实际行为补充。描述以源码
  为准，不要照搬过时或错误的理解。
- 每个模块维护 `README.md` 与 `README.zh-CN.md`；根 README 的模块表、版本与 Maven 徽章随发布更新。

## 模板同步与升级

本文件同时是 [`shijianjs/ktjs-vtable`](https://github.com/shijianjs/ktjs-vtable) 的
`AGENTS.md`：那份是本仓库的（示例模块 `ktjs-vtable` 包 `@vaadin/button`），派生项目把项目名、
包名、模块名换掉，通用约定原样保留。

- 在派生项目里总结出对所有 wrapper 项目都成立的约定（构建、测试、发布、DOM/UI 约定、上游 API 建模等）
  时，主动把它同步回模板仓库：先读模板现状，已有等价内容就跳过，缺失或过时就用通用措辞补上或修正；
  完成后自动提交并推送模板仓库，不需要逐次征求同意。
- 只回灌通用部分。项目专属的包清单、目录名、演示内容、版本号留在派生项目。
- 优先就地修改或扩展现有小节，不要为同一主题新开重复小节。
- 从模板升级派生项目时仍从模板仓库 `git diff` 取变更后人工 cherry-pick，不要用派生项目的其他文件
  反向覆盖模板。
