package demo

import io.github.shijianjs.ktjs.demo.layout.DemoLayout
import io.github.shijianjs.ktjs.demo.layout.LayoutConfig
import io.github.shijianjs.ktjs.demo.style.Theme
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.LanguageState
import web.dom.ElementId
import web.dom.document

/**
 * Entry point of the demo page.
 *
 * The `<ktjs-demo-layout>` comes from `index.html`: the markup names it, this file registers the tag and
 * mounts the menu into the already-connected element.
 */
fun main() {
    val language = LanguageState(storageKey = "ktjs-vtable-language")
    language.init()

    val theme = Theme()
    theme.applyStored()

    // The companion registers the tag in its `init`; reading `NAME` upgrades the element the page already spells.
    DemoLayout.NAME
    val layout = document.getElementById(ElementId("demo")) as? DemoLayout
        ?: error("index.html has no <ktjs-demo-layout id=\"demo\">")

    layout.mount(
        LayoutConfig(
            menu = SiteMenu.menu,
            language = language,
            theme = theme,
            texts = SiteTexts.translations,
            siteVersion = SiteMenu.VERSION,
            docsUrl = SiteMenu.DOCS_URL,
            apiUrl = SiteMenu.API_URL,
            sourceUrl = SiteMenu.SOURCE_URL,
            logoSrc = "img/ktjs-vtable-logo.svg",
        ),
    )
}
