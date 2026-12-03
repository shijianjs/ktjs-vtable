import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.MavenPublishBaseExtension
import dev.detekt.gradle.extensions.DetektExtension
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.publish.PublishingExtension
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsRootPlugin
import org.jetbrains.kotlin.gradle.targets.js.npm.NpmExtension
import org.jetbrains.kotlin.gradle.targets.js.npm.tasks.RootPackageJsonTask

plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    // Runs `ktjs-dom-kit-ksp` over a module's elements. `apply false`: only the module that
    // defines custom elements applies it, and the processor arrives as a dependency.
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.maven.publish) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.dokka)
}

// A working tree is never a release. Every module derives the version of its *next* release, which
// Maven Central does not have, so the suffix marks it as unreleased: consumers can tell an artifact
// built here from one that was published, and a local publish can never shadow a real version.
// The release workflow passes `-Pktjs.release=true`, which drops the suffix for both the build and
// `printPublishedVersions`. Nothing else reads the flag.
val versionSuffix =
    if (providers.gradleProperty("ktjs.release").map(String::toBoolean).getOrElse(false)) "" else "-SNAPSHOT"
extra["versionSuffix"] = versionSuffix

// Every publishable module shares the prefix, which is also how publishing, Dokka and the version
// report find them. Keep it in sync with the module directories and settings.gradle.kts. The module
// itself is `ktjs-vtable`, so the prefix has no trailing dash: it also matches sub-modules such as
// `ktjs-vtable-gantt`.
val publishedPrefix = "ktjs-vtable"

// Dokka aggregates every published module into one API reference. `demo` is not part of the
// published API surface, so it is excluded by the prefix filter.
dependencies {
    subprojects
        .filter { it.name.startsWith(publishedPrefix) }
        .forEach { dokka(project(it.path)) }
}

dokka {
    dokkaPublications.html {
        moduleName.set("ktjs-vtable")
        outputDirectory.set(layout.buildDirectory.dir("dokka/html"))
    }
}

// GitHub-backed namespace; verify it once in the Central Portal. All modules share it.
// Setting the root `group` alone does not propagate to subprojects.
val publishedGroup = "io.github.shijianjs"

// npm package versions live in package.json so that Dependabot can update them.
// Subprojects read this map to declare npm(...) dependencies and derive their version.
@Suppress("UNCHECKED_CAST")
val npmVersions: Map<String, String> = run {
    val manifest = JsonSlurper().parse(file("package.json")) as Map<*, *>
    (manifest["dependencies"] as Map<String, Any?>).mapValues { it.value.toString() }
}
extra["npmVersions"] = npmVersions

// Wrapper revisions are per module: a release only creates new versions for the modules whose
// revision was bumped, so unchanged modules are not re-uploaded (file/size quota and version
// noise). Release Count is per Central deployment, not per module: publishing every pending
// module in one Gradle invocation makes the plugin upload a single deployment.
@Suppress("UNCHECKED_CAST")
val wrapperRevisions: Map<String, Int> = run {
    val properties = java.util.Properties()
    file("wrapper-revisions.properties").inputStream().use { properties.load(it) }
    properties.stringPropertyNames().associate { name ->
        name to properties.getProperty(name).trim().toInt()
    }
}
extra["wrapperRevisions"] = wrapperRevisions

// Keep a single webpack instance across the npm workspace: npm otherwise installs a second copy
// for source-map-loader's peer dependency, and the test bundle fails with
// "The 'compilation' argument must be an instance of Compilation".
val webpackVersion = libs.versions.webpack.get()

plugins.withType<NodeJsRootPlugin> {
    extensions.getByType(NpmExtension::class.java).override("webpack", webpackVersion)
}

// Kotlin 2.5 asks every webpack compilation for `webpack-cli` as a dev dependency, but npm hoists
// `webpack` itself to the workspace root; the launcher resolves the CLI relative to its own path, so
// an executable fails with "CLI for webpack must be installed" unless the CLI sits at the root too.
// The version is the one KGP 2.5.0 generates for the compilations.
tasks.withType<RootPackageJsonTask>().configureEach {
    doLast {
        val rootPackageJson = rootPackageJsonFile.get().asFile
        @Suppress("UNCHECKED_CAST")
        val root = JsonSlurper().parse(rootPackageJson) as MutableMap<String, Any?>
        @Suppress("UNCHECKED_CAST")
        val devDependencies = root.getOrPut("devDependencies") {
            linkedMapOf<String, Any?>()
        } as MutableMap<String, Any?>
        if (devDependencies["webpack-cli"] != "7.2.3") {
            devDependencies["webpack-cli"] = "7.2.3"
            rootPackageJson.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(root)))
        }
    }
}

