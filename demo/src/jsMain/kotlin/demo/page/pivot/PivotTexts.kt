package demo.page.pivot

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class PivotTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val tableHeading: String,
    val hint: String,
    val dimRegion: String,
    val dimCategory: String,
    val indSales: String,
    val indProfit: String,
    val east: String,
    val west: String,
    val categoryA: String,
    val categoryB: String,
) : Localized
