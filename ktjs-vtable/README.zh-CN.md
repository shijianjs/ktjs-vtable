# ktjs-vtable

VisActor VTable 1.26.9 开源、MIT 许可包的 Kotlin/JS 绑定：`@visactor/vtable`、`-editors`、`-export`、
`-search`、`-plugins`、`-gantt`、`-sheet`、`-calendar`。一个 Gradle 模块；每个 npm 包一个根 Kotlin 包，
其上游目录树镜像为子包（`core`、`tsTypes`、`plugins.filter`、`gantt.scenegraph`、`sheet.components`、
`export.csv` 等），共 400 个生成文件。

React / Vue / OpenInula 绑定明确不做。

## 安装

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-vtable:1.26.9-kt.1")
}
```

## 用法

```kotlin
import io.github.shijianjs.ktjs.vtable.ListTable
import io.github.shijianjs.ktjs.vtable.dsl.*
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths

val table = ListTable(container, listTableOptions {
    columns(
        textColumn("name", "姓名", 150.0),
        textColumn("role", "方向", 160.0),
    )
    records(
        row("name" to "Ada Lovelace", "role" to "分析引擎"),
        row("name" to "Grace Hopper", "role" to "编译器"),
    )
    frozenColCount = 1.0
    widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
})
```

选项是 `external interface`，用 `unsafeJso` 或 DSL 助手构造；字符串联合是 `sealed external interface`
加常量对象（`StandardOrAdaptiveOrAutoWidths.adaptive`）。

## 包布局

| 包 | 内容 |
| --- | --- |
| `io.github.shijianjs.ktjs.vtable` | `ListTable`、`PivotTable`、`PivotChart`、`register`、`DEFAULT` / `of`、根 `Index` 导出 |
| `…vtable.core` | `BaseTable` 及其它核心类 |
| `…vtable.tsTypes` | 构造选项、主题类型等类型声明 |
| `…vtable.tsTypes.listTable.define` | `ColumnDefine`、`TextColumnDefine`、`GroupColumnDefine` 等 |
| `…vtable.editors` | `InputEditor`、`TextAreaEditor`、`DateInputEditor`、`ListEditor`、`IEditor` |
| `…vtable.export.csv` / `…vtable.export.excel` / `…vtable.export.util` | `exportVTableToCsv`、`exportVTableToExcel`、`downloadCsv`、`downloadExcel` |
| `…vtable.search.searchComponent` | `SearchComponent`、`SearchComponentOption` |
| `…vtable.plugins` | `TableExportPlugin`、`ContextMenuPlugin`、`FilterPlugin`、`IVTablePlugin` 等 |
| `…vtable.plugins.history` | `HistoryPlugin`、`HistoryPluginOptions` |
| `…vtable.plugins.filter` / `…vtable.plugins.autoFill` / `…vtable.plugins.contextmenu` | 插件各自的子系统 |
| `…vtable.gantt` / `…vtable.gantt.tsTypes` / `…vtable.gantt.scenegraph` | `Gantt`、`GanttConstructorOptions`、`ITimelineScale`、`TaskBar` 等 |
| `…vtable.sheet.components` / `…vtable.sheet.tsTypes` | `VTableSheet`、`IVTableSheetOptions`、`ISheetDefine` 等 |
| `…vtable.calendar` / `…vtable.calendar.custom` | `Calendar`、`CalendarConstructorOptions`、`ICustomEvent` 等 |
| `…vtable.dsl` | 手写助手：`listTableOptions`、`textColumn`、`row`、`VTable` |

每个包的上游 `es/` 目录都镜像为子包：带连字符的目录转小驼峰（`bodyHelper`、`headerHelper`、`tsTypes`、
`getDataPath`、`searchComponent`），本来就是驼峰的目录保留原拼写（`fillHandleUtils`）。

## 生成的声明

`src/jsMain/kotlin/io/github/shijianjs/ktjs/vtable` 由 `scripts/generate-api.py` 与
`scripts/ktjs_emitter.py` 从安装下来的 `.d.ts` 生成；`dsl/` 是手写层，生成器会保留它。不要手改生成文件——重新生成：

```bash
python scripts/generate-api.py \
    --types build/js/node_modules/@visactor/vtable/es \
    --editors-types build/js/node_modules/@visactor/vtable-editors/es \
    --extra-types export=build/js/node_modules/@visactor/vtable-export/es \
    --extra-types search=build/js/node_modules/@visactor/vtable-search/es \
    --extra-types plugins=build/js/node_modules/@visactor/vtable-plugins/es \
    --extra-types gantt=build/js/node_modules/@visactor/vtable-gantt/es \
    --extra-types sheet=build/js/node_modules/@visactor/vtable-sheet/es \
    --extra-types calendar=build/js/node_modules/@visactor/vtable-calendar/es \
    --emit
./gradlew :ktjs-vtable:compileKotlinJs
```

[`docs/development/api-surface-report.md`](../docs/development/api-surface-report.md) 记录了公开面、
统计数字，以及每一处发射结果比上游更宽的地方。

## 构建与测试

```bash
./gradlew :ktjs-vtable:jsBrowserTest
```

新增或升级 npm 依赖后，刷新共享锁文件：

```bash
./gradlew kotlinUpgradePackageLock
```
