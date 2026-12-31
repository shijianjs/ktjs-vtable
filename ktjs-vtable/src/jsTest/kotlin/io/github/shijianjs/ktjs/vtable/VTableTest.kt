package io.github.shijianjs.ktjs.vtable

import io.github.shijianjs.ktjs.vtable.calendar.Calendar
import io.github.shijianjs.ktjs.vtable.calendar.CalendarConstructorOptions
import io.github.shijianjs.ktjs.vtable.dsl.*
import io.github.shijianjs.ktjs.vtable.editors.IEditor
import io.github.shijianjs.ktjs.vtable.editors.InputEditor
import io.github.shijianjs.ktjs.vtable.export.csv.IVTable
import io.github.shijianjs.ktjs.vtable.export.csv.exportVTableToCsv
import io.github.shijianjs.ktjs.vtable.gantt.Gantt
import io.github.shijianjs.ktjs.vtable.gantt.tsTypes.GanttConstructorOptions
import io.github.shijianjs.ktjs.vtable.gantt.tsTypes.GanttConstructorOptionsTimelineHeaderOptions
import io.github.shijianjs.ktjs.vtable.gantt.tsTypes.IGridVerticalLineDependenceOnTimeScales
import io.github.shijianjs.ktjs.vtable.gantt.tsTypes.ITimelineScale
import io.github.shijianjs.ktjs.vtable.plugins.ContextMenuOptions
import io.github.shijianjs.ktjs.vtable.plugins.ContextMenuPlugin
import io.github.shijianjs.ktjs.vtable.plugins.history.HistoryPlugin
import io.github.shijianjs.ktjs.vtable.plugins.TableExportPlugin
import io.github.shijianjs.ktjs.vtable.plugins.TableExportPluginOptions
import io.github.shijianjs.ktjs.vtable.search.searchComponent.SearchComponent
import io.github.shijianjs.ktjs.vtable.search.searchComponent.SearchComponentOption
import io.github.shijianjs.ktjs.vtable.sheet.tsTypes.ISheetDefine
import io.github.shijianjs.ktjs.vtable.sheet.tsTypes.IVTableSheetOptions
import io.github.shijianjs.ktjs.vtable.sheet.components.VTableSheet
import io.github.shijianjs.ktjs.vtable.tsTypes.IIndicatorOrString3
import io.github.shijianjs.ktjs.vtable.tsTypes.IPivotTableDataConfig
import io.github.shijianjs.ktjs.vtable.tsTypes.IRowDimensionOrString6
import io.github.shijianjs.ktjs.vtable.tsTypes.ITableThemeDefine
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import io.github.shijianjs.ktjs.vtable.tsTypes.listTable.define.GroupColumnDefine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import js.objects.unsafeJso
import web.dom.document
import web.html.HTMLElement
import web.html.HtmlTagName

/** The pivot options take dimension objects keyed by `dimensionKey`. */
private external interface TestPivotDimension {
    var dimensionKey: String
    var title: String?
}

/** Indicators are keyed by `indicatorKey`; the aggregation lives in `dataConfig`. */
private external interface TestPivotIndicator {
    var indicatorKey: String
    var title: String?
}

private external interface TestAggregationRule {
    var indicatorKey: String
    var field: String
    var aggregationType: String
}

private external interface TestPivotDataConfig {
    var aggregationRules: Array<TestAggregationRule>
}

/**
 * Smoke tests against the real upstream packages: every case builds a table in a sized container,
 * the way a browser application would. A table measures its container, so the host is given an
 * explicit width and height before the constructor runs.
 */
class VTableTest {
    private fun host(): HTMLElement {
        val element = document.createElement(HtmlTagName.div).unsafeCast<HTMLElement>()
        element.setAttribute("style", "width: 640px; height: 400px;")
        document.body?.append(element)
        return element
    }

    private fun cleanup(vararg hosts: HTMLElement) {
        hosts.forEach { it.remove() }
    }

