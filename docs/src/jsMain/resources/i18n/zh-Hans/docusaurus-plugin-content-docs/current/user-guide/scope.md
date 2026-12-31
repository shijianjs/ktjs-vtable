---
sidebar_position: 6
title: 包覆盖
---

# 包覆盖

范围是「VTable 的开源包」，不是挑几个功能。本页是清单；带逐项细节的版本在
[`docs/development/api-coverage.md`](https://github.com/shijianjs/ktjs-vtable/blob/main/docs/development/api-coverage.md)。

```mermaid
flowchart LR
    U["@visactor/vtable 生态"] --> W["已封装：vtable + vtable-editors<br/>同一个模块、子包镜像上游目录"]
    U --> P["待完成：export / search / plugins<br/>gantt / sheet / calendar"]
    U --> N["不做：react / vue / openinula 绑定"]
    W --> M["io.github.shijianjs.ktjs.vtable<br/>444 条可达声明、206 个文件"]
    P --> S["进入方式都一样：.d.ts → 生成器 → npm 依赖 → demo + 测试"]
```


## 已封装

| 包 | Kotlin 包 | 说明 |
| --- | --- | --- |
| `@visactor/vtable` | `io.github.shijianjs.ktjs.vtable` 及镜像子包 | `ListTable`、`PivotTable`、`PivotChart`、事件、主题、`register`。444 个可达声明、206 个文件 |
| `@visactor/vtable-editors` | `io.github.shijianjs.ktjs.vtable.editors` | `InputEditor`、`TextAreaEditor`、`DateInputEditor`、`ListEditor`；上游只导出 `.`，所以从包根导入 |

两个包共用一个 Gradle 模块：上游版本和发版节奏一致，拆开只会让每次发布多一个 Maven 版本。模块内部按上游的包与目录各自成 Kotlin 子包。

## 待完成

| 包 | 为什么还没做 |
| --- | --- |
| `@visactor/vtable-export` | 需要给生成器加第二个 npm 依赖，并为产出的文件补一套浏览器驱动的测试 |
| `@visactor/vtable-search` | 同样是生成步骤；搜索面板自己挂 DOM，还要配一个演示页 |
| `@visactor/vtable-plugins` | 插件选项会伸到 VChart 与 VRender 的类型里，生成器要先能解析那些 |
| `@visactor/vtable-gantt` | 选项面很大，且它自己的布局类型不在单个入口导出 |
| `@visactor/vtable-sheet` | 同甘特 |
| `@visactor/vtable-calendar` | 同甘特 |

每个待完成的包进入仓库的方式都与编辑器包相同：把它的 `.d.ts` 目录加进生成器调用、加 npm 依赖、重新生成，
再补演示与测试。

## 明确不做

| 包 | 理由 |
| --- | --- |
| `@visactor/react-vtable` | React 组件；Kotlin/JS 调用方直接构造表格 |
| `@visactor/vue-vtable` | Vue 绑定，同上 |
| `@visactor/openinula-vtable` | OpenInula 绑定，同上 |

它们属于框架绑定而不是表格本身：封装出来只会得到「必须引入对应框架才能用」的声明。
