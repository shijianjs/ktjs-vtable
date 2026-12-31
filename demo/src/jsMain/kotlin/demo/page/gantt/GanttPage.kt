package demo.page.gantt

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
import io.github.shijianjs.ktjs.vtable.dsl.columns
import io.github.shijianjs.ktjs.vtable.dsl.listTableOptions
import io.github.shijianjs.ktjs.vtable.dsl.textColumn
import io.github.shijianjs.ktjs.vtable.gantt.Gantt
import io.github.shijianjs.ktjs.vtable.gantt.tsTypes.GanttConstructorOptions
import io.github.shijianjs.ktjs.vtable.gantt.tsTypes.GanttConstructorOptionsTimelineHeaderOptions
import io.github.shijianjs.ktjs.vtable.gantt.tsTypes.IGridVerticalLineDependenceOnTimeScales
import io.github.shijianjs.ktjs.vtable.gantt.tsTypes.ITimelineScale
import js.objects.unsafeJso
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName

/** One gantt task record; fields default to `id` / `title` / `startDate` / `endDate` / `progress`. */
private external interface GanttTask {
    var id: Double
    var title: String
    var startDate: String
    var endDate: String
    var progress: Double
}

/**
 * The gantt page: `@visactor/vtable-gantt` draws a task list next to a timeline; the timeline scales
 * and the task list columns are ordinary constructor options.
 */
internal class GanttPage : DemoPage() {

    private var language: Lang = Langs.EN

    private var gantt: Gantt? = null

    private val host: HTMLElement = HtmlTagName.div {
        dataTableAttr.value = "gantt"
        inlineStyle.apply {
            height = 360.px
        }
    }

    init {
        val section = SectionBlock.NAME { show() }
        ganttTexts.bind(section.heading) { textContent = it.tableHeading }
        ganttTexts.bind(section.hint) { textContent = it.hint }
        section.body.append(ExampleBox.NAME { add(host) })
        body.append(section.root)

        createOnceMounted()
        ganttTexts {
            val copy = it
            language = copy.i18nLang
            setTitle(copy.title)
            setSummary(copy.summary)
            gantt = null
            host.replaceChildren()
            createOnceMounted()
        }
    }

    private fun createOnceMounted() {
        if (gantt != null) return
        if (!host.isConnected || host.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        installVTableStyles(host)
        gantt = Gantt(host, options())
        installVTableStyles(host)
    }

    private fun options(): GanttConstructorOptions {
        val copy = ganttTexts.current
        val tasks = arrayOf<JsAny>(
            task(1.0, copy.taskDesign, "2026-12-01", "2026-12-08", 1.0),
            task(2.0, copy.taskBuild, "2026-12-05", "2026-12-16", 0.6),
            task(3.0, copy.taskTest, "2026-12-15", "2026-12-22", 0.2),
            task(4.0, copy.taskRelease, "2026-12-22", "2026-12-26", 0.0),
        )
        return unsafeJso<GanttConstructorOptions> {
            records = tasks
            taskListTable = listTableOptions {
                columns(
                    textColumn("id", copy.colId, 50.0),
                    textColumn("title", copy.colTask, 160.0),
                )
            }.unsafeCast<JsAny>()
            timelineHeader = unsafeJso<GanttConstructorOptionsTimelineHeaderOptions> {
                scales = arrayOf(
                    unsafeJso<ITimelineScale> {
                        unit = IGridVerticalLineDependenceOnTimeScales.month
                        step = 1.0
                    },
                    unsafeJso<ITimelineScale> {
                        unit = IGridVerticalLineDependenceOnTimeScales.week
                        step = 1.0
                    },
                    unsafeJso<ITimelineScale> {
                        unit = IGridVerticalLineDependenceOnTimeScales.day
                        step = 1.0
                    },
                )
            }
            rowHeight = 36.0
            headerRowHeight = 40.0
        }
    }

    private fun task(id: Double, title: String, start: String, end: String, progress: Double): JsAny =
        unsafeJso<GanttTask> {
            this.id = id
            this.title = title
            this.startDate = start
            this.endDate = end
            this.progress = progress
        }.unsafeCast<JsAny>()

    companion object : GanttPageDefaultReference() {

        private val ganttEnglish: GanttTexts = GanttTexts(
            i18nLang = Langs.EN,
            title = "Gantt",
            summary = "`@visactor/vtable-gantt` is the Gantt sub-product: `Gantt(container, options)` takes task " +
                "records, a task-list table and the timeline scales.",
            tableHeading = "Task timeline",
            hint = "Drag a task bar, resize it, or scroll the timeline; the left side is a regular VTable list.",
            colId = "#",
            colTask = "Task",
            taskDesign = "Design",
            taskBuild = "Build",
            taskTest = "Test",
            taskRelease = "Release",
        )
        private val ganttChinese: GanttTexts = GanttTexts(
            i18nLang = Langs.ZH_HANS,
            title = "甘特图",
            summary = "`@visactor/vtable-gantt` 是甘特图子产品：`Gantt(container, options)` 接收任务记录、任务列表和" +
                "时间轴刻度。",
            tableHeading = "任务时间轴",
            hint = "拖动任务条、调整长度，或者横向滚动时间轴；左边就是一张普通的 VTable 列表。",
            colId = "#",
            colTask = "任务",
            taskDesign = "设计",
            taskBuild = "开发",
            taskTest = "测试",
            taskRelease = "发布",
        )
        private val ganttTexts: Translations<GanttTexts> = Translations(ganttEnglish, ganttChinese)
    }
}
