package demo.page.overview

import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.ink
import io.github.shijianjs.ktjs.demo.page.opensInNewTab
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import web.html.HtmlTagName
import demo.SiteMenu

/**
 * Landing page: what the library wraps, how it is consumed, where the reference lives.
 */
internal class OverviewPage : DemoPage() {

    init {
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = SiteMenu.DOCS_URL; opensInNewTab() }) { textContent = it.docsLink })
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = SiteMenu.API_URL; opensInNewTab() }) { textContent = it.apiLink })
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = SiteMenu.SOURCE_URL; opensInNewTab() }) { textContent = it.sourceLink })

        val purpose = SectionBlock.NAME { show() }
        overviewTexts.bind(purpose.heading) { textContent = it.purposeHeading }
        // One bound <li> per bullet, so a language switch rewrites each line in place.
        val bullets = HtmlTagName.ul {
            List(3) { index -> overviewTexts.bind(+HtmlTagName.li()) { textContent = it.bullets.getOrNull(index).orEmpty() } }
        }
        purpose.body.append(overviewTexts.bind(HtmlTagName.p()) { textContent = it.body }, bullets)

        val options = SectionBlock.NAME { show() }
        overviewTexts.bind(options.heading) { textContent = it.optionsHeading }
        options.body.append(
            overviewTexts.bind(HtmlTagName.p()) { textContent = it.optionsBody },
            Row.NAME { add(HtmlTagName.code { ink(); textContent = "listTableOptions { columns(textColumn(\"name\", \"Name\", 150.0)) }" }) },
        )

        val next = SectionBlock.NAME { show() }
        overviewTexts.bind(next.heading) { textContent = it.nextHeading }
        next.body.append(overviewTexts.bind(HtmlTagName.p()) { textContent = it.nextBody })

        body.append(purpose.root, options.root, next.root)
        overviewTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
        }
    }

    companion object : OverviewPageDefaultReference() {

        private val overviewEnglish: OverviewTexts = OverviewTexts(
            i18nLang = Langs.EN,
            title = "Overview",
            summary = "A Kotlin/JS wrapper for the open-source packages of VisActor VTable: list tables, pivot " +
                "tables and the editors that go with them.",
            docsLink = "Documentation",
            sourceLink = "Source repository",
            apiLink = "API reference",
            purposeHeading = "What it wraps",
            body = "VTable draws tables on a canvas: columns, records, frozen panes, themes and editors are all " +
                "options of one constructor. The wrapper keeps the generated declarations and adds a DSL on top, " +
                "so `listTableOptions { columns(textColumn(\"name\", \"Name\", 150.0)); records(…) }` describes " +
                "a table without a dictionary of strings.",
            bullets = listOf(
                "ListTable(host, listTableOptions { … }) — rows, columns, frozen panes.",
                "groupColumn(title, …) — a header over several columns.",
                "PivotTable(host, pivotTableOptions { rows = …; columns = …; indicators = … }) — the same rows, aggregated.",
            ),
            optionsHeading = "The host needs a size",
            optionsBody = "A canvas has no layout of its own: the table measures the element it was given at " +
                "construction and paints at that size. A host that is still zero-width when the table is built " +
                "produces an empty canvas that never fills in, so every page here waits for `clientWidth >= 200`.",
            nextHeading = "Reading order",
            nextBody = "The overview, then the tables: basic, grouped header and pivot; then the sibling packages — " +
                "export, search, plugins, Gantt, spreadsheet and calendar; then the interaction pages — editing, " +
                "themes and events.",
        )
        private val overviewChinese: OverviewTexts = OverviewTexts(
            i18nLang = Langs.ZH_HANS,
            title = "概览",
            summary = "VisActor VTable 开源部分的 Kotlin/JS 封装：列表、透视表，以及配套的编辑器。",
            docsLink = "使用文档",
            sourceLink = "源码仓库",
            apiLink = "API 文档",
            purposeHeading = "它封装了什么",
            body = "VTable 把表格画在 canvas 上：列、记录、冻结窗格、主题与编辑器都是同一个构造函数的选项。" +
                "封装保留生成声明，并在其上补一层 DSL，于是 " +
                "`listTableOptions { columns(textColumn(\"name\", \"Name\", 150.0)); records(…) }` 就能描述一张表，" +
                "而不是一堆字符串字典。",
            bullets = listOf(
                "ListTable(host, listTableOptions { … }) —— 行、列、冻结窗格。",
                "groupColumn(title, …) —— 跨若干列的表头。",
                "PivotTable(host, pivotTableOptions { rows = …; columns = …; indicators = … }) —— 同一批行，聚合展示。",
            ),
            optionsHeading = "宿主必须有尺寸",
            optionsBody = "canvas 没有自己的布局：表在构造时测量它拿到的元素、并按那个尺寸作画。宿主在创建时宽度还是 0，" +
                "画出来的就是一张永远不会补上的空白，所以这里每个页面都等 `clientWidth >= 200`。",
            nextHeading = "建议顺序",
            nextBody = "先看概览，再看表格：基础、分组表头、透视表；然后是子包页 —— 导出、搜索、插件、甘特图、电子表格与" +
                "日历；最后是交互页 —— 编辑、主题与事件。",
        )
        private val overviewTexts: Translations<OverviewTexts> = Translations(overviewEnglish, overviewChinese)
    }
}
