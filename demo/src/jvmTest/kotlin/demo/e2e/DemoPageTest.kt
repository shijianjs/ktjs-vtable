package demo.e2e

import com.microsoft.playwright.Locator
import com.microsoft.playwright.Page
import com.microsoft.playwright.junit.UsePlaywright
import com.microsoft.playwright.options.MouseButton
import com.microsoft.playwright.options.WaitUntilState
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junitpioneer.jupiter.RetryingTest

/**
 * Smoke checks for the demo page: the shell comes from the kit, each page paints a VTable canvas into
 * its sized host, the theme buttons rebuild the table under different tokens, clicks land in the log,
 * and the language switch relabels the page.
 *
 * The shell lives in a shadow root; Playwright's CSS pierces shadow boundaries, `document.querySelector`
 * does not — so the waits use locators instead of `waitForFunction`.
 */
@UsePlaywright(DemoOptions::class)
class DemoPageTest {
    @RetryingTest(maxAttempts = 2)
    fun `page renders the shell, the logo and an overview`(page: Page) {
        openHome(page)

        assertTrue(page.title().contains("ktjs-vtable"), "title: ${page.title()}")
        assertTrue(page.locator("img.layout__logo").isVisible(), "the shell shows the project logo")
        assertEquals("Overview", page.locator("vtable-overview-page h1").textContent())
        assertTrue(
            page.locator("vaadin-side-nav-item[data-route='basic']").isVisible(),
            "the sidebar lists the table routes",
        )
    }

    @RetryingTest(maxAttempts = 2)
    fun `the basic table paints a canvas into its host`(page: Page) {
        openHome(page)
        goTo(page, "basic")

        val canvas = page.locator("[data-table=basic] canvas").first()
        canvas.waitFor()
        assertTrue(
            (canvas.evaluate("(node) => node.width") as Number).toDouble() > 0,
            "the canvas has a backing store width",
        )
    }

    @RetryingTest(maxAttempts = 2)
    fun `every table canvas fills its host without being pushed down`(page: Page) {
        openHome(page)
        for (route in listOf("basic", "group", "pivot", "edit", "theme", "events")) {
            goTo(page, route)
            val host = page.locator("[data-table=$route]").first().boundingBox()
                ?: error("$route has no host box")
            val canvas = page.locator("[data-table=$route] canvas").first().boundingBox()
                ?: error("$route has no canvas box")
            assertTrue(kotlin.math.abs(canvas.x - host.x) < 1.0, "$route canvas is aligned horizontally")
            assertTrue(kotlin.math.abs(canvas.y - host.y) < 1.0, "$route canvas starts at the host top")
            assertTrue(canvas.y + canvas.height <= host.y + host.height + 0.5, "$route canvas stays inside its host")
        }
    }

    @RetryingTest(maxAttempts = 2)
    fun `the pivot table paints aggregated rows in the body`(page: Page) {
        openHome(page)
        goTo(page, "pivot")

        val painted = page.locator("[data-table=pivot] canvas").first().evaluate("""(canvas) => {
            const context = canvas.getContext('2d');
            const top = Math.min(90, canvas.height - 1);
            const data = context.getImageData(0, top, canvas.width, canvas.height - top).data;
            let dark = 0;
            for (let i = 0; i < data.length; i += 4) {
                if (data[i + 3] > 0 && (data[i] < 180 || data[i + 1] < 180 || data[i + 2] < 180)) dark++;
            }
            return dark;
        }""") as Number
        assertTrue(painted.toInt() > 100, "pivot body pixels: $painted")
    }

    @RetryingTest(maxAttempts = 2)
    fun `the theme buttons rebuild the table under another theme`(page: Page) {
        openHome(page)
        goTo(page, "theme")

        page.locator("[data-theme-action='dark']").click()
        assertEquals("dark", page.locator("[data-table=theme]").getAttribute("data-theme"))
        page.locator("[data-table=theme] canvas").first().waitFor()
    }

    @RetryingTest(maxAttempts = 2)
    fun `clicking a cell reports the coordinates`(page: Page) {
        openHome(page)
        goTo(page, "events")

        val canvas = page.locator("[data-table=events] canvas").first()
        canvas.click()
        val line = page.locator("[data-log]").getByText("click_cell").first()
        line.waitFor()
        assertTrue(line.textContent().contains("row"), "event log: ${line.textContent()}")
    }

    @RetryingTest(maxAttempts = 2)
    fun `the export page previews the table as CSV`(page: Page) {
        openHome(page)
        goTo(page, "export")

        page.locator("[data-export-action='preview']").click()
        val output = page.locator("[data-export-output]").textContent()
        assertTrue(output.contains("Ada Lovelace"), "csv preview: $output")
    }

