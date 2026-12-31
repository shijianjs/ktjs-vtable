package demo.page.pivot

import demo.page.installVTableStyles
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.vtable.core.BaseTable
import io.github.shijianjs.ktjs.vtable.PivotTable
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import io.github.shijianjs.ktjs.vtable.dsl.pivotTableOptions
import io.github.shijianjs.ktjs.vtable.dsl.records
import io.github.shijianjs.ktjs.vtable.dsl.row
import io.github.shijianjs.ktjs.vtable.tsTypes.IIndicatorOrString3
import io.github.shijianjs.ktjs.vtable.tsTypes.IPivotTableDataConfig
import io.github.shijianjs.ktjs.vtable.tsTypes.IRowDimensionOrString6
import kotlin.js.unsafeCast
import js.objects.unsafeJso
import kotlin.js.JsAny
import web.animations.requestAnimationFrame
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName
import demo.dataTableAttr

/** Upstream pivot options take dimension/indicator objects; only the fields the demo uses are typed. */
private external interface PivotDimension {
    var dimensionKey: String
    var title: String?
}

private external interface PivotIndicator {
    var indicatorKey: String
    var title: String?
}

private external interface PivotAggregationRule {
    var indicatorKey: String
    var field: String
    var aggregationType: String
}

private external interface PivotDataConfig {
    var aggregationRules: Array<PivotAggregationRule>
}

/**
 * The pivot table: two indicators over two dimensions.
 */
internal class PivotPage : DemoPage() {

    private var table: BaseTable? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "pivot"
        inlineStyle.apply {
            height = 240.px
        }
    }

    init {
        val section = SectionBlock.NAME { show() }
        pivotTexts.bind(section.heading) { textContent = it.tableHeading }
        pivotTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(ExampleBox.NAME { add(host) })
        body.append(section.root)

        createOnceMounted()
        pivotTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
            // Dimension titles and the record values are baked in at construction: rebuild the canvas.
            table?.release()
            table = null
            host.replaceChildren()
            createOnceMounted()
        }
    }

    private fun createOnceMounted() {
        if (table != null) return
        if (!host.isConnected || host.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        installVTableStyles(host)
        table = PivotTable(host, options())
    }

    private fun options() = pivotTableOptions {
        records(
            row("region" to pivotTexts.current.east, "category" to pivotTexts.current.categoryA, "sales" to 120.0, "profit" to 30.0),
            row("region" to pivotTexts.current.east, "category" to pivotTexts.current.categoryB, "sales" to 90.0, "profit" to 18.0),
            row("region" to pivotTexts.current.west, "category" to pivotTexts.current.categoryA, "sales" to 150.0, "profit" to 42.0),
            row("region" to pivotTexts.current.west, "category" to pivotTexts.current.categoryB, "sales" to 60.0, "profit" to 12.0),
        )
        rows = arrayOf<JsAny>(
            unsafeJso<PivotDimension> {
                dimensionKey = "region"
                title = pivotTexts.current.dimRegion
            },
        ).unsafeCast<Array<IRowDimensionOrString6>>()
        columns = arrayOf<JsAny>(
            unsafeJso<PivotDimension> {
                dimensionKey = "category"
                title = pivotTexts.current.dimCategory
            },
        )
        indicators = arrayOf<JsAny>(
            unsafeJso<PivotIndicator> {
                indicatorKey = "sales"
                title = pivotTexts.current.indSales
            },
            unsafeJso<PivotIndicator> {
                indicatorKey = "profit"
                title = pivotTexts.current.indProfit
            },
        ).unsafeCast<Array<IIndicatorOrString3>>()
        dataConfig = unsafeJso<PivotDataConfig> {
            aggregationRules = arrayOf(
                unsafeJso<PivotAggregationRule> {
                    indicatorKey = "sales"
                    field = "sales"
                    aggregationType = "SUM"
                },
                unsafeJso<PivotAggregationRule> {
                    indicatorKey = "profit"
                    field = "profit"
                    aggregationType = "SUM"
                },
            )
        }.unsafeCast<IPivotTableDataConfig>()
        widthMode = StandardOrAdaptiveOrAutoWidths.standard
    }

    companion object : PivotPageDefaultReference() {

        private val pivotEnglish: PivotTexts = PivotTexts(
            i18nLang = Langs.EN,
            title = "Pivot table",
            summary = "Rows and columns are dimensions, indicators are aggregated values: the same flat records " +
                "arranged by region and category.",
            tableHeading = "Aggregated view",
            hint = "Drag a row-header cell to reorder the dimensions; the indicators are summed, as the " +
                "`aggregationType` says.",
            dimRegion = "Region",
            dimCategory = "Category",
            indSales = "Sales",
            indProfit = "Profit",
            east = "East",
            west = "West",
            categoryA = "Category A",
            categoryB = "Category B",
        )
        private val pivotChinese: PivotTexts = PivotTexts(
            i18nLang = Langs.ZH_HANS,
            title = "透视表",
            summary = "行与列是维度，指标是聚合后的数值：同一批平坦记录，按区域与类别重排。",
            tableHeading = "聚合视图",
            hint = "拖动行表头单元格可以调整维度顺序；指标按 `aggregationType` 求和。",
            dimRegion = "区域",
            dimCategory = "类别",
            indSales = "销售额",
            indProfit = "利润",
            east = "华东",
            west = "西部",
            categoryA = "类别 A",
            categoryB = "类别 B",
        )
        private val pivotTexts: Translations<PivotTexts> = Translations(pivotEnglish, pivotChinese)
    }
}
