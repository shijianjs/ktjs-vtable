package demo.page.export

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class ExportTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val tableHeading: String,
    val hint: String,
    val previewLabel: String,
    val downloadLabel: String,
    val emptyOutput: String,
    val colName: String,
    val colRole: String,
    val colCity: String,
) : Localized
