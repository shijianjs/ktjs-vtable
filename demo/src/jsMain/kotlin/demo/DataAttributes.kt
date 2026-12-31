package demo

import io.github.shijianjs.ktjs.dom.attribute.Attribute
import io.github.shijianjs.ktjs.dom.attribute.dataAttribute
import web.html.HTMLElement

/**
 * The `data-*` hooks this demo writes, each declared once.
 *
 * A `dataset["name"]` call site spells the name again, where a typo compiles and silently
 * selects nothing. Here the name exists once and the call site is a typed assignment.
 */

/** Which table a vtable page shows. */
val HTMLElement.dataTableAttr: Attribute<String>
    get() = dataAttribute("table")

/** Which theme a table host renders with. */
val HTMLElement.dataThemeAttr: Attribute<String>
    get() = dataAttribute("theme")

/** Which theme a theme button switches to. */
val HTMLElement.dataThemeActionAttr: Attribute<String>
    get() = dataAttribute("themeAction")

/** Which export action an export button triggers. */
val HTMLElement.dataExportActionAttr: Attribute<String>
    get() = dataAttribute("exportAction")

/** The element an export page writes its preview into. */
val HTMLElement.dataExportOutputAttr: Attribute<String>
    get() = dataAttribute("exportOutput")

/** The search field of the search page. */
val HTMLElement.dataSearchInputAttr: Attribute<String>
    get() = dataAttribute("searchInput")

/** The readout that reports how many cells the search matched. */
val HTMLElement.dataSearchResultAttr: Attribute<String>
    get() = dataAttribute("searchResult")
