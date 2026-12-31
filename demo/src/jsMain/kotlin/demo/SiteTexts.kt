package demo

import io.github.shijianjs.ktjs.demo.i18n.SiteTexts as Copy
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations

object SiteTexts {

    /**
     * Every string the layout and the navigation show, in English.
     *
     * One object per language, declared once in [translations].
     */
    private val englishSite: Copy = Copy(
        i18nLang = Langs.EN,
        siteTitle = "ktjs-vtable",
        langLabel = "English",
        languageLabel = "Language",
        themeLabel = "Theme",
        docsLabel = "Docs",
        siteDocsLabel = "Documentation",
        apiLabel = "API reference",
        sourceLabel = "GitHub",
        lightLabel = "Light",
        darkLabel = "Dark",
        systemLabel = "Follow browser",
        groupTitles = mapOf(
            SiteMenu.Groups.START to "Getting started",
            SiteMenu.Groups.TABLES to "Tables",
            SiteMenu.Groups.PACKAGES to "Packages",
            SiteMenu.Groups.INTERACTION to "Interaction",
        ),
        pageTitles = mapOf(
            SiteMenu.Pages.OVERVIEW to "Overview",
            SiteMenu.Pages.BASIC to "Basic table",
            SiteMenu.Pages.GROUP to "Grouped header",
            SiteMenu.Pages.PIVOT to "Pivot table",
            SiteMenu.Pages.EXPORT to "CSV export",
            SiteMenu.Pages.SEARCH to "Search",
            SiteMenu.Pages.PLUGINS to "Plugins",
            SiteMenu.Pages.GANTT to "Gantt",
            SiteMenu.Pages.SHEET to "Spreadsheet",
            SiteMenu.Pages.CALENDAR to "Calendar",
            SiteMenu.Pages.EDIT to "Editable cells",
            SiteMenu.Pages.THEME to "Themes",
            SiteMenu.Pages.EVENTS to "Events",
        ),
    )

    private val chineseSite: Copy = Copy(
        i18nLang = Langs.ZH_HANS,
        siteTitle = "ktjs-vtable",
        langLabel = "中文",
        languageLabel = "语言",
        themeLabel = "外观",
        docsLabel = "文档",
        siteDocsLabel = "使用文档",
        apiLabel = "API 文档",
        sourceLabel = "GitHub 仓库",
        lightLabel = "亮色",
        darkLabel = "暗色",
        systemLabel = "跟随浏览器",
        groupTitles = mapOf(
            SiteMenu.Groups.START to "开始",
            SiteMenu.Groups.TABLES to "表格",
            SiteMenu.Groups.PACKAGES to "子包",
            SiteMenu.Groups.INTERACTION to "交互",
        ),
        pageTitles = mapOf(
            SiteMenu.Pages.OVERVIEW to "概览",
            SiteMenu.Pages.BASIC to "基础表格",
            SiteMenu.Pages.GROUP to "分组表头",
            SiteMenu.Pages.PIVOT to "透视表",
            SiteMenu.Pages.EXPORT to "CSV 导出",
            SiteMenu.Pages.SEARCH to "搜索",
            SiteMenu.Pages.PLUGINS to "插件",
            SiteMenu.Pages.GANTT to "甘特图",
            SiteMenu.Pages.SHEET to "电子表格",
            SiteMenu.Pages.CALENDAR to "日历",
            SiteMenu.Pages.EDIT to "可编辑单元格",
            SiteMenu.Pages.THEME to "主题",
            SiteMenu.Pages.EVENTS to "事件",
        ),
    )

    /** The layout's strings, one entry per registered language. */
    val translations: Translations<Copy> = Translations(englishSite, chineseSite)
}
