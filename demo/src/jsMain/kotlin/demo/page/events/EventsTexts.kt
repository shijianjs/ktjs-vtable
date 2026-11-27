package demo.page.events

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class EventsTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val tableHeading: String,
    val hint: String,
    val colName: String,
    val colCity: String,
    val colScore: String,
    val placeholder: String,
    /** The log line's template: `{row}` and `{col}` are the click's coordinates. */
    val hit: String,
) : Localized
