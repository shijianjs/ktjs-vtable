package demo.page.sheet

import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class SheetTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val tableHeading: String,
    val hint: String,
    val sheetTitle: String,
    val headerName: String,
    val headerRole: String,
    val headerCity: String,
    val headerScore: String,
    val roleAnalytical: String,
    val roleCompiler: String,
    val roleKernel: String,
    val roleNavigation: String,
    val roleDistributed: String,
) : Localized
