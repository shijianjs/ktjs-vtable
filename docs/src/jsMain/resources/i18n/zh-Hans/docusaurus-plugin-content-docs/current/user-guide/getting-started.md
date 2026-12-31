---
sidebar_position: 2
title: 快速开始
---

# 快速开始

## 安装

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-vtable:1.26.9-kt.1")
}
```

模块已经把全部 8 个开源 npm 包（`@visactor/vtable`、`-editors`、`-export`、`-search`、`-plugins`、
`-gantt`、`-sheet`、`-calendar`）声明为依赖，使用方不必再加。它们都是 MIT 许可，不会额外拉进 VTable
的其它包。

## 第一张表

```kotlin
import io.github.shijianjs.ktjs.vtable.ListTable
import io.github.shijianjs.ktjs.vtable.dsl.*
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import web.cssom.ClassName
import web.dom.document
import web.html.HtmlTagName

fun main() {
    val container = document.createElement(HtmlTagName.div).apply {
        className = ClassName("table-host")
    }
    document.body.append(container)

    ListTable(container, listTableOptions {
        columns(
            textColumn("name", "姓名", 150.0),
            textColumn("role", "方向", 160.0),
            textColumn("city", "城市", 130.0),
        )
        records(
            row("name" to "Ada Lovelace", "role" to "分析引擎", "city" to "伦敦"),
            row("name" to "Grace Hopper", "role" to "编译器", "city" to "纽约"),
        )
        frozenColCount = 1.0
        widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
    })
}
```

尺寸来自 CSS，因为构造表格之前容器必须已经有尺寸：

```css
.table-host {
    width: 100%;
    height: 460px;
}
```

两处细节：

- **构造前容器必须有尺寸。** VTable 会测量容器；零高度的元素只会得到零高度的 canvas。`ListTable`
  会在你传入的元素里自己追加 `<div>` 与 `<canvas>`。
- **`ListTable(options)` 也可以**，前提是 options 里带了 `container`。演示页用的是两参数形式。

```mermaid
flowchart TD
    A["implementation(io.github.shijianjs:ktjs-vtable)"] --> B["模块自己声明 8 个<br/>VTable 开源 npm 包"]
    B --> C["ListTable(container, listTableOptions { … })"]
    C --> D["VTable 在容器里生成 div + canvas<br/>尺寸必须先由 CSS 给到容器"]
    D --> E["表格画进 canvas"]
```

## 声明在哪些包里

基础包是 `io.github.shijianjs.ktjs.vtable`：每个 npm 包一个根 Kotlin 包，其下子包镜像上游源码目录。常用
import：

| 声明 | 包 |
| --- | --- |
| `ListTable`、`PivotTable`、`PivotChart` | `io.github.shijianjs.ktjs.vtable` |
| `BaseTable` | `io.github.shijianjs.ktjs.vtable.core` |
| `ListTableConstructorOptions`、`PivotTableConstructorOptions`、`StandardOrAdaptiveOrAutoWidths` | `io.github.shijianjs.ktjs.vtable.tsTypes` |
| `ColumnDefine`、`TextColumnDefine`、`GroupColumnDefine` | `io.github.shijianjs.ktjs.vtable.tsTypes.listTable.define` |
| `InputEditor`、`TextAreaEditor`、`DateInputEditor`、`IEditor` | `io.github.shijianjs.ktjs.vtable.editors` |
| `exportVTableToCsv`、`IVTable` | `io.github.shijianjs.ktjs.vtable.export.csv` |
| `exportVTableToExcel` | `io.github.shijianjs.ktjs.vtable.export.excel` |
| `downloadCsv`、`downloadExcel` | `io.github.shijianjs.ktjs.vtable.export.util` |
| `SearchComponent`、`SearchComponentOption` | `io.github.shijianjs.ktjs.vtable.search.searchComponent` |
| `TableExportPlugin`、`ContextMenuPlugin`、`FilterPlugin`、`IVTablePlugin` | `io.github.shijianjs.ktjs.vtable.plugins` |
| `HistoryPlugin` | `io.github.shijianjs.ktjs.vtable.plugins.history` |
| `Gantt` | `io.github.shijianjs.ktjs.vtable.gantt` |
| `GanttConstructorOptions`、`ITimelineScale` | `io.github.shijianjs.ktjs.vtable.gantt.tsTypes` |
| `VTableSheet` | `io.github.shijianjs.ktjs.vtable.sheet.components` |
| `IVTableSheetOptions`、`ISheetDefine` | `io.github.shijianjs.ktjs.vtable.sheet.tsTypes` |
| `Calendar`、`CalendarConstructorOptions` | `io.github.shijianjs.ktjs.vtable.calendar` |
| `listTableOptions`、`pivotTableOptions`、`textColumn`、`row` | `io.github.shijianjs.ktjs.vtable.dsl` |

## 接下来

- [列表](list-table.md) — 列、数据行、分组表头与 DSL 助手。
- [透视表](pivot-table.md) — 维度、指标与聚合。
- [主题与编辑器](themes-and-editors.md) — 主题、单元格编辑与事件。

仓库自身的构建、测试与文档站见[开发快速开始](../development/quick-start.md)。
