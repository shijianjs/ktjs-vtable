package demo.page

import web.components.ShadowRoot
import web.dom.ElementId
import web.dom.document
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * Copies VTable's own stylesheets into the shadow tree that hosts a table.
 *
 * Upstream injects `<style>` elements into `document.head` (core table, menu and tooltip; the sheet
 * package adds six more). The demo page lives inside custom-element shadow roots, so those
 * document-level rules never reach the components: `.input-container` stays in normal flow and
 * pushes the inline `<canvas>` down by one line, overflowing the fixed-height host. Re-homing the
 * already injected styles makes the components lay out as upstream intends without copying any CSS
 * by hand.
 *
 * Called repeatedly: a component may inject a stylesheet of its own only when it is constructed, and
 * each id is copied at most once per shadow root.
 */
internal fun installVTableStyles(host: HTMLElement) {
    val root = host.getRootNode() as? ShadowRoot ?: return
    for (id in VTABLE_STYLE_IDS) {
        if (root.querySelector("style[data-ktjs-vtable-style='$id']") != null) continue
        val source = document.getElementById(ElementId(id)) ?: continue
        val style = document.createElement(HtmlTagName.style)
        style.textContent = source.textContent
        style.setAttribute("data-ktjs-vtable-style", id)
        root.appendChild(style)
    }
}

private val VTABLE_STYLE_IDS = listOf(
    "vtable-style-styleSheet",
    "vtable-menu-styleSheet",
    "vtable-tooltip-styleSheet",
    "vtable-sheet-common-styleSheet",
    "vtable-sheet-formula-autocomplete-styleSheet",
    "vtable-sheet-formula-bar-styleSheet",
    "vtable-sheet-menu-styleSheet",
    "vtable-sheet-sheet-styleSheet",
    "vtable-sheet-sheet-tab-styleSheet",
)
