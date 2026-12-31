package demo.page.edit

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
import io.github.shijianjs.ktjs.vtable.editors.IEditor
import io.github.shijianjs.ktjs.vtable.editors.InputEditor
import io.github.shijianjs.ktjs.vtable.ListTable
import io.github.shijianjs.ktjs.vtable.tsTypes.StandardOrAdaptiveOrAutoWidths
import io.github.shijianjs.ktjs.vtable.dsl.columns
import io.github.shijianjs.ktjs.vtable.dsl.listTableOptions
import io.github.shijianjs.ktjs.vtable.dsl.records
import io.github.shijianjs.ktjs.vtable.dsl.textColumn
import io.github.shijianjs.ktjs.vtable.editor
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The editable table: two columns carry an editor, the frozen name column does not.
 */
internal class EditPage : DemoPage() {

    private var language: Lang = Langs.EN

    private var table: BaseTable? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "edit"
        inlineStyle.apply {
            height = 320.px
        }
    }

    init {
        val section = SectionBlock.NAME { show() }
        editTexts.bind(section.heading) { textContent = it.tableHeading }
        editTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(ExampleBox.NAME { add(host) })
        body.append(section.root)

        // One global registration by name: the column then refers to the editor as `"input"`.
        editor("input", InputEditor(null).unsafeCast<IEditor>())

        createOnceMounted()
        editTexts {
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
            textColumn("name", editTexts.current.colName, 150.0),
            textColumn("role", editTexts.current.colRole, 180.0) {
                this.editor = "input".unsafeCast<JsAny>()
            },
            textColumn("city", editTexts.current.colCity, 140.0) {
                this.editor = "input".unsafeCast<JsAny>()
            },
        )
        records(*people(language).toRecords())
        frozenColCount = 1.0
        widthMode = StandardOrAdaptiveOrAutoWidths.adaptive
    }

    companion object : EditPageDefaultReference() {

        private val editEnglish: EditTexts = EditTexts(
            i18nLang = Langs.EN,
            title = "Editable cells",
            summary = "Columns with an editor open an input when you double-click a cell: the upstream " +
                "@visactor/vtable-editors input editor, registered by name.",
            tableHeading = "Edit in place",
            hint = "Double-click a role or city cell to edit it; the name column stays read-only.",
            colName = "Name",
            colRole = "Role",
            colCity = "City",
        )
        private val editChinese: EditTexts = EditTexts(
            i18nLang = Langs.ZH_HANS,
            title = "可编辑单元格",
            summary = "带编辑器的列在双击单元格时弹出输入框：就是上游 @visactor/vtable-editors 的输入编辑器，按名字注册。",
            tableHeading = "原地编辑",
            hint = "双击方向或城市单元格即可编辑；姓名列是只读的。",
            colName = "姓名",
            colRole = "方向",
            colCity = "城市",
        )
        private val editTexts: Translations<EditTexts> = Translations(editEnglish, editChinese)
    }
}