    @Test
    fun listTableRendersTheRecordsItWasGiven() {
        val host = host()
        val table = ListTable(host, listTableOptions {
            columns(
                textColumn("name", "Name", 160.0),
                textColumn("role", "Role", 160.0),
            )
            records(
                row("name" to "Ada Lovelace", "role" to "Analytical Engine"),
                row("name" to "Grace Hopper", "role" to "Compiler"),
                row("name" to "Katherine Johnson", "role" to "Orbital mechanics"),
            )
            frozenColCount = 1.0
            widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
        })

        assertEquals(3.0, table.typedRecordsCount, "every row built by the DSL reaches the table")
        assertEquals(2, table.columns.size, "two columns were handed to the constructor")

        table.release()
        cleanup(host)
    }

    @Test
    fun groupColumnKeepsItsChildren() {
        val options = listTableOptions {
            columns(
                textColumn("name", "Name", 120.0),
                groupColumn(
                    "2025",
                    textColumn("q1", "Q1", 80.0),
                    textColumn("q2", "Q2", 80.0),
                ),
            )
        }

        assertEquals(2, options.columns?.size, "a group is one top-level column")
        val group = options.columns?.get(1)
        assertEquals(2, group?.unsafeCast<GroupColumnDefine>()?.columns?.size, "the group keeps both children")
    }

    @Test
    fun themesResolveByNameAndFallBack() {
        val host = host()
        val table = ListTable(host, listTableOptions {
            columns(textColumn("name", "Name", 160.0))
            records(row("name" to "Ada"))
            theme = VTable.themeOr("dark").unsafeCast<ITableThemeDefine>()
        })

        assertNotNull(VTable.theme("dark"), "a built-in theme is reachable by name")
        assertNotNull(VTable.theme("default"))
        assertNull(VTable.theme("no-such-theme"), "an unknown name resolves to null")
        assertEquals(
            VTable.theme("default")?.unsafeCast<JsAny>(),
            VTable.themeOr("no-such-theme").unsafeCast<JsAny>(),
            "themeOr falls back to the default theme",
        )

        table.release()
        cleanup(host)
    }

    @Test
    fun literalConstantsKeepTheUpstreamStrings() {
        assertEquals("adaptive", StandardOrAdaptiveOrAutoWidths.adaptive.unsafeCast<String>())
        assertEquals("standard", StandardOrAdaptiveOrAutoWidths.standard.unsafeCast<String>())
        assertEquals("autoWidth", StandardOrAdaptiveOrAutoWidths.autoWidth.unsafeCast<String>())
    }

    @Test
    fun editorIsRegisteredUnderTheNameAColumnUses() {
        val inputEditor = InputEditor(null)
        editor("inline-input", inputEditor.unsafeCast<IEditor>())

        // The registry returns the same object it stored, so a column named "inline-input" gets it.
        val registered = io.github.shijianjs.ktjs.vtable.editor("inline-input", null)
        assertTrue(registered.unsafeCast<InputEditor>() === inputEditor)
    }

    @Test
    fun pivotTableAcceptsDimensionsAndIndicators() {
        val host = host()
        val options = pivotTableOptions {
            records(
                row("region" to "East", "category" to "A", "sales" to 120.0),
                row("region" to "West", "category" to "A", "sales" to 150.0),
            )
            rows = arrayOf<JsAny>(unsafeJso<TestPivotDimension> { dimensionKey = "region"; title = "Region" })
                .unsafeCast<Array<IRowDimensionOrString6>>()
            columns = arrayOf<JsAny>(unsafeJso<TestPivotDimension> { dimensionKey = "category"; title = "Category" })
            indicators = arrayOf<JsAny>(
                unsafeJso<TestPivotIndicator> { indicatorKey = "sales"; title = "Sales" },
            ).unsafeCast<Array<IIndicatorOrString3>>()
            dataConfig = unsafeJso<TestPivotDataConfig> {
                aggregationRules = arrayOf(
                    unsafeJso<TestAggregationRule> {
                        indicatorKey = "sales"
                        field = "sales"
                        aggregationType = "SUM"
                    },
                )
            }.unsafeCast<IPivotTableDataConfig>()
        }
        val table = PivotTable(host, options)

        assertNotNull(table, "the pivot table constructs from the typed options")
        assertTrue(table.getLayoutRowTreeCount() > 0, "the row dimension has a header tree")
        assertTrue(table.getLayoutColumnTreeCount() > 0, "the column dimension has a header tree")

        table.release()
        cleanup(host)
    }