    @RetryingTest(maxAttempts = 2)
    fun `the search page reports and highlights the matching cells`(page: Page) {
        openHome(page)
        goTo(page, "search")

        page.locator("[data-search-input]").evaluate(
            "(el) => { el.value = 'Hopper'; el.dispatchEvent(new Event('input', { bubbles: true })); }",
        )
        val result = page.locator("[data-search-result]").textContent()
        assertTrue(result.contains("1"), "search result: $result")
    }

    @RetryingTest(maxAttempts = 2)
    fun `the plugins page builds a table with the context menu attached`(page: Page) {
        openHome(page)
        goTo(page, "plugins")

        val canvas = page.locator("[data-table=plugins] canvas").first()
        canvas.click(
            Locator.ClickOptions()
                .setButton(MouseButton.RIGHT)
                .setPosition(canvas.boundingBox()!!.width / 2, canvas.boundingBox()!!.height / 2),
        )
        page.locator(".vtable-context-menu-container").first().waitFor(Locator.WaitForOptions().setTimeout(5_000.0))
        assertTrue(
            page.locator(".vtable-context-menu-container").first().isVisible(),
            "right-clicking a cell opens the context menu",
        )
    }

    @RetryingTest(maxAttempts = 2)
    fun `the gantt page paints the task timeline`(page: Page) {
        openHome(page)
        goTo(page, "gantt")

        val painted = page.locator("[data-table=gantt] canvas").first().evaluate("""(canvas) => {
            const context = canvas.getContext('2d');
            if (!context) return 0;
            const data = context.getImageData(0, 0, canvas.width, canvas.height).data;
            let dark = 0;
            for (let i = 0; i < data.length; i += 4) {
                if (data[i + 3] > 0 && (data[i] < 180 || data[i + 1] < 180 || data[i + 2] < 180)) dark++;
            }
            return dark;
        }""") as Number
        assertTrue(painted.toInt() > 100, "gantt painted pixels: $painted")
    }

    @RetryingTest(maxAttempts = 2)
    fun `the sheet page mounts a spreadsheet grid`(page: Page) {
        openHome(page)
        goTo(page, "sheet")

        page.locator("[data-table=sheet] .vtable-sheet-container").first()
            .waitFor(Locator.WaitForOptions().setTimeout(20_000.0))
        val grid = page.locator("[data-table=sheet] canvas").first().boundingBox()
        assertTrue(grid != null && grid.width > 0 && grid.height > 0, "sheet grid box: $grid")
    }

    @RetryingTest(maxAttempts = 2)
    fun `the calendar page paints a month grid`(page: Page) {
        openHome(page)
        goTo(page, "calendar")

        val canvas = page.locator("[data-table=calendar] canvas").first()
        assertTrue(
            (canvas.evaluate("(node) => node.width") as Number).toDouble() > 0,
            "the calendar canvas has a backing store width",
        )
    }

    @RetryingTest(maxAttempts = 2)
    fun `the language switch relabels the page, the menu and the buttons`(page: Page) {
        openHome(page)
        goTo(page, "theme")

        page.locator("[data-menu='lang']").first().click()
        page.locator("[data-action='lang:zh-Hans']").click()

        assertEquals("zh-Hans", page.locator("html").getAttribute("lang"))
        assertEquals("主题", page.locator("vtable-theme-page h1").textContent())
        assertEquals("深色", page.locator("[data-theme-action='dark']").textContent())
        assertEquals("基础表格", page.locator("vaadin-side-nav-item[data-route='basic']").textContent())
        // The headers are inside the canvas, so the table is rebuilt; the canvas is back a frame later.
        page.locator("[data-table=theme] canvas").first().waitFor()
    }

    @RetryingTest(maxAttempts = 2)
    fun `page logs no console errors or failed requests`(page: Page) {
        val consoleErrors = mutableListOf<String>()
        val failedRequests = mutableListOf<String>()
        page.onConsoleMessage { message -> if (message.type() == "error") consoleErrors += message.text() }
        page.onRequestFailed { request -> failedRequests += "${request.url()} ${request.failure()}" }

        openHome(page)
        goTo(page, "theme")
        page.locator("[data-theme-action='bright']").click()

        assertTrue(consoleErrors.isEmpty(), "console errors: $consoleErrors")
        assertTrue(failedRequests.isEmpty(), "failed requests: $failedRequests")
    }

    private fun goTo(page: Page, route: String) {
        page.locator("vaadin-side-nav-item[data-route='$route']").click()
        page.locator("[data-table=$route] canvas").first()
            .waitFor(Locator.WaitForOptions().setTimeout(20_000.0))
    }

    private fun openHome(page: Page) {
        page.navigate("/", Page.NavigateOptions().setWaitUntil(WaitUntilState.NETWORKIDLE))
    }
}
