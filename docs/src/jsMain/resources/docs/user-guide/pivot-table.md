---
sidebar_position: 4
title: Pivot table
---

# Pivot table

`PivotTable` aggregates the same flat records by row and column dimensions. The options type is
`PivotTableConstructorOptions`, and `pivotTableOptions { }` builds it the same way
`listTableOptions` builds the list options.

```mermaid
flowchart TD
    R["records(row(region, category, sales))"] --> OPT["pivotTableOptions { rows / columns / indicators }"]
    AGG["aggregationType: SUM / COUNT / AVG / …<br/>a custom aggregator is reachable through register"] --> OPT
    OPT --> LIST["PivotTable(container, options)<br/>the same records, aggregated by dimensions"]
    OPT --> CHART["PivotChart(container, options)<br/>each indicator carries a chartSpec, VChart's own option tree"]
```


## Dimensions and indicators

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
        row("region" to "East", "category" to "A", "sales" to 120.0),
        row("region" to "West", "category" to "A", "sales" to 150.0),
    )
    rows = arrayOf<JsAny>(unsafeJso<PivotDimension> { dimensionKey = "region"; title = "Region" })
    columns = arrayOf<JsAny>(unsafeJso<PivotDimension> { dimensionKey = "category"; title = "Category" })
    indicators = arrayOf<JsAny>(
        unsafeJso<PivotIndicator> { indicatorKey = "sales"; title = "Sales" },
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

- Dimensions are keyed by `dimensionKey` (`rows` / `columns` are `Array<JsAny>` upstream, so declare
  the shape you use as above).
- Indicators are keyed by `indicatorKey`; the aggregation lives in
  `dataConfig.aggregationRules`, where each rule names the indicator and the field it aggregates.
  `aggregationType` is the string the upstream aggregator registry understands (`SUM`, `COUNT`,
  `AVG`, …); a registered custom aggregator is reachable through `register` (see
  [Themes and editors](themes-and-editors.md)).
- `records` accepts rows built with `row(...)`, exactly as the list table does.
- `IPivotTableDataConfig`, `AggregationRule` and `ArrayStringOrString9` come from the generated
  `tsTypes` packages.

## Pivot chart

`PivotChart` takes `PivotChartConstructorOptions` and renders a chart inside the cells. Its
indicators are chart indicators: each one carries a `chartSpec`, so the option object is built with
`pivotChartOptions { }` and the indicator objects come from the generated declarations — the DSL
deliberately does not invent a shape for them, because chart specs are VChart's own option tree.

## What the pivot table does not do

The wrapper does not re-implement any aggregation or layout logic: `PivotTable` and `PivotChart` are
the upstream classes, constructed with typed options. If an upstream option is not reachable through
the DSL, set it directly on the options object.

## Next

- [Themes and editors](themes-and-editors.md) — why both tables look the way they do, and how cells
  become editable.
- [Package coverage](scope.md) — what is wrapped today, and what is still pending.
