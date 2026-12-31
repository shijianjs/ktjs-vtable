package demo.page.sheet

import demo.dataTableAttr
import demo.page.installVTableStyles
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.vtable.plugins.excelImport.SheetDataBase
import io.github.shijianjs.ktjs.vtable.sheet.tsTypes.ISheetDefine
import io.github.shijianjs.ktjs.vtable.sheet.tsTypes.IVTableSheetOptions
import io.github.shijianjs.ktjs.vtable.sheet.components.VTableSheet
import js.objects.unsafeJso
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The sheet page: `@visactor/vtable-sheet` mounts a spreadsheet — formula bar, grid and tabs —
 * from one `sheets` array of sheet definitions.
 */
internal class SheetPage : DemoPage() {

    private var language: Lang = Langs.EN

    private var sheet: VTableSheet? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "sheet"
        inlineStyle.apply {
            height = 420.px
        }
    }

    init {
        val section = SectionBlock.NAME { show() }
        sheetTexts.bind(section.heading) { textContent = it.tableHeading }
        sheetTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(ExampleBox.NAME { add(host) })
        body.append(section.root)

        createOnceMounted()
        sheetTexts {
            val copy = it
            language = copy.i18nLang
            setTitle(copy.title)
            setSummary(copy.summary)
            sheet?.release()
            sheet = null
            host.replaceChildren()
            createOnceMounted()
        }
    }

    private fun createOnceMounted() {
        if (sheet != null) return
        if (!host.isConnected || host.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        installVTableStyles(host)
        sheet = VTableSheet(host, options())
        installVTableStyles(host)
    }

    private fun options(): IVTableSheetOptions {
        val copy = sheetTexts.current
        val rows: Array<Array<String>> = arrayOf(
            arrayOf(copy.headerName, copy.headerRole, copy.headerCity, copy.headerScore),
            arrayOf("Ada Lovelace", copy.roleAnalytical, "London", "96"),
            arrayOf("Grace Hopper", copy.roleCompiler, "New York", "92"),
            arrayOf("Linus Torvalds", copy.roleKernel, "Helsinki", "88"),
            arrayOf("Margaret Hamilton", copy.roleNavigation, "Boston", "99"),
            arrayOf("Barbara Liskov", copy.roleDistributed, "Boston", "94"),
        )
        return unsafeJso<IVTableSheetOptions> {
            sheets = arrayOf(
                unsafeJso<ISheetDefine> {
                    sheetTitle = copy.sheetTitle
                    sheetKey = "people"
                    columnCount = 4.0
                    rowCount = 10.0
                    `data` = rows.unsafeCast<SheetDataBase>()
                    frozenRowCount = 1.0
                },
            )
            defaultRowHeight = 28.0
            defaultColWidth = 120.0
        }
    }

    companion object : SheetPageDefaultReference() {

        private val sheetEnglish: SheetTexts = SheetTexts(
            i18nLang = Langs.EN,
            title = "Spreadsheet",
            summary = "`@visactor/vtable-sheet` is the spreadsheet sub-product: `VTableSheet(container, options)` " +
                "takes sheet definitions and adds a formula bar, cell editing and sheet tabs.",
            tableHeading = "Spreadsheet",
            hint = "Click a cell to edit it; the formula bar above the grid tracks the active cell.",
            sheetTitle = "People",
            headerName = "Name",
            headerRole = "Role",
            headerCity = "City",
            headerScore = "Score",
            roleAnalytical = "Analytical engine",
            roleCompiler = "Compiler",
            roleKernel = "Kernel",
            roleNavigation = "Navigation software",
            roleDistributed = "Distributed systems",
        )
        private val sheetChinese: SheetTexts = SheetTexts(
            i18nLang = Langs.ZH_HANS,
            title = "电子表格",
            summary = "`@visactor/vtable-sheet` 是电子表格子产品：`VTableSheet(container, options)` 接收 sheet 定义，" +
                "并自带公式栏、单元格编辑和 sheet 标签页。",
            tableHeading = "电子表格",
            hint = "点击单元格即可编辑；网格上方的公式栏会跟随当前单元格。",
            sheetTitle = "人员",
            headerName = "姓名",
            headerRole = "方向",
            headerCity = "城市",
            headerScore = "得分",
            roleAnalytical = "分析引擎",
            roleCompiler = "编译器",
            roleKernel = "内核",
            roleNavigation = "导航软件",
            roleDistributed = "分布式系统",
        )
        private val sheetTexts: Translations<SheetTexts> = Translations(sheetEnglish, sheetChinese)
    }
}
