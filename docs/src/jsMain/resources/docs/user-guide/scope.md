---
sidebar_position: 6
title: Package coverage
---

# Package coverage

The scope is "the open-source packages of VTable", not a selection of features. This page is the
checklist; the live version with per-item details is
[`docs/development/api-coverage.md`](https://github.com/shijianjs/ktjs-vtable/blob/main/docs/development/api-coverage.md).

```mermaid
flowchart LR
    U["the @visactor/vtable family"] --> W["wrapped: vtable + 7 sibling packages<br/>one module: every package mirrors its upstream directories"]
    U --> N["not planned: react / vue / openinula bindings"]
    W --> M["io.github.shijianjs.ktjs.vtable<br/>878 reachable declarations, 400 files"]
```


## Wrapped

| Package | Kotlin home | Notes |
| --- | --- | --- |
| `@visactor/vtable` | `io.github.shijianjs.ktjs.vtable` + sub-packages mirroring `es/` | `ListTable`, `PivotTable`, `PivotChart`, events, themes, `register`. 878 reachable declarations, 400 files across all packages |
| `@visactor/vtable-editors` | `io.github.shijianjs.ktjs.vtable.editors` | `InputEditor`, `TextAreaEditor`, `DateInputEditor`, `ListEditor`; imports the package root because upstream exports only `.` |
| `@visactor/vtable-export` | `…vtable.export.csv` / `.excel` / `.util` | `exportVTableToCsv`, `exportVTableToExcel`, `downloadCsv`, `downloadExcel` |
| `@visactor/vtable-search` | `…vtable.search.searchComponent` | `SearchComponent` and its option/result types |
| `@visactor/vtable-plugins` | `…vtable.plugins` + mirrored sub-packages (`.filter`, `.history`, `.autoFill`, `.contextmenu`, …) | `TableExportPlugin`, `ContextMenuPlugin`, `HistoryPlugin`, `FilterPlugin`, … |
| `@visactor/vtable-gantt` | `…vtable.gantt` + `.tsTypes`, `.scenegraph`, `.event`, … | `Gantt`, `GanttConstructorOptions`, `ITimelineScale`, … |
| `@visactor/vtable-sheet` | `…vtable.sheet.components` / `.tsTypes` / `.formula` / … | `VTableSheet`, `IVTableSheetOptions`, `ISheetDefine`, … |
| `@visactor/vtable-calendar` | `…vtable.calendar` + `.custom`, `.event` | `Calendar`, `CalendarConstructorOptions`, … |

All eight packages share one Gradle module: they share an upstream version and a release cadence, so
splitting them would only add a Maven version per release. Inside the module every npm package is a
root Kotlin package whose sub-packages mirror the upstream directories.

## Not planned

| Package | Reason |
| --- | --- |
| `@visactor/react-vtable` | a React component; Kotlin/JS callers construct the table directly |
| `@visactor/vue-vtable` | Vue binding, same reason |
| `@visactor/openinula-vtable` | OpenInula binding, same reason |

These are framework bindings rather than tables: wrapping them would produce declarations that no
Kotlin/JS application can use without pulling in the corresponding framework.