    @Test
    fun exportSubpackageExportsTheTableAsCsv() {
        val host = host()
        val table = ListTable(host, listTableOptions {
            columns(
                textColumn("name", "Name", 160.0),
                textColumn("role", "Role", 160.0),
            )
            records(
                row("name" to "Ada Lovelace", "role" to "Analytical Engine"),
                row("name" to "Grace Hopper", "role" to "Compiler"),
            )
        })

        val csv = exportVTableToCsv(table.unsafeCast<IVTable>(), null)
        assertTrue(csv.contains("Ada Lovelace"), "the CSV carries the table rows")
        assertTrue(csv.contains("Grace Hopper"))

        table.release()
        cleanup(host)
    }

    @Test
    fun searchSubpackageFindsCellsInTheTable() {
        val host = host()
        val table = ListTable(host, listTableOptions {
            columns(
                textColumn("name", "Name", 160.0),
                textColumn("role", "Role", 160.0),
            )
            records(
                row("name" to "Ada Lovelace", "role" to "Analytical Engine"),
                row("name" to "Grace Hopper", "role" to "Compiler"),
            )
        })
        val search = SearchComponent(unsafeJso<SearchComponentOption> {
            this.table = table.unsafeCast<IVTable>()
        })

        val result = search.search("Hopper")
        assertTrue(result.results.isNotEmpty(), "the component finds the matching row")
        assertEquals(1.0, result.results.size.toDouble())

        search.clear()
        table.release()
        cleanup(host)
    }

    @Test
    fun pluginsSubpackageConstructsUpstreamPlugins() {
        val exportPlugin = TableExportPlugin(unsafeJso<TableExportPluginOptions> {})
        val contextMenu = ContextMenuPlugin(unsafeJso<ContextMenuOptions> {})
        val history = HistoryPlugin(null)

        assertNotNull(exportPlugin, "TableExportPlugin builds from its options")
        assertNotNull(contextMenu, "ContextMenuPlugin builds from an empty option object")
        assertNotNull(history, "HistoryPlugin builds without options")

        val host = host()
        val table = ListTable(host, listTableOptions {
            columns(textColumn("name", "Name", 160.0))
            records(row("name" to "Ada Lovelace"))
        })
        assertNotNull(table, "a table can still be built alongside plugin construction")

        table.release()
        cleanup(host)
    }

    @Test
    fun ganttSubpackageConstructsFromMinimalOptions() {
        val host = host()
        val gantt = Gantt(host, unsafeJso<GanttConstructorOptions> {
            records = arrayOf<JsAny>()
            timelineHeader = unsafeJso<GanttConstructorOptionsTimelineHeaderOptions> {
                scales = arrayOf(
                    unsafeJso<ITimelineScale> {
                        unit = IGridVerticalLineDependenceOnTimeScales.day
                        step = 1.0
                    },
                )
            }
        })

        assertNotNull(gantt, "the gantt constructs from typed options")
        assertNotNull(gantt.getElement(), "the gantt creates its root element")

        cleanup(host)
    }

    @Test
    fun sheetSubpackageShowsTheInitialSheet() {
        val host = host()
        val sheet = VTableSheet(host, unsafeJso<IVTableSheetOptions> {
            sheets = arrayOf(
                unsafeJso<ISheetDefine> {
                    sheetTitle = "Sheet1"
                    sheetKey = "sheet1"
                    columnCount = 5.0
                    rowCount = 10.0
                },
            )
        })

        assertEquals(1.0, sheet.getSheetCount(), "the initial sheet is registered")
        assertEquals("Sheet1", sheet.getSheet("sheet1")?.sheetTitle)

        sheet.release()
        cleanup(host)
    }

    @Test
    fun calendarSubpackageRendersTheCurrentMonth() {
        val host = host()
        val calendar = Calendar(host, unsafeJso<CalendarConstructorOptions> { })

        assertNotNull(calendar.getYearAndMonth(), "the calendar resolves a visible year and month")
        assertTrue(calendar.currentMonth > 0, "a month is selected")

        cleanup(host)
    }
}
