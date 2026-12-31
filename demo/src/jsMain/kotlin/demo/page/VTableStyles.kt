package demo.page

import web.components.ShadowRoot
import web.dom.ElementId
import web.dom.document
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * Copies VTable's own stylesheets into the shadow tree that hosts a table.
 *
 * Upstream injects three `<style>` elements into `document.head` (one in `core/style.ts`, one for
 * the menu and one for the tooltip). The demo page lives inside custom-element shadow roots, so
 * those document-level rules never reach the `.vtable` node: `.input-container` stays in normal flow
 * and pushes the inline `<canvas>` down by one line, overflowing the fixed-height host. Re-homing
 * the already injected styles makes the table lay out as upstream intends without copying any CSS
 * by hand.
 */
internal fun installVTableStyles(host: HTMLElement) {
    val root = host.getRootNode() as? ShadowRoot ?: return
    if (root.querySelector("style[data-ktjs-vtable-style]") != null) return
    for (id in VTABLE_STYLE_IDS) {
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
)