// The public API must use kotlin-browser's web.* types. Kotlin/JS's own org.w3c.dom.* and
// kotlinx.browser.* compile and run against the same objects, but the compiler treats them as
// unrelated types, which breaks callers that use kotlin-browser. detekt.yml forbids the imports.
subprojects {
    apply(plugin = "dev.detekt")

    extensions.configure<DetektExtension> {
        config.setFrom(rootProject.files("detekt.yml"))
        // The plain detekt task is wired into check; point it at the multiplatform source tree.
        source.setFrom(files("src"))
    }

    // Only wrapper modules are published and documented; `demo` is the GitHub Pages site.
    if (name.startsWith(publishedPrefix)) {
        apply(plugin = "org.jetbrains.dokka")
    }
}

// Publishing is configured once for every module so that coordinates, POM metadata, signing and
// the Maven Central target cannot drift apart.
//
// klibs.io discovers libraries automatically: it reads the POM (url / scm.url must point at the
// GitHub repository) and requires the kotlin-tooling-metadata.json produced by the Kotlin
// Multiplatform plugin. Keep both intact when changing this block.
subprojects {
    if (!name.startsWith(publishedPrefix)) return@subprojects

    check(wrapperRevisions.containsKey(name)) {
        "Missing '$name' in wrapper-revisions.properties"
    }

    val module = this

    group = publishedGroup

    apply(plugin = "com.vanniktech.maven.publish")

    // The subproject's Kotlin Multiplatform plugin is applied after this root script runs.
    // Choosing the javadoc jar earlier would hit the "no compatible plugin" branch and the
    // plugin's afterEvaluate default (Dokka HTML) would win.
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        extensions.configure<MavenPublishBaseExtension> {
            // Maven Central requires a javadoc jar, but Dokka's HTML output duplicates its static
            // assets into every module's jar (~1.1 MB each). The API reference is deployed to the
            // Pages site, so publish the required empty jar instead of the HTML copy.
            configureBasedOnAppliedPlugins(javadocJar = JavadocJar.Empty())
        }
    }

    extensions.configure<MavenPublishBaseExtension> {
        publishToMavenCentral(automaticRelease = true)
        signAllPublications()

        // Gradle writes .md5/.sha1 next to every .asc signature. Maven Central does not need
        // them and they count toward the monthly file quota (KTC-5453, gradle/gradle#20232).
        excludeSignatureChecksums()

        pom {
            name.set(module.name)
            description.set(
                module.provider {
                    module.description ?: "Kotlin/JS wrapper for ktjs-vtable."
                }
            )
            url.set("https://github.com/shijianjs/ktjs-vtable")
            inceptionYear.set("2026")

            licenses {
                license {
                    name.set("MIT License")
                    url.set("https://github.com/shijianjs/ktjs-vtable/blob/master/LICENSE")
                }
            }

            developers {
                developer {
                    id.set("shijianjs")
                    name.set("shijianjs")
                    url.set("https://github.com/shijianjs")
                }
            }

            scm {
                url.set("https://github.com/shijianjs/ktjs-vtable")
                connection.set("scm:git:git://github.com/shijianjs/ktjs-vtable.git")
                developerConnection.set("scm:git:ssh://git@github.com/shijianjs/ktjs-vtable.git")
            }
        }
    }

    // A plain file repository produces the Maven repository layout — POMs, artifacts, sources,
    // javadoc and the `.asc` signatures — without contacting Central. The release workflow packages
    // one archive per coordinate from it and registers them with the hub.
    // Task name: publishAllPublicationsToHubStagingRepository
    extensions.configure<PublishingExtension> {
        repositories {
            maven {
                name = "hubStaging"
                url = module.layout.buildDirectory.dir("hub-staging").get().asFile.toURI()
            }
        }
    }
}

// Prints "<module>=<version>" for every publishable module. Use it to see which versions a release
// would upload before running publishToMavenCentral, so version derivation stays in the module
// scripts rather than being duplicated in shell.
tasks.register("printPublishedVersions") {
    val publishedModules = subprojects.filter { it.name.startsWith(publishedPrefix) }
    doLast {
        publishedModules
            .associate { it.name to it.version.toString() }
            .toSortedMap()
            .forEach { (name, version) -> println("$name=$version") }
    }
}

// Assembles the GitHub Pages site: the documentation at the root, the demo under /demo/ and the API
// reference under /api/. The docs site's `baseUrl` and the two links it builds from it (in Config.kt)
// have to mirror this layout.
tasks.register<Sync>("pagesSite") {
    dependsOn(":demo:jsBrowserDistribution", ":docs:docusaurusBuild", "dokkaGeneratePublicationHtml")
    into(layout.buildDirectory.dir("pages"))
    from(layout.buildDirectory.dir("js/docusaurus/docs/build"))
    from(project(":demo").layout.buildDirectory.dir("dist/js/productionExecutable")) {
        into("demo")
    }
    from(layout.buildDirectory.dir("dokka/html")) {
        into("api")
    }
}
