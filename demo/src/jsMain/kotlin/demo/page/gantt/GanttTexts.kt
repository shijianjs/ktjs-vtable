package demo.page.gantt

import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class GanttTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val tableHeading: String,
    val hint: String,
    val colId: String,
    val colTask: String,
    val taskDesign: String,
    val taskBuild: String,
    val taskTest: String,
    val taskRelease: String,
) : Localized
