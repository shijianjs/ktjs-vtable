package demo.page.export

import demo.dataExportActionAttr
import demo.dataExportOutputAttr
import demo.dataTableAttr
import demo.page.installVTableStyles
import demo.page.samples.people
import demo.page.samples.toRecords
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vtable.ListTable
import io.github.shijianjs.ktjs.vtable.core.BaseTable
import io.github.shijianjs.ktjs.vtable.dsl.columns
import io.github.shijianjs.ktjs.vtable.dsl.listTableOptions
import io.github.shijianjs.ktjs.vtable.dsl.records
import io.github.shijianjs.ktjs.vtable.dsl.textColumn
import io.github.shijianjs.ktjs.vtable.export.csv.IVTable
import io.github.shijianjs.ktjs.vtable.export.util.downloadCsv
import io.github.shijianjs.ktjs.vtable.export.csv.exportVTableToCsv
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.cssom.px
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The export page: `@visactor/vtable-export` serialises the table to CSV, either shown in the page
 * or handed to the browser as a download.
 */
internal class ExportPage : DemoPage() {

    private var language: Lang = Langs.EN

    private var table: BaseTable? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "export"
        inlineStyle.apply {
            height = 240.px
        }
    }

    private val previewButton = VaadinTagName.button { dataExportActionAttr.value = "preview" }

    private val downloadButton = VaadinTagName.button { dataExportActionAttr.value = "download" }

    private val output: HTMLElement = HtmlTagName.pre {
        dataExportOutputAttr.value = ""
    }

    init {
        val section = SectionBlock.NAME { show() }
        exportTexts.bind(section.heading) { textContent = it.tableHeading }
        exportTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(
            ExampleBox.NAME { add(host) },
            Row.NAME { add(previewButton, downloadButton) },
            ExampleBox.NAME { add(output) },
        )
        body.append(section.root)

        previewButton.clickEvent.addHandler { preview() }
        downloadButton.clickEvent.addHandler { download() }

        createOnceMounted()
        exportTexts {
            val copy = it
            language = copy.i18nLang
            setTitle(copy.title)
            setSummary(copy.summary)
            previewButton.textContent = copy.previewLabel
            downloadButton.textContent = copy.downloadLabel
            output.textContent = copy.emptyOutput
            table?.release()
            table = null
            host.replaceChildren()
            createOnceMounted()
        }
    }

    private fun preview() {
        val current = table ?: return
        output.textContent = exportVTableToCsv(current.unsafeCast<IVTable>(), null)
    }

    private fun download() {
        val current = table ?: return
        val csv = exportVTableToCsv(current.unsafeCast<IVTable>(), null)
        @Suppress("UNUSED_EXPRESSION")
        downloadCsv(csv, "ktjs-vtable.csv")
    }

    private fun createOnceMounted() {
        if (table != null) return
        if (!host.isConnected || host.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        installVTableStyles(host)
        table = ListTable(host, options())
    }

    private fun options() = listTableOptions {
        columns(
            textColumn("name", exportTexts.current.colName, 150.0),
            textColumn("role", exportTexts.current.colRole, 180.0),
            textColumn("city", exportTexts.current.colCity, 140.0),
        )
        records(*people(language).toRecords())
        frozenColCount = 1.0
        widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
    }

    companion object : ExportPageDefaultReference() {

        private val exportEnglish: ExportTexts = ExportTexts(
            i18nLang = Langs.EN,
            title = "CSV export",
            summary = "`@visactor/vtable-export` reads the table back as CSV: `exportVTableToCsv(table, null)` " +
                "returns the text, `downloadCsv` saves it as a file.",
            tableHeading = "Export to CSV",
            hint = "Preview the CSV below, or download the same text as a file.",
            previewLabel = "Preview CSV",
            downloadLabel = "Download CSV",
            emptyOutput = "The exported CSV appears here.",
            colName = "Name",
            colRole = "Role",
            colCity = "City",
        )
        private val exportChinese: ExportTexts = ExportTexts(
            i18nLang = Langs.ZH_HANS,
            title = "CSV 导出",
            summary = "`@visactor/vtable-export` 把表格读回 CSV：`exportVTableToCsv(table, null)` 返回文本，" +
                "`downloadCsv` 把它存成文件。",
            tableHeading = "导出为 CSV",
            hint = "在下面预览 CSV，或者把同一段文本下载成文件。",
            previewLabel = "预览 CSV",
            downloadLabel = "下载 CSV",
            emptyOutput = "导出的 CSV 会显示在这里。",
            colName = "姓名",
            colRole = "方向",
            colCity = "城市",
        )
        private val exportTexts: Translations<ExportTexts> = Translations(exportEnglish, exportChinese)
    }
}
