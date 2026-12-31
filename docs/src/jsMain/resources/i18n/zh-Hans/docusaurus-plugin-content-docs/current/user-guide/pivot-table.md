---
sidebar_position: 4
title: 透视表
---

# 透视表

`PivotTable` 把同一批平坦记录按行、列维度聚合。它的选项类型是 `PivotTableConstructorOptions`，
`pivotTableOptions { }` 的用法与 `listTableOptions` 一致。

```mermaid
flowchart TD
    R["records(row(region, category, sales))"] --> OPT["pivotTableOptions { rows / columns / indicators }"]
    AGG["aggregationType：SUM / COUNT / AVG / …<br/>自定义聚合走 register"] --> OPT
    OPT --> LIST["PivotTable(container, options)<br/>按行列维度聚合同一批记录"]
    OPT --> CHART["PivotChart(container, options)<br/>indicator 带 chartSpec，是 VChart 自己的选项树"]
```


## 维度与指标

```kotlin
private external interface PivotDimension {
    var dimensionKey: String
    var title: String?
}

private external interface PivotIndicator {
    var indicatorKey: String
    var title: String?
}

val options = pivotTableOptions {
    records(
        row("region" to "华东", "category" to "A", "sales" to 120.0),
        row("region" to "西部", "category" to "A", "sales" to 150.0),
    )
    rows = arrayOf<JsAny>(unsafeJso<PivotDimension> { dimensionKey = "region"; title = "区域" })
    columns = arrayOf<JsAny>(unsafeJso<PivotDimension> { dimensionKey = "category"; title = "类别" })
    indicators = arrayOf<JsAny>(
        unsafeJso<PivotIndicator> { indicatorKey = "sales"; title = "销售额" },
    )
    dataConfig = unsafeJso<IPivotTableDataConfig> {
        aggregationRules = arrayOf(
            unsafeJso<AggregationRule> {
                indicatorKey = "sales"
                field = ArrayStringOrString9("sales")
                aggregationType = "SUM"
            },
        )
    }
    widthMode = StandardOrAdaptiveOrAutoWidths.standard
}
PivotTable(container, options)
```

- 维度用 `dimensionKey` 标识（`rows` / `columns` 上游类型是 `Array<JsAny>`，用到的形状自己声明即可，如上）。
- 指标用 `indicatorKey` 标识；聚合配置在 `dataConfig.aggregationRules` 里，每条规则指明指标与要聚合的
  字段。`aggregationType` 是上游聚合器注册表认识的字符串（`SUM`、`COUNT`、`AVG` …），自定义聚合器通过
  `register` 注册，见 [主题与编辑器](themes-and-editors.md)。
- `records` 同样接收 `row(...)` 造出来的行，和列表一模一样。
- `IPivotTableDataConfig`、`AggregationRule`、`ArrayStringOrString9` 来自生成的 `tsTypes` 包。

## 透视图表

`PivotChart` 接收 `PivotChartConstructorOptions`，在单元格里画图。它的指标是图表指标：每个指标带一份
`chartSpec`，所以选项用 `pivotChartOptions { }` 构造，指标对象来自生成的声明——DSL 刻意没有为它发明
形状，因为 chart spec 就是 VChart 自己的选项树。

## 透视表不做什么

封装不重新实现任何聚合或布局逻辑：`PivotTable` 与 `PivotChart` 就是上游的类，只是用有类型的选项构造。
某个上游选项在 DSL 里够不到时，直接在选项对象上赋值。

## 接下来

- [主题与编辑器](themes-and-editors.md) — 两张表的外观从哪来，单元格怎么变成可编辑的。
- [包覆盖](scope.md) — 现在已经封装了什么，还差什么。
