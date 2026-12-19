import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.ExternalModuleDependency
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider

val Project.minecraftVersion: String
    get() = name.substringBeforeLast('-')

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

fun Project.addCompatRuntime(configuration: String) {
    val loader = name.substringAfterLast('-')
    val metadata = modMetadata
    val known = knownCompatAliases
    val problems = mutableListOf<String>()
    val libraries = mutableListOf<Provider<MinimalExternalModuleDependency>>()
    for (alias in compatAliases) {
        if (alias !in known) {
            throw GradleException("Unknown compat id '$alias' for ${metadata.id}. Known: ${known.joinToString()}")
        }
        for (entry in metadata.list("compat.$alias") + metadata.list("compat.$alias.$loader")) {
            val library = minecraftCatalog.findLibrary("$entry-$loader").or { minecraftCatalog.findLibrary(entry) }
            if (library.isEmpty) {
                problems += "Compat id '$alias' needs '$entry', which is not in the Minecraft $minecraftVersion catalog"
                break
            } else if (library.get().get().versionConstraint.requiredVersion == "WIP") {
                problems += "Compat id '$alias' is WIP for Minecraft $minecraftVersion $loader: '$entry' has no build yet"
                break
            } else {
                libraries += library.get()
            }
        }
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
    libraries.forEach {
        dependencies.addProvider<MinimalExternalModuleDependency, ExternalModuleDependency>(configuration, it) {
            isTransitive = false
        }
    }
}
