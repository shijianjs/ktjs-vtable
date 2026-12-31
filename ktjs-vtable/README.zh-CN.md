# ktjs-vtable

VisActor VTable 1.26.9 开源、MIT 许可包的 Kotlin/JS 绑定：`@visactor/vtable`、`-editors`、`-export`、
`-search`、`-plugins`、`-gantt`、`-sheet`、`-calendar`。一个 Gradle 模块；核心包的 Kotlin 子包镜像上游目录
（`core`、`tsTypes`、`components` 等），其余包各占一个扁平子包（`editors`、`export`、`search`、`plugins`、
`gantt`、`sheet`、`calendar`），共 356 个生成文件。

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
| `…vtable.export` | `exportVTableToCsv`、`exportVTableToExcel`、`downloadCsv`、`downloadExcel`、`IVTable` |
| `…vtable.search` | `SearchComponent`、`SearchComponentOption` |
| `…vtable.plugins` | `TableExportPlugin`、`ContextMenuPlugin`、`HistoryPlugin`、`FilterPlugin` 等 |
| `…vtable.gantt` | `Gantt`、`GanttConstructorOptions`、`ITimelineScale` 等 |
| `…vtable.sheet` | `VTableSheet`、`IVTableSheetOptions`、`ISheetDefine` 等 |
| `…vtable.calendar` | `Calendar`、`CalendarConstructorOptions` 等 |
| `…vtable.dsl` | 手写助手：`listTableOptions`、`textColumn`、`row`、`VTable` |

带连字符的目录转成小驼峰包段（`bodyHelper`、`headerHelper`、`tsTypes`、`getDataPath`）。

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
