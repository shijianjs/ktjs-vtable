package demo.page.search

import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class SearchTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val tableHeading: String,
    val hint: String,
    val fieldLabel: String,
    val fieldPlaceholder: String,
    val emptyResult: String,
    val resultPattern: String,
    val colName: String,
    val colRole: String,
    val colCity: String,
) : Localized
