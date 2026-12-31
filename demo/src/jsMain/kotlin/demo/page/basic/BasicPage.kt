package demo.page.basic

import demo.page.installVTableStyles
import demo.page.samples.people
import demo.page.samples.toRecords
import demo.dataTableAttr
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.vtable.core.BaseTable
import io.github.shijianjs.ktjs.vtable.ListTable
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import io.github.shijianjs.ktjs.vtable.dsl.columns
import io.github.shijianjs.ktjs.vtable.dsl.listTableOptions
import io.github.shijianjs.ktjs.vtable.dsl.records
import io.github.shijianjs.ktjs.vtable.dsl.textColumn
import web.animations.requestAnimationFrame
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The basic list table.
 *
 * VTable paints into a canvas, so the host needs a real width *and* height before the table is
 * constructed: a canvas created against a zero-width box stays empty and the browser never redoes it.
 */
internal class BasicPage : DemoPage() {

    /** The language the sample rows are written in; they are part of the content, not of the chrome. */
    private var language: Lang = Langs.EN

    private var table: BaseTable? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "basic"
        inlineStyle.apply {
            height = 320.px
        }
    }

    init {
        val section = SectionBlock.NAME { show() }
        basicTexts.bind(section.heading) { textContent = it.tableHeading }
        basicTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(ExampleBox.NAME { add(host) })
        body.append(section.root)

        createOnceMounted()
        basicTexts {
            val copy = it
            language = copy.i18nLang
            setTitle(copy.title)
            setSummary(copy.summary)
            // The column headers are baked into the table at construction, so a language switch rebuilds
            // it; the table is a canvas, there is no header node to rewrite.
            table?.release()
            table = null
            host.replaceChildren()
            createOnceMounted()
        }
    }

    /** Builds the table once the host is attached and laid out. */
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
            textColumn("name", basicTexts.current.colName, 150.0),
            textColumn("role", basicTexts.current.colRole, 180.0),
            textColumn("city", basicTexts.current.colCity, 140.0),
            textColumn("score", basicTexts.current.colScore, 100.0),
        )
        records(*people(language).toRecords())
        frozenColCount = 1.0
        widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
    }

    companion object : BasicPageDefaultReference() {

        private val basicEnglish: BasicTexts = BasicTexts(
            i18nLang = Langs.EN,
            title = "Basic table",
            summary = "Four text columns, one frozen column, adaptive width — everything built with the hand-written " +
                "DSL on top of the generated declarations.",
            tableHeading = "List table",
            hint = "Drag the header edge to resize a column; the first column is frozen, so it stays while the rest " +
                "scrolls sideways.",
            colName = "Name",
            colRole = "Role",
            colCity = "City",
            colScore = "Score",
        )
        private val basicChinese: BasicTexts = BasicTexts(
            i18nLang = Langs.ZH_HANS,
            title = "基础表格",
            summary = "四个文本列、一列冻结、宽度自适应 —— 全部用生成声明之上的手写 DSL 构造。",
            tableHeading = "列表",
            hint = "拖动表头边缘可以改列宽；第一列冻结，横向滚动时它不动。",
            colName = "姓名",
            colRole = "方向",
            colCity = "城市",
            colScore = "得分",
        )
        private val basicTexts: Translations<BasicTexts> = Translations(basicEnglish, basicChinese)
    }
}
