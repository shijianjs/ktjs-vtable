package demo.page.theme

import demo.page.installVTableStyles
import demo.page.samples.people
import demo.page.samples.toRecords
import demo.dataTableAttr
import demo.dataThemeActionAttr
import demo.dataThemeAttr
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
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import io.github.shijianjs.ktjs.vtable.core.BaseTable
import io.github.shijianjs.ktjs.vtable.tsTypes.ITableThemeDefine
import io.github.shijianjs.ktjs.vtable.ListTable
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import io.github.shijianjs.ktjs.vtable.dsl.VTable
import io.github.shijianjs.ktjs.vtable.dsl.columns
import io.github.shijianjs.ktjs.vtable.dsl.listTableOptions
import io.github.shijianjs.ktjs.vtable.dsl.records
import io.github.shijianjs.ktjs.vtable.dsl.textColumn
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.cssom.px
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The themes page: one table, three built-in themes, rebuilt on demand.
 */
internal class ThemePage : DemoPage() {

    private var language: Lang = Langs.EN

    private var themeName: String = "default"

    private var table: BaseTable? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "theme"
        dataThemeAttr.value = themeName
        inlineStyle.apply {
            height = 320.px
        }
    }

    private val buttons: List<ButtonElement> = THEMES.map { name ->
        VaadinTagName.button { dataThemeActionAttr.value = name }
    }

    init {
        val section = SectionBlock.NAME { show() }
        themeTexts.bind(section.heading) { textContent = it.tableHeading }
        themeTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(
            Row.NAME { add(*buttons.toTypedArray()) },
            ExampleBox.NAME { add(host) },
        )
        body.append(section.root)

        buttons.forEachIndexed { index, button ->
            button.clickEvent.addHandler { select(THEMES[index]) }
        }

        createOnceMounted()
        themeTexts {
            val copy = it
            language = copy.i18nLang
            setTitle(copy.title)
            setSummary(copy.summary)
            buttons.forEachIndexed { index, button ->
                button.textContent = copy.labels.getOrElse(index) { "" }
            }
            table?.release()
            table = null
            host.replaceChildren()
            createOnceMounted()
        }
    }

    /** Switches the theme and rebuilds the canvas: a theme is resolved when the table is constructed. */
    private fun select(name: String) {
        if (name == themeName) return
        themeName = name
        host.dataThemeAttr.value = themeName
        table?.release()
        table = null
        host.replaceChildren()
        createOnceMounted()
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
            textColumn("name", themeTexts.current.colName, 150.0),
            textColumn("role", themeTexts.current.colRole, 180.0),
            textColumn("score", themeTexts.current.colScore, 100.0),
        )
        records(*people(language).toRecords())
        widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
        this.theme = VTable.themeOr(themeName).unsafeCast<ITableThemeDefine>()
    }

    companion object : ThemePageDefaultReference() {
        private val themeEnglish: ThemeTexts = ThemeTexts(
            i18nLang = Langs.EN,
            title = "Themes",
            summary = "Themes are tables of design tokens: the built-in ones ship with the package and the wrapper " +
                "resolves them by name.",
            tableHeading = "Design tokens",
            hint = "Pick a theme: the table is rebuilt with that theme's tokens; the rows stay the same.",
            labels = listOf("Default", "Dark", "Bright"),
            colName = "Name",
            colRole = "Role",
            colScore = "Score",
        )
        private val themeChinese: ThemeTexts = ThemeTexts(
            i18nLang = Langs.ZH_HANS,
            title = "主题",
            summary = "主题是一组设计变量；内置主题随包发布，封装层按名字取用。",
            tableHeading = "设计变量",
            hint = "选一个主题：表格会用该主题的设计变量重建，行数据不变。",
            labels = listOf("默认", "深色", "明亮"),
            colName = "姓名",
            colRole = "方向",
            colScore = "得分",
        )
        private val themeTexts: Translations<ThemeTexts> = Translations(themeEnglish, themeChinese)
        /** The upstream theme names, in the order of the toolbar buttons. */
        private val THEMES: List<String> = listOf("default", "dark", "bright")
    }
}
