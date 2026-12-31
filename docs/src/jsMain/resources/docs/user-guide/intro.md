---
slug: /intro
sidebar_position: 1
title: Introduction
---

# Introduction

`ktjs-vtable` is a Kotlin/JS wrapper for the open-source part of [VisActor VTable](https://github.com/VisActor/VTable),
the canvas table library published as `@visactor/vtable`. The declarations are generated from the
upstream `.d.ts` files, and a small hand-written DSL covers the everyday construction of tables, columns
and rows.

[Live demo](https://shijianjs.github.io/ktjs-vtable/demo/) ·
[API reference](https://shijianjs.github.io/ktjs-vtable/api/) ·
[Source](https://github.com/shijianjs/ktjs-vtable)

## Scope

| Upstream package | Contents | Status |
| --- | --- | --- |
| `@visactor/vtable` | `ListTable`, `PivotTable`, `PivotChart`, events, themes, `register` namespace | wrapped |
| `@visactor/vtable-editors` | input, text area and date input cell editors | wrapped |
| `@visactor/vtable-export` | CSV / Excel export | not started |
| `@visactor/vtable-search` | in-table search | not started |
| `@visactor/vtable-plugins` | selection, context menu and other plugins | not started |
| `@visactor/vtable-gantt` | Gantt view | not started |
| `@visactor/vtable-sheet` | spreadsheet view | not started |
| `@visactor/vtable-calendar` | calendar view | not started |
| `@visactor/react-vtable`, `-vue-vtable`, `-openinula-vtable` | framework bindings | deliberately excluded |

The framework bindings are excluded because Kotlin/JS applications construct tables directly and have
no use for React / Vue / OpenInula components. The pending packages are tracked in
[Package coverage](scope.md), which is the authoritative checklist.

Everything published is MIT-licensed: VTable itself is MIT, and the wrapper only adds declarations and
a thin DSL — the runtime code comes from the upstream packages.

## Repository layout

| Module | Role |
| --- | --- |
| `ktjs-vtable` | the published module: generated declarations plus the hand-written DSL |
| `demo` | the demo page, published under `/demo/` of the Pages site |
| `docs` | this documentation site, a Kotlin/JS module built with ktjs-docusaurus |

`ktjs-vtable/src/jsMain/kotlin/io/github/shijianjs/ktjs/vtable/` is generated and must not be edited by
hand. The directory tree of upstream `@visactor/vtable/es` becomes sub-packages
(`core`, `components`, `tsTypes`, …), and `@visactor/vtable-editors` has its own `editors` package. The
sibling `dsl` package is hand-written and the generator leaves it alone. How to regenerate the
declarations is described in [Generator and generated declarations](../development/generator.md).

```mermaid
flowchart LR
    NPM["@visactor/vtable"] -->|"generated from the upstream .d.ts"| GEN["vtable/ sub-packages<br/>generated, never edited"]
    GEN --> DSL["dsl/ the hand-written thin layer<br/>listTableOptions, columns, records"]
    NPM --> ED["@visactor/vtable-editors"]
    ED --> GEN
    DSL --> LT["ListTable"]
    DSL --> PT["PivotTable / PivotChart"]
    LT --> DEMO["demo page"]
    PT --> DEMO
```

## Versioning

Each module is versioned as `{upstream npm version}-kt.{revision}`: the upstream version is declared
once in the root `package.json`, and the revision lives in `wrapper-revisions.properties`. A working
tree always adds `-SNAPSHOT`, so a development build never impersonates the next release.

## Next

- [Getting started](getting-started.md) — add the dependency and build a first table.
- [List table](list-table.md) — columns, records and grouped headers.
- [Pivot table](pivot-table.md) — dimensions, indicators and aggregation.
- [Themes and editors](themes-and-editors.md) — themes, cell editors and events.
