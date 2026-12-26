import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ExternalModuleDependency
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.bundling.AbstractArchiveTask

val Project.minecraftVersion: String
    get() = name.substringBeforeLast('-')

val Project.isObfuscatedMinecraft: Boolean
    get() = minecraftVersion.startsWith("1.")

val Project.modElements: String?
    get() = if (isObfuscatedMinecraft) "namedElements" else null

val Project.modJar: TaskProvider<AbstractArchiveTask>
    get() = tasks.named(if ("remapJar" in tasks.names) "remapJar" else "jar", AbstractArchiveTask::class.java)

val Project.modSourcesJar: TaskProvider<AbstractArchiveTask>
    get() = tasks.named(if ("remapSourcesJar" in tasks.names) "remapSourcesJar" else "sourcesJar", AbstractArchiveTask::class.java)

val Project.supportedMinecraftVersions: List<String>
    get() = if (minecraftVersion == "26.4") listOf("26.4", "26.4.1") else listOf(minecraftVersion)

val Project.minecraftCatalog: VersionCatalog
    get() = extensions.getByType(VersionCatalogsExtension::class.java)
        .named("mc${minecraftVersion.replace('.', 'x')}")

fun Project.mcLibrary(alias: String): Provider<MinimalExternalModuleDependency> =
    minecraftCatalog.findLibrary(alias).orElseThrow {
        IllegalArgumentException("Missing dependency '$alias' for Minecraft $minecraftVersion")
    }

private val Project.knownCompatAliases: List<String>
    get() = modMetadata.values.keys.filter { it.startsWith("compat.") }
        .map { it.removePrefix("compat.").substringBefore('.') }.distinct().sorted()

val Project.compatAliases: List<String>
    get() = if (knownCompatAliases.isEmpty()) emptyList() else providers.gradleProperty("with").orNull.orEmpty()
        .split(',').map(String::trim).filter(String::isNotEmpty).distinct().sorted()

val Project.compatRunSuffix: String
    get() = compatAliases.joinToString("") { "+$it" }

private fun Project.resolveCompat(alias: String): Pair<List<Provider<MinimalExternalModuleDependency>>, String?> {
    val loader = name.substringAfterLast('-')
    val libraries = mutableListOf<Provider<MinimalExternalModuleDependency>>()
    for (entry in modMetadata.list("compat.$alias") + modMetadata.list("compat.$alias.$loader") + modMetadata.list("compat.$alias.$name")) {
        val library = minecraftCatalog.findLibrary("$entry-$loader").or { minecraftCatalog.findLibrary(entry) }
        if (library.isEmpty) {
            return libraries to "Compat id '$alias' needs '$entry', which is not in the Minecraft $minecraftVersion catalog"
        }
        if (library.get().get().versionConstraint.requiredVersion == "WIP") {
            return libraries to "Compat id '$alias' is WIP for Minecraft $minecraftVersion $loader: '$entry' has no build yet"
        }
        libraries += library.get()
    }
    return libraries to null
}

private fun Project.addNonTransitive(configuration: String, libraries: List<Provider<MinimalExternalModuleDependency>>) {
    libraries.forEach {
        dependencies.addProvider<MinimalExternalModuleDependency, ExternalModuleDependency>(configuration, it) {
            isTransitive = false
        }
    }
}

fun Project.addCompatCompileOnly(configuration: String) {
    val sources = extensions.getByType(SourceSetContainer::class.java).getByName("main").java
    for (alias in knownCompatAliases) {
        val (libraries, problem) = resolveCompat(alias)
        if (problem == null) {
            addNonTransitive(configuration, libraries)
        } else {
            sources.exclude("**/compat/$alias/**")
        }
    }
}

fun Project.addCompatRuntime(configuration: String) {
    val known = knownCompatAliases
    val problems = mutableListOf<String>()
    val libraries = mutableListOf<Provider<MinimalExternalModuleDependency>>()
    for (alias in compatAliases) {
        if (alias !in known) {
            problems += "Unknown compat id '$alias' for ${modMetadata.id}. Known: ${known.joinToString()}"
            continue
        }
        val (resolved, problem) = resolveCompat(alias)
        if (problem == null) libraries += resolved else problems += problem
    }
    if (problems.isNotEmpty()) {
        val project = this
        gradle.taskGraph.whenReady {
            if (allTasks.any { it.project == project && it.name.startsWith("run") }) {
                throw GradleException(problems.joinToString("\n"))
            }
        }
        return
    }
    addNonTransitive(configuration, libraries)
    if (isObfuscatedMinecraft && name.endsWith("-fabric")) {
        addBundledJars(configuration, libraries)
    }
}

private fun Project.addBundledJars(configuration: String, libraries: List<Provider<MinimalExternalModuleDependency>>) {
    val mods = configurations.detachedConfiguration(*libraries.map { dependencies.create(it.get()) }.toTypedArray())
    mods.isTransitive = false
    dependencies.add(configuration, files(mods.map { zipTree(it).matching { include("META-INF/jars/*.jar") } }))
}
