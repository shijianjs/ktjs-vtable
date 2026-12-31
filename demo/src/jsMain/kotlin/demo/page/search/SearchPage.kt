package demo.page.search

import demo.dataSearchInputAttr
import demo.dataSearchResultAttr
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
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldElement
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldEvents
import io.github.shijianjs.ktjs.vtable.ListTable
import io.github.shijianjs.ktjs.vtable.core.BaseTable
import io.github.shijianjs.ktjs.vtable.dsl.columns
import io.github.shijianjs.ktjs.vtable.dsl.listTableOptions
import io.github.shijianjs.ktjs.vtable.dsl.records
import io.github.shijianjs.ktjs.vtable.dsl.textColumn
import io.github.shijianjs.ktjs.vtable.export.csv.IVTable
import io.github.shijianjs.ktjs.vtable.search.searchComponent.SearchComponent
import io.github.shijianjs.ktjs.vtable.search.searchComponent.SearchComponentOption
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import js.objects.unsafeJso
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.cssom.px
import web.events.addEventHandler
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The search page: `@visactor/vtable-search` highlights the cells whose text contains the query.
 */
internal class SearchPage : DemoPage() {

    private var language: Lang = Langs.EN

    private var table: BaseTable? = null

    private var search: SearchComponent? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "search"
        inlineStyle.apply {
            height = 260.px
        }
    }

    private val field: TextFieldElement = VaadinTagName.textField {
        dataSearchInputAttr.value = ""
    }

    private val result: HTMLElement = HtmlTagName.p {
        dataSearchResultAttr.value = ""
    }

    init {
        val section = SectionBlock.NAME { show() }
        searchTexts.bind(section.heading) { textContent = it.tableHeading }
        searchTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(
            Row.NAME { add(field) },
            ExampleBox.NAME { add(host) },
            Row.NAME { add(result) },
        )
        body.append(section.root)

        field.addEventHandler(TextFieldEvents.input) { runSearch() }

        createOnceMounted()
        searchTexts {
            val copy = it
            language = copy.i18nLang
            setTitle(copy.title)
            setSummary(copy.summary)
            field.label = copy.fieldLabel
            field.placeholder = copy.fieldPlaceholder
            table?.release()
            table = null
            search = null
            host.replaceChildren()
            result.textContent = copy.emptyResult
            createOnceMounted()
        }
    }

    private fun runSearch() {
        val component = search ?: return
        val query = field.value
        if (query.isEmpty()) {
            component.clear()
            result.textContent = searchTexts.current.emptyResult
            return
        }
        val found = component.search(query)
        result.textContent = searchTexts.current.resultPattern.replace("{count}", found.results.size.toString())
    }

    private fun createOnceMounted() {
        if (table != null) return
        if (!host.isConnected || host.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        installVTableStyles(host)
        val created = ListTable(host, options())
        table = created
        search = SearchComponent(unsafeJso<SearchComponentOption> {
            this.table = created.unsafeCast<IVTable>()
            autoJump = true
        })
    }

    private fun options() = listTableOptions {
        columns(
            textColumn("name", searchTexts.current.colName, 150.0),
            textColumn("role", searchTexts.current.colRole, 180.0),
            textColumn("city", searchTexts.current.colCity, 140.0),
        )
        records(*people(language).toRecords())
        frozenColCount = 1.0
        widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
    }

    companion object : SearchPageDefaultReference() {

        private val searchEnglish: SearchTexts = SearchTexts(
            i18nLang = Langs.EN,
            title = "Search",
            summary = "`@visactor/vtable-search` walks the table cells: `SearchComponent.search(query)` " +
                "returns the matches and highlights them in the canvas.",
            tableHeading = "Search the table",
            hint = "Type part of a name, role or city; matching cells are highlighted and the first match is scrolled into view.",
            fieldLabel = "Query",
            fieldPlaceholder = "Try \"Hopper\" or \"London\"",
            emptyResult = "No query yet.",
            resultPattern = "{count} matching cell(s).",
            colName = "Name",
            colRole = "Role",
            colCity = "City",
        )
        private val searchChinese: SearchTexts = SearchTexts(
            i18nLang = Langs.ZH_HANS,
            title = "搜索",
            summary = "`@visactor/vtable-search` 遍历表格单元格：`SearchComponent.search(query)` 返回命中项并在画布上高亮。",
            tableHeading = "在表格里搜索",
            hint = "输入姓名、方向或城市的一部分；命中的单元格会高亮，第一个命中项会滚到可见位置。",
            fieldLabel = "关键词",
            fieldPlaceholder = "试试 \"Hopper\" 或 \"伦敦\"",
            emptyResult = "还没有输入关键词。",
            resultPattern = "命中 {count} 个单元格。",
            colName = "姓名",
            colRole = "方向",
            colCity = "城市",
        )
        private val searchTexts: Translations<SearchTexts> = Translations(searchEnglish, searchChinese)
    }
}
