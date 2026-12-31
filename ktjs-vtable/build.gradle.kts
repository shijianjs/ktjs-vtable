import org.jetbrains.kotlin.gradle.ExperimentalJsTestDsl

plugins {
    kotlin("multiplatform")
}

// Wrapper version = {upstream npm version}-kt.{revision}. See the versioning section in AGENTS.md.
@Suppress("UNCHECKED_CAST")
val npmVersions = rootProject.extra["npmVersions"] as Map<String, String>
@Suppress("UNCHECKED_CAST")
val wrapperRevisions = rootProject.extra["wrapperRevisions"] as Map<String, Int>
val upstreamVersion = npmVersions.getValue("@visactor/vtable")
val editorsVersion = npmVersions.getValue("@visactor/vtable-editors")
val subpackageNames = listOf(
    "@visactor/vtable-export",
    "@visactor/vtable-search",
    "@visactor/vtable-plugins",
    "@visactor/vtable-gantt",
    "@visactor/vtable-sheet",
    "@visactor/vtable-calendar",
)
val subpackageVersions = subpackageNames.associateWith { npmVersions.getValue(it) }
val wrapperRevision = wrapperRevisions.getValue(project.name)
// Empty in a release build, `-SNAPSHOT` in a working tree: see the note in the root build script.
@Suppress("UNCHECKED_CAST")
val versionSuffix = rootProject.extra["versionSuffix"] as String
version = "$upstreamVersion-kt.$wrapperRevision$versionSuffix"
description = "Kotlin/JS wrapper for the open-source @visactor/vtable packages (core, editors, export, search, plugins, gantt, sheet, calendar)."

kotlin {
    js {
        useEsModules()

        compilerOptions {
            // ES2020 is the first target whose output can express a real class, which custom
            // elements need. Kotlin 2.5 accepts es5/ES2020/es2020; es2020 is the newest.
            target = "es2020"
        }

        // The wrapped package is a custom element: it needs a DOM, so the tests run in Chromium
        // (Playwright) instead of Node. A Node-only package would use `nodejs()` and `jsNodeTest`.
        browser {
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                chromium()
            }
        }

        binaries.library()
    }

    compilerOptions {
        // Kotlin/JS dead-code-eliminates a library's JS output down to the `@JsExport` roots, and a
        // wrapper module has none: the whole module would compile to an empty file, so any consumer
        // that imports it at runtime gets `undefined`. Keep the public API; a consumer's bundler
        // still shakes whatever it does not use. See the DCE note in AGENTS.md.
        freeCompilerArgs.add("-Xir-dce=false")
    }

    sourceSets {
        jsMain.dependencies {
            npm("@visactor/vtable", upstreamVersion)
            npm("@visactor/vtable-editors", editorsVersion)
            subpackageVersions.forEach { (name, version) -> npm(name, version) }

            // The public surface exposes kotlin-browser types (`HTMLElement`, `TagName`), so this is
            // `api`: a consumer compiles against them through this module.
            api(libs.kotlin.browser)
        }
        jsTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
