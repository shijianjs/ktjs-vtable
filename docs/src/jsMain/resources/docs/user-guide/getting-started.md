---
sidebar_position: 2
title: Getting started
---

# Getting started

## Install

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-vtable:1.26.9-kt.1")
}
```

The module declares all eight open-source npm packages (`@visactor/vtable`, `-editors`, `-export`,
`-search`, `-plugins`, `-gantt`, `-sheet`, `-calendar`) as npm dependencies, so a consumer does not add
them separately. All are MIT-licensed; nothing else from VTable is pulled in.

## A first table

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
            textColumn("name", "Name", 150.0),
            textColumn("role", "Role", 160.0),
            textColumn("city", "City", 130.0),
        )
        records(
            row("name" to "Ada Lovelace", "role" to "Analytical engine", "city" to "London"),
            row("name" to "Grace Hopper", "role" to "Compiler", "city" to "New York"),
        )
        frozenColCount = 1.0
        widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
    })
}
```

The size comes from CSS, because the element must be sized before the table is constructed:

```css
.table-host {
    width: 100%;
    height: 460px;
}
```

Two details matter:

- **The container needs a size before the table is constructed.** VTable measures its container; a
  zero-height element produces a zero-height canvas. `ListTable` appends its own `<div>` and `<canvas>`
  inside the element you pass.
- **`ListTable(options)` also works** when the options object carries `container`. The two-argument form
  is the one the demo uses.

```mermaid
flowchart TD
    A["implementation(io.github.shijianjs:ktjs-vtable)"] --> B["the module declares the 8 open-source<br/>VTable npm packages itself"]
    B --> C["ListTable(container, listTableOptions { … })"]
    C --> D["VTable appends its div + canvas<br/>inside the container, so the size must come from CSS"]
    D --> E["the table paints into the canvas"]
```

## Where the declarations live

The base package is `io.github.shijianjs.ktjs.vtable`; every npm package is a root Kotlin package and
its sub-packages mirror the upstream source directories. Common imports:

| Declaration | Package |
| --- | --- |
| `ListTable`, `PivotTable`, `PivotChart` | `io.github.shijianjs.ktjs.vtable` |
| `BaseTable` | `io.github.shijianjs.ktjs.vtable.core` |
| `ListTableConstructorOptions`, `PivotTableConstructorOptions`, `StandardOrAdaptiveOrAutoWidths` | `io.github.shijianjs.ktjs.vtable.tsTypes` |
| `ColumnDefine`, `TextColumnDefine`, `GroupColumnDefine` | `io.github.shijianjs.ktjs.vtable.tsTypes.listTable.define` |
| `InputEditor`, `TextAreaEditor`, `DateInputEditor`, `IEditor` | `io.github.shijianjs.ktjs.vtable.editors` |
| `exportVTableToCsv`, `IVTable` | `io.github.shijianjs.ktjs.vtable.export.csv` |
| `exportVTableToExcel` | `io.github.shijianjs.ktjs.vtable.export.excel` |
| `downloadCsv`, `downloadExcel` | `io.github.shijianjs.ktjs.vtable.export.util` |
| `SearchComponent`, `SearchComponentOption` | `io.github.shijianjs.ktjs.vtable.search.searchComponent` |
| `TableExportPlugin`, `ContextMenuPlugin`, `FilterPlugin`, `IVTablePlugin` | `io.github.shijianjs.ktjs.vtable.plugins` |
| `HistoryPlugin` | `io.github.shijianjs.ktjs.vtable.plugins.history` |
| `Gantt` | `io.github.shijianjs.ktjs.vtable.gantt` |
| `GanttConstructorOptions`, `ITimelineScale` | `io.github.shijianjs.ktjs.vtable.gantt.tsTypes` |
| `VTableSheet` | `io.github.shijianjs.ktjs.vtable.sheet.components` |
| `IVTableSheetOptions`, `ISheetDefine` | `io.github.shijianjs.ktjs.vtable.sheet.tsTypes` |
| `Calendar`, `CalendarConstructorOptions` | `io.github.shijianjs.ktjs.vtable.calendar` |
| `listTableOptions`, `pivotTableOptions`, `textColumn`, `row` | `io.github.shijianjs.ktjs.vtable.dsl` |

## Next

- [List table](list-table.md) — columns, records, grouping and the DSL helpers.
- [Pivot table](pivot-table.md) — dimensions, indicators and aggregation.
- [Themes and editors](themes-and-editors.md) — styling, cell editing and events.

For the repository build, tests and the documentation site, see the
[development quick start](../development/quick-start.md).
