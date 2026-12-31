package demo

import demo.page.basic.BasicPage
import demo.page.calendar.CalendarPage
import demo.page.edit.EditPage
import demo.page.events.EventsPage
import demo.page.export.ExportPage
import demo.page.gantt.GanttPage
import demo.page.group.GroupPage
import demo.page.overview.OverviewPage
import demo.page.pivot.PivotPage
import demo.page.plugins.PluginsPage
import demo.page.search.SearchPage
import demo.page.sheet.SheetPage
import demo.page.theme.ThemePage
import io.github.shijianjs.ktjs.demo.nav.DemoMenu
import io.github.shijianjs.ktjs.demo.nav.Entry
import io.github.shijianjs.ktjs.demo.nav.Group
import io.github.shijianjs.ktjs.dom.element.invoke

object SiteMenu {

    /** The VTable version this demo is built against; the navbar shows it under the site name. */
    const val VERSION: String = "1.26.9"

    /** The documentation site. */
    const val DOCS_URL: String = "https://shijianjs.github.io/ktjs-vtable/"

    /** Dokka reference assembled by `pagesSite` next to the demo. */
    const val API_URL: String = "https://shijianjs.github.io/ktjs-vtable/api/"

    /** Source repository, linked from the navbar's link menu. */
    const val SOURCE_URL: String = "https://github.com/shijianjs/ktjs-vtable"

    /** Group ids; `SiteTexts.groupTitles` is keyed by these. */
    object Groups {
        const val INTERACTION: String = "interaction"
        const val PACKAGES: String = "packages"
        const val START: String = "start"
        const val TABLES: String = "tables"
    }

    /** Page ids; the router keys pages by them, `SiteTexts.pageTitles` is keyed by these. */
    object Pages {
        const val BASIC: String = "basic"
        const val CALENDAR: String = "calendar"
        const val EDIT: String = "edit"
        const val EVENTS: String = "events"
        const val EXPORT: String = "export"
        const val GANTT: String = "gantt"
        const val GROUP: String = "group"
        const val OVERVIEW: String = "overview"
        const val PIVOT: String = "pivot"
        const val PLUGINS: String = "plugins"
        const val SEARCH: String = "search"
        const val SHEET: String = "sheet"
        const val THEME: String = "theme"
    }

    private val start: Group = Group(Groups.START, "lucide:sparkles")

    private val tables: Group = Group(Groups.TABLES, "lucide:table")

    private val packages: Group = Group(Groups.PACKAGES, "lucide:package")

    private val interaction: Group = Group(Groups.INTERACTION, "lucide:mouse-pointer-click")

    /**
     * The site: one entry per page. Adding a page means one entry here and its titles in
     * [SiteTexts]; the sidebar, the breadcrumb and the router all derive from this list.
     */
    val menu: DemoMenu = DemoMenu(
        listOf(
            Entry(Pages.OVERVIEW, start) { OverviewPage.NAME() },
            Entry(Pages.BASIC, tables) { BasicPage.NAME() },
            Entry(Pages.GROUP, tables) { GroupPage.NAME() },
            Entry(Pages.PIVOT, tables) { PivotPage.NAME() },
            Entry(Pages.EXPORT, packages) { ExportPage.NAME() },
            Entry(Pages.SEARCH, packages) { SearchPage.NAME() },
            Entry(Pages.PLUGINS, packages) { PluginsPage.NAME() },
            Entry(Pages.GANTT, packages) { GanttPage.NAME() },
            Entry(Pages.SHEET, packages) { SheetPage.NAME() },
            Entry(Pages.CALENDAR, packages) { CalendarPage.NAME() },
            Entry(Pages.EDIT, interaction) { EditPage.NAME() },
            Entry(Pages.THEME, interaction) { ThemePage.NAME() },
            Entry(Pages.EVENTS, interaction) { EventsPage.NAME() },
        ),
    )
}
