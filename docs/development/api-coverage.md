# API / 交付覆盖清单

## 来源与范围

- 上游：<https://github.com/VisActor/VTable>，本地克隆 `S:\workspace\github\VisActor\VTable`
- 版本：`1.26.9`（npm 包 `@visactor/vtable` 及其全部开源子包）
- 核对日期：2026-12-31
- 纳入统计：`packages/` 下全部对外发布的 npm 包（11 个），加上生成质量、demo、文档三组交付事项
- 不纳入：仓库内部构建工具、`tools/`、`share/` 等不对外发布的包

## 统计

| 状态 | 数量 |
|---|---:|
| 总计 | 33 |
| 已完成 | 29 |
| 明确不做 | 3 |
| 待完成 | 1 |

`总数 = 已完成 + 明确不做 + 待完成`

## 1. npm 包覆盖（11）

| 包 | 状态 | 说明 |
|---|---|---|
| `@visactor/vtable` | 已完成 | 主体：`ListTable` / `PivotTable` / `PivotChart` 及其构造选项、主题、事件、工具函数；全部 8 个包合计 878 条可达声明、400 个 Kotlin 文件（子包镜像上游目录），`:ktjs-vtable:compileKotlinJs` 通过 |
| `@visactor/vtable-editors` | 已完成 | `InputEditor` / `TextAreaEditor` / `DateInputEditor` / `ListEditor`；从包根导入（上游 `exports` 只暴露 `.`），编辑器注册已在 demo 验证 |
| `@visactor/vtable-export` | 已完成 | `exportVTableToCsv` / `exportVTableToExcel` / `downloadCsv` / `downloadExcel`，落在 `export` 子包；用真实表格导出 CSV 的浏览器测试通过 |
| `@visactor/vtable-search` | 已完成 | `SearchComponent`，落在 `search` 子包；浏览器测试验证 `search()` 命中行 |
| `@visactor/vtable-plugins` | 已完成 | 插件集合（`TableExportPlugin`、`ContextMenuPlugin`、`HistoryPlugin` 等），落在 `plugins` 子包；选项伸进 VChart / VRender 的字段按生成规则退化为 `JsAny` |
| `@visactor/vtable-gantt` | 已完成 | 甘特图子产品 `Gantt`，落在 `gantt` 子包；最小选项构造的浏览器测试通过 |
| `@visactor/vtable-sheet` | 已完成 | 电子表格子产品 `VTableSheet`，落在 `sheet` 子包；浏览器测试验证初始 sheet 注册与 `release()` |
| `@visactor/vtable-calendar` | 已完成 | 日历子产品 `Calendar`，落在 `calendar` 子包；浏览器测试验证月份与单元格日期 |
| `@visactor/react-vtable` | 明确不做 | React 组件绑定，Kotlin/JS 不绑定 React 运行时 |
| `@visactor/vue-vtable` | 明确不做 | Vue 组件绑定，同上 |
| `@visactor/openinula-vtable` | 明确不做 | OpenInula 组件绑定，同上 |

## 2. 生成与质量（5）

| 事项 | 状态 | 说明 |
|---|---|---|
| `scripts/generate-api.py` 可重跑 | 已完成 | 读 8 个包的 `.d.ts`，输出 400 个 Kotlin 文件、878 条可达声明、631 个导出名；规则与理由见 [technical-decisions.md](technical-decisions.md) |
| Kotlin/JS 编译通过 | 已完成 | `:ktjs-vtable:compileKotlinJs` BUILD SUCCESSFUL（仅剩 inline 性能提示） |
| detekt + 浏览器测试（`./gradlew check`） | 已完成 | `check` 通过；`VTableTest` 12 个用例在 Chromium 里造真实表格（列表、分组、主题、字面量、编辑器注册、透视表，以及 export / search / plugins / gantt / sheet / calendar 六个子包各一个 smoke 用例） |
| API surface 报告 | 已完成 | [api-surface-report.md](api-surface-report.md)，随生成脚本更新 |
| 生成脚本默认读 `node_modules` | 已完成 | 已验证 `build/js/node_modules/@visactor/*/es` 可用，重跑结果与提交的声明一致 |

## 3. Demo（13）

| Demo | 状态 | 说明 |
|---|---|---|
| 基础列表 | 已完成 | `ListTable` + 列定义 + 记录 + 冻结列 + 自适应宽度 |
| 分组表头 / 冻结列 | 已完成 | `groupColumn` 嵌套列 + `frozenColCount` |
| 透视表 | 已完成 | `PivotTable` 行/列维度 + `indicators` |
| 透视图表 | 待完成 | `PivotChart` 的指标需要 VChart chart spec（`IChartIndicator.chartSpec`），生成器尚未解析 VChart 类型；先记录为待完成，不做过期演示 |
| 可编辑单元格 | 已完成 | 注册 `InputEditor` + 列的 `editor` |
| 主题 | 已完成 | `VTable.themeOr` 切换内置 `default` / `dark` / `bright`；自定义主题注册 API 已封装，demo 未展示 |
| 事件 | 已完成 | `on("click_cell")` + 事件日志面板 |
| CSV 导出 | 已完成 | `export` 子包页：`exportVTableToCsv` 预览 + `downloadCsv` 下载 |
| 搜索 | 已完成 | `search` 子包页：输入框调 `SearchComponent.search`，显示命中数并在画布高亮 |
| 插件 | 已完成 | `plugins` 子包页：通过 `plugins` 选项挂上 `ContextMenuPlugin` / `TableExportPlugin` / `HistoryPlugin`，右键弹出菜单 |
| 甘特图 | 已完成 | `gantt` 子包页：`Gantt(host, options)` + 任务列表 + 月/周/日刻度 |
| 电子表格 | 已完成 | `sheet` 子包页：`VTableSheet` 公式栏、网格与 sheet 定义 |
| 日历 | 已完成 | `calendar` 子包页：`Calendar` 月视图网格 |

## 4. 文档与站点（4）

| 事项 | 状态 | 说明 |
|---|---|---|
| intro / getting-started（中英） | 已完成 | 站点根路径 `/` + `/zh-Hans/` |
| 列 / 透视表 / 主题与编辑器（中英） | 已完成 | 构造选项、列定义、记录、主题、编辑器、事件 |
| 用户指南 / 开发指南（中英） | 已完成 | 拆分为两侧栏：用户指南（介绍、快速开始、列表、透视表、主题与编辑器、包覆盖）与开发指南（快速开始、生成器与声明） |
| Pages 站点与 demo / API 跳转 | 已完成 | `gh api` 以 `build_type=workflow` 开启 Pages，`pages.yml` 部署成功；`/`、`/demo/`、`/api/`、`/zh-Hans/` 均返回 200 |

## 已完成明细（不重复列名）

- 8 个开源 npm 包的声明与编译（核心 + editors + export / search / plugins / gantt / sheet / calendar）
- 生成脚本 + API surface 报告 + 技术决策文档
- 12 个 demo + 中英切换 + Playwright 端到端套件（`./gradlew :demo:e2eTest` 通过）
- 双语文档站（8 个英文页 + 8 个中文页，导航分用户指南与开发指南）
