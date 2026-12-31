package demo.page.plugins

import demo.dataTableAttr
import demo.page.installVTableStyles
import demo.page.samples.people
import demo.page.samples.toRecords
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.vtable.ListTable
import io.github.shijianjs.ktjs.vtable.core.BaseTable
import io.github.shijianjs.ktjs.vtable.dsl.columns
import io.github.shijianjs.ktjs.vtable.dsl.listTableOptions
import io.github.shijianjs.ktjs.vtable.dsl.records
import io.github.shijianjs.ktjs.vtable.dsl.textColumn
import io.github.shijianjs.ktjs.vtable.plugins.ContextMenuOptions
import io.github.shijianjs.ktjs.vtable.plugins.ContextMenuPlugin
import io.github.shijianjs.ktjs.vtable.plugins.history.HistoryPlugin
import io.github.shijianjs.ktjs.vtable.plugins.IVTablePlugin
import io.github.shijianjs.ktjs.vtable.plugins.TableExportPlugin
import io.github.shijianjs.ktjs.vtable.plugins.TableExportPluginOptions
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import js.objects.unsafeJso
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The plugins page: `@visactor/vtable-plugins` attaches upstream plugins through the table's
 * `plugins` option — here the context menu, table export and history plugins.
 */
internal class PluginsPage : DemoPage() {

    private var language: Lang = Langs.EN

    private var table: BaseTable? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "plugins"
        inlineStyle.apply {
            height = 240.px
        }
    }

    init {
        val section = SectionBlock.NAME { show() }
        pluginsTexts.bind(section.heading) { textContent = it.tableHeading }
        pluginsTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(ExampleBox.NAME { add(host) })
        body.append(section.root)

        createOnceMounted()
        pluginsTexts {
            val copy = it
            language = copy.i18nLang
            setTitle(copy.title)
            setSummary(copy.summary)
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
        table = ListTable(host, options())
    }

    private fun options() = listTableOptions {
        columns(
            textColumn("name", pluginsTexts.current.colName, 150.0),
            textColumn("role", pluginsTexts.current.colRole, 180.0),
            textColumn("city", pluginsTexts.current.colCity, 140.0),
        )
        records(*people(language).toRecords())
        frozenColCount = 1.0
        widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
        plugins = arrayOf(
            ContextMenuPlugin(unsafeJso<ContextMenuOptions> {}).unsafeCast<IVTablePlugin>(),
            TableExportPlugin(unsafeJso<TableExportPluginOptions> {}).unsafeCast<IVTablePlugin>(),
            HistoryPlugin(null).unsafeCast<IVTablePlugin>(),
        )
    }

    companion object : PluginsPageDefaultReference() {

        private val pluginsEnglish: PluginsTexts = PluginsTexts(
            i18nLang = Langs.EN,
            title = "Plugins",
            summary = "`@visactor/vtable-plugins` ships the table extensions upstream keeps out of the core: " +
                "context menu, export and history are attached through `listTableOptions { plugins = … }`.",
            tableHeading = "Context menu, export and history",
            hint = "Right-click a cell to open the context menu; the export and history plugins run alongside it.",
            colName = "Name",
            colRole = "Role",
            colCity = "City",
        )
        private val pluginsChinese: PluginsTexts = PluginsTexts(
            i18nLang = Langs.ZH_HANS,
            title = "插件",
            summary = "`@visactor/vtable-plugins` 提供上游放在核心之外的扩展：右键菜单、导出与历史，通过 " +
                "`listTableOptions { plugins = … }` 挂到表格上。",
            tableHeading = "右键菜单、导出与历史",
            hint = "右键点击单元格打开右键菜单；导出与历史插件同时生效。",
            colName = "姓名",
            colRole = "方向",
            colCity = "城市",
        )
        private val pluginsTexts: Translations<PluginsTexts> = Translations(pluginsEnglish, pluginsChinese)
    }
}
