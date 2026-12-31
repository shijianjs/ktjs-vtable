---
sidebar_position: 6
title: 包覆盖
---

# 包覆盖

范围是「VTable 的开源包」，不是挑几个功能。本页是清单；带逐项细节的版本在
[`docs/development/api-coverage.md`](https://github.com/shijianjs/ktjs-vtable/blob/main/docs/development/api-coverage.md)。

```mermaid
flowchart LR
    U["@visactor/vtable 生态"] --> W["已封装：vtable + 7 个子包<br/>同一个模块：每个包都镜像上游目录"]
    U --> N["不做：react / vue / openinula 绑定"]
    W --> M["io.github.shijianjs.ktjs.vtable<br/>878 条可达声明、400 个文件"]
```


## 已封装

| 包 | Kotlin 包 | 说明 |
| --- | --- | --- |
| `@visactor/vtable` | `io.github.shijianjs.ktjs.vtable` 及镜像 `es/` 的子包 | `ListTable`、`PivotTable`、`PivotChart`、事件、主题、`register`。全部包合计 878 个可达声明、400 个文件 |
| `@visactor/vtable-editors` | `io.github.shijianjs.ktjs.vtable.editors` | `InputEditor`、`TextAreaEditor`、`DateInputEditor`、`ListEditor`；上游只导出 `.`，所以从包根导入 |
| `@visactor/vtable-export` | `…vtable.export.csv` / `.excel` / `.util` | `exportVTableToCsv`、`exportVTableToExcel`、`downloadCsv`、`downloadExcel` |
| `@visactor/vtable-search` | `…vtable.search.searchComponent` | `SearchComponent` 及选项、结果类型 |
| `@visactor/vtable-plugins` | `…vtable.plugins` 及镜像子包（`.filter`、`.history`、`.autoFill`、`.contextmenu` 等） | `TableExportPlugin`、`ContextMenuPlugin`、`HistoryPlugin`、`FilterPlugin` 等 |
| `@visactor/vtable-gantt` | `…vtable.gantt` 及 `.tsTypes`、`.scenegraph`、`.event` 等 | `Gantt`、`GanttConstructorOptions`、`ITimelineScale` 等 |
| `@visactor/vtable-sheet` | `…vtable.sheet.components` / `.tsTypes` / `.formula` 等 | `VTableSheet`、`IVTableSheetOptions`、`ISheetDefine` 等 |
| `@visactor/vtable-calendar` | `…vtable.calendar` 及 `.custom`、`.event` | `Calendar`、`CalendarConstructorOptions` 等 |

8 个包共用一个 Gradle 模块：上游版本和发版节奏一致，拆开只会让每次发布多一个 Maven 版本。模块内每个 npm 包
是根 Kotlin 包，其下子包镜像上游目录。

## 明确不做

| 包 | 理由 |
| --- | --- |
| `@visactor/react-vtable` | React 组件；Kotlin/JS 调用方直接构造表格 |
| `@visactor/vue-vtable` | Vue 绑定，同上 |
| `@visactor/openinula-vtable` | OpenInula 绑定，同上 |

它们属于框架绑定而不是表格本身：封装出来只会得到「必须引入对应框架才能用」的声明。
