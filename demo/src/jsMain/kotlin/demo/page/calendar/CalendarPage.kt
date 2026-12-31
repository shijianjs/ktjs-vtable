package demo.page.calendar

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
import io.github.shijianjs.ktjs.vtable.calendar.Calendar
import io.github.shijianjs.ktjs.vtable.calendar.CalendarConstructorOptions
import js.objects.unsafeJso
import web.animations.requestAnimationFrame
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The calendar page: `@visactor/vtable-calendar` draws a month grid; the grid is a VTable instance
 * under the hood.
 */
internal class CalendarPage : DemoPage() {

    private var calendar: Calendar? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "calendar"
        inlineStyle.apply {
            height = 440.px
        }
    }

    init {
        val section = SectionBlock.NAME { show() }
        calendarTexts.bind(section.heading) { textContent = it.tableHeading }
        calendarTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(ExampleBox.NAME { add(host) })
        body.append(section.root)

        createOnceMounted()
        calendarTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
            calendar = null
            host.replaceChildren()
            createOnceMounted()
        }
    }

    private fun createOnceMounted() {
        if (calendar != null) return
        if (!host.isConnected || host.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        installVTableStyles(host)
        calendar = Calendar(host, unsafeJso<CalendarConstructorOptions> {
            rangeDays = 35.0
        })
        installVTableStyles(host)
    }

    companion object : CalendarPageDefaultReference() {

        private val calendarEnglish: CalendarTexts = CalendarTexts(
            i18nLang = Langs.EN,
            title = "Calendar",
            summary = "`@visactor/vtable-calendar` is the calendar sub-product: `Calendar(container, options)` " +
                "renders a month grid with custom events and date navigation.",
            tableHeading = "Month grid",
            hint = "Each cell is a date; the wrapper exposes `jumpToDate`, `getCellDate` and `addCustomEvent`.",
        )
        private val calendarChinese: CalendarTexts = CalendarTexts(
            i18nLang = Langs.ZH_HANS,
            title = "日历",
            summary = "`@visactor/vtable-calendar` 是日历子产品：`Calendar(container, options)` 渲染月视图，并支持自定义事件" +
                "和日期跳转。",
            tableHeading = "月视图",
            hint = "每个单元格是一个日期；封装暴露了 `jumpToDate`、`getCellDate` 和 `addCustomEvent`。",
        )
        private val calendarTexts: Translations<CalendarTexts> = Translations(calendarEnglish, calendarChinese)
    }
}
