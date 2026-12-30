import org.gradle.api.GradleException
import org.gradle.api.Named
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.artifacts.type.ArtifactTypeDefinition
import org.gradle.api.attributes.Attribute
import org.gradle.api.attributes.Usage
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.Exec
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.Sync
import org.gradle.api.tasks.testing.Test
import org.gradle.language.jvm.tasks.ProcessResources
import java.security.MessageDigest
import java.util.zip.ZipFile
import groovy.json.JsonSlurper

plugins {
    id("dev.prism")
}

group = "com.salts_inventory_update"
version = "0.1.7"

// A Minecraft-specific hotfix does not advance the other Core release targets.
val coreVersionOverrides = mapOf("1.20.1" to providers.gradleProperty("coreVersion1_20_1").get())
fun coreVersionFor(minecraftVersion: String): String =
    coreVersionOverrides[minecraftVersion] ?: rootProject.version.toString()

// QA snapshots can require a newer installed loader/API than the release compile baseline.
// Ordinary builds do not read or apply any runtime override.
@Suppress("UNCHECKED_CAST")
val compatibilityQaManifest = providers.gradleProperty("compatibilityQaManifest").orNull?.let {
    JsonSlurper().parse(file(it)) as Map<String, Any>
}
fun qaRuntimeVersion(minecraft: String, dependency: String, baseline: String): String {
    val snapshot = compatibilityQaManifest ?: return baseline
    if (snapshot["minecraft"] != minecraft) return baseline
    val runtime = snapshot["runtime"] as? Map<*, *> ?: return baseline
    return runtime[dependency] as? String ?: baseline
}

// Some publisher ports require newer Forge releases. Only the active QA fixture
// supplies an override, leaving the shipping loader baseline unchanged.
val qaForgeVersion = if (compatibilityQaManifest?.get("loader") == "forge") {
    qaRuntimeVersion("1.20.1", "forge", "47.4.0")
} else "47.4.0"

@Suppress("UNCHECKED_CAST")
val controlifyTargetPins = (JsonSlurper().parse(rootProject.file("controlify/targets.json")) as Map<*, *>)
    .get("targets") as List<Map<String, Any>>


val modMenuVersions = mapOf(
    "1.20.1" to "7.2.2",
    "1.21.1" to "11.0.4",
    "1.21.11" to "17.0.0",
    "26.1.2" to "18.0.2",
    "26.2" to "20.0.0-beta.4",
    "26.4" to "22.0.0-rc.3",
    "26.3" to "21.0.0"
)

val includeFunctionalTests = providers.gradleProperty("includeFunctionalTests")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)
val enableDesktopRunDiagnostics = providers.gradleProperty("saltsDesktopRunDiagnostics")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(true)
val enableDesktopRunTrace = providers.gradleProperty("saltsDesktopRunTrace")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(true)
val includeJeiRuntime = providers.gradleProperty("includeJeiRuntime")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)
val includeReiRuntime = providers.gradleProperty("includeReiRuntime")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)
val includeEmiRuntime = providers.gradleProperty("includeEmiRuntime")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)
val includeSophisticatedRuntime = providers.gradleProperty("includeSophisticatedRuntime")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)

val nonFabricSharedSourceExcludes = listOf(
    "**/SaltsInventoryUpdateFabric.java",
    "**/SaltsInventoryUpdateFabricClient.java",
    "**/FabricHotbarDecorationsMixin.java",
    "**/compat/rei/SaltsReiClientPlugin.java",
    "**/compat/emi/SaltsEmiClientPlugin.java"
)

fun fabricPlatformSourceDir(minecraftVersion: String) =
    rootProject.file(
        if (minecraftVersion == "1.20.1") {
            "versions/fabric-platform-legacy/src/main/java"
        } else {
            "versions/fabric-platform-modern/src/main/java"
        }
    )

fun SourceSet.addLoaderSourceDirs(minecraftVersion: String, loaderName: String) {
    val sourceDirs = listOf(
        rootProject.file("versions/$minecraftVersion/fabric/src/main/java"),
        rootProject.file("versions/$loaderName-shim/src/main/java")
    )
    val currentDirs = java.srcDirs.map { it.canonicalFile }.toMutableSet()
    sourceDirs.forEach { sourceDir ->
        if (currentDirs.add(sourceDir.canonicalFile)) {
            java.srcDir(sourceDir)
        }
    }
    java.exclude(nonFabricSharedSourceExcludes)
}

fun SourceSet.addFunctionalTestSourceDir() {
    val sourceDir = rootProject.file("functional-tests/src/main/java")
    val currentDirs = java.srcDirs.map { it.canonicalFile }.toMutableSet()
    if (currentDirs.add(sourceDir.canonicalFile)) {
        java.srcDir(sourceDir)
    }
}

fun SourceSet.addFabricModMenuSourceDir() {
    val sourceDir = rootProject.file("compatibility/fabric-modmenu/src/main/java")
    val currentDirs = java.srcDirs.map { it.canonicalFile }.toMutableSet()
    if (currentDirs.add(sourceDir.canonicalFile)) {
        java.srcDir(sourceDir)
    }
}

fun SourceSet.addCoreFabricModMenuSourceDir() {
    java.srcDir(rootProject.file("core-integrations/modmenu/src/main/java"))
}

fun SourceSet.addFabricPlatformSourceDir(minecraftVersion: String) {
    val sourceDir = fabricPlatformSourceDir(minecraftVersion)
    val currentDirs = java.srcDirs.map { it.canonicalFile }.toMutableSet()
    if (currentDirs.add(sourceDir.canonicalFile)) {
        java.srcDir(sourceDir)
    }
}

// Prism otherwise resolves common mappings from live Maven metadata during
// configuration, including for versions unrelated to the selected task.
val neoFormPins = mapOf(
    "1.21.1" to "1.21.1-20240808.144430",
    "1.21.11" to "1.21.11-20251209.172050",
    "26.1.2" to "26.1.2-2",
    "26.2" to "26.2-1",
    "26.4" to "26.4-1",
    "26.3" to "26.3-1",
)

prism {
    metadata {
        expand("legacy_core_version", coreVersionFor("1.20.1"))
        modId = "salts_inventory_update"
        name = "Salt's Inventory Update"
        description = "Salt's Inventory Update upgrades Minecraft inventories with expandable player storage and desktop-style movable container windows. Move, pin, resize, and snap supported inventory screens, and optionally browse supported recipe browsers in a Salt desktop window with ingredient search, recipe and uses views, bookmarks, history, and Move Items transfers where available. Tune the experience with /saltsinventory config or the mod-list config button. API hooks are available for add-ons and supported screens.\\n\\nDiscord: https://discord.gg/kfdE9gGGxP\\nAPI: https://salt-and-fries.github.io/Salt-s-Inventory-Update/\\nSource: https://github.com/Salt-and-Fries/Salt-s-Inventory-Update\\nDonate: https://www.paypal.com/donate/?business=ERE5F32WV4NWN&no_recurring=1&currency_code=USD"
        license = "MIT"
    }

    // Optional publishing skeleton, modeled after Animal Weights.
    // Fill in project IDs before uncommenting.
    /*
    publishing {
        type = BETA

        curseforge {
            accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
            projectId = "000000"
        }

        modrinth {
            accessToken = providers.environmentVariable("MODRINTH_TOKEN")
            projectId = "salts-inventory-update"
        }
    }
    */

    // Uncomment when you need CurseMaven dependencies.
    // curseMaven()

    sharedCommon {
        dependencies {
            // Dependencies here are visible to every Minecraft version's common source set.
            // compileOnly("com.google.code.gson:gson:2.10.1")
        }
    }

    version("26.1.2") {
        neoFormVersion = neoFormPins.getValue(minecraftVersion)
        if (rootProject.findProject(":26.1.2:fabric") != null) fabric {
            loaderVersion = qaRuntimeVersion("26.1.2", "fabric_loader", "0.19.2")
            fabricApi(qaRuntimeVersion("26.1.2", "fabric_api", "0.149.0+26.1.2"))
        }
        neoforge {
            loaderVersion = qaRuntimeVersion("26.1.2", "neoforge", "26.1.2.59-beta")
        }
    }

    version("26.2") {
        neoFormVersion = neoFormPins.getValue(minecraftVersion)
        if (rootProject.findProject(":26.2:fabric") != null) fabric {
            loaderVersion = qaRuntimeVersion("26.2", "fabric_loader", "0.19.3")
            fabricApi(qaRuntimeVersion("26.2", "fabric_api", "0.153.0+26.2"))
        }
        neoforge {
            loaderVersion = qaRuntimeVersion("26.2", "neoforge", "26.2.0.90")
        }
    }

    version("26.3") {
        neoFormVersion = neoFormPins.getValue(minecraftVersion)
        if (rootProject.findProject(":26.3:fabric") != null) fabric {
            loaderVersion = qaRuntimeVersion("26.3", "fabric_loader", "0.19.5")
            fabricApi(qaRuntimeVersion("26.3", "fabric_api", "0.161.0+26.3"))
        }
        neoforge {
            loaderVersion = qaRuntimeVersion("26.3", "neoforge", "26.3.0.76")
        }
    }
    version("26.4") {
        neoFormVersion = neoFormPins.getValue(minecraftVersion)
        if (rootProject.findProject(":26.4:fabric") != null) fabric {
            loaderVersion = qaRuntimeVersion("26.4", "fabric_loader", "0.20.1")
            fabricApi(qaRuntimeVersion("26.4", "fabric_api", "0.170.1+26.4.1"))
        }
        neoforge {
            loaderVersion = qaRuntimeVersion("26.4", "neoforge", "26.4.0.34-beta")
        }
    }

    version("1.21.11") {
        neoFormVersion = neoFormPins.getValue(minecraftVersion)
        if (rootProject.findProject(":1.21.11:fabric") != null) fabric {
            loaderVersion = qaRuntimeVersion("1.21.11", "fabric_loader", "0.19.2")
            fabricApi(qaRuntimeVersion("1.21.11", "fabric_api", "0.141.4+1.21.11"))
        }
        neoforge {
            loaderVersion = qaRuntimeVersion("1.21.11", "neoforge", "21.11.42")
        }
    }

    version("1.21.1") {
        neoFormVersion = neoFormPins.getValue(minecraftVersion)
        if (rootProject.findProject(":1.21.1:fabric") != null) fabric {
            loaderVersion = qaRuntimeVersion("1.21.1", "fabric_loader", "0.16.10")
            fabricApi(qaRuntimeVersion("1.21.1", "fabric_api", "0.116.1+1.21.1"))
        }
        neoforge {
            loaderVersion = qaRuntimeVersion("1.21.1", "neoforge", "21.1.229")
        }
    }

    version("1.20.1") {
        if (rootProject.findProject(":1.20.1:fabric") != null) fabric {
            loaderVersion = qaRuntimeVersion("1.20.1", "fabric_loader", "0.16.10")
            fabricApi(qaRuntimeVersion("1.20.1", "fabric_api", "0.92.6+1.20.1"))
        }
        forge {
            loaderVersion = qaForgeVersion
        }
    }
    mod("controlify") {
        version = providers.gradleProperty("controlifyVersion").get()
        metadata {
            // Companions have their own release label and target-specific Core dependency.
            expand("core_version", rootProject.version.toString())
            expand("legacy_core_version", coreVersionFor("1.20.1"))
            modId = "salts_inventory_controlify"
            name = "Salt's Inventory Controlify"
            description = "Controller radial inventory workspace for Salt's Inventory Update. Requires the matching core mod and Controlify."
            license = "MIT"
        }
        version("1.20.1") {
            if (rootProject.findProject(":1.20.1:fabric") != null) fabric {
                loaderVersion = "0.18.2"
                fabricApi("0.92.6+1.20.1")
            }
            forge {
                loaderVersion = "47.4.0"
            }
        }
        version("1.21.1") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":1.21.1:fabric") != null) fabric {
                loaderVersion = "0.18.2"
                fabricApi("0.116.1+1.21.1")
            }
            neoforge {
                loaderVersion = "21.1.229"
            }
        }
        version("1.21.11") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":1.21.11:fabric") != null) fabric {
                loaderVersion = "0.19.2"
                fabricApi("0.141.4+1.21.11")
            }
            neoforge { loaderVersion = "21.11.42" }
        }
        version("26.1.2") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":26.1.2:fabric") != null) fabric {
                loaderVersion = "0.19.5"
                fabricApi("0.149.0+26.1.2")
            }
            neoforge { loaderVersion = "26.1.2.59-beta" }
        }
        version("26.2") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":26.2:fabric") != null) fabric {
                loaderVersion = "0.19.5"
                fabricApi("0.153.0+26.2")
            }
            neoforge { loaderVersion = "26.2.0.90" }
        }
        version("26.3") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":26.3:fabric") != null) fabric {
                loaderVersion = "0.19.5"
                fabricApi("0.161.0+26.3")
            }
            neoforge { loaderVersion = "26.3.0.76" }
        }
        version("26.4") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":26.4:fabric") != null) fabric {
                loaderVersion = "0.20.1"
                fabricApi("0.170.1+26.4.1")
            }
            neoforge { loaderVersion = "26.4.0.34-beta" }
        }
    }
    mod("compatibility") {
        version = providers.gradleProperty("compatibilityVersion").get()
        metadata {
            // Legacy targets require their specific Core hotfix, independently of this mod's version.
            expand("core_version", rootProject.version.toString())
            expand("legacy_core_version", coreVersionFor("1.20.1"))
            modId = "salts_inventory_compat"
            name = "Salt's Inventory Compatibility"
            description = "Optional third-party inventory and recipe-browser integrations for Salt's Inventory Update. Requires the matching core mod."
            license = "MIT AND LGPL-3.0-or-later"
        }
        version("26.1.2") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":26.1.2:fabric") != null) fabric {
                loaderVersion = qaRuntimeVersion("26.1.2", "fabric_loader", "0.19.2")
                fabricApi(qaRuntimeVersion("26.1.2", "fabric_api", "0.149.0+26.1.2"))
            }
            neoforge {
                loaderVersion = qaRuntimeVersion("26.1.2", "neoforge", "26.1.2.59-beta")
            }
        }

        version("26.2") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":26.2:fabric") != null) fabric {
                loaderVersion = qaRuntimeVersion("26.2", "fabric_loader", "0.19.3")
                fabricApi(qaRuntimeVersion("26.2", "fabric_api", "0.153.0+26.2"))
            }
            neoforge {
                loaderVersion = qaRuntimeVersion("26.2", "neoforge", "26.2.0.90")
            }
        }

        version("26.3") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":26.3:fabric") != null) fabric {
                loaderVersion = qaRuntimeVersion("26.3", "fabric_loader", "0.19.5")
                fabricApi(qaRuntimeVersion("26.3", "fabric_api", "0.161.0+26.3"))
            }
            neoforge {
                loaderVersion = qaRuntimeVersion("26.3", "neoforge", "26.3.0.76")
            }
        }
        version("26.4") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":26.4:fabric") != null) fabric {
                loaderVersion = qaRuntimeVersion("26.4", "fabric_loader", "0.20.1")
                fabricApi(qaRuntimeVersion("26.4", "fabric_api", "0.170.1+26.4.1"))
            }
            neoforge {
                loaderVersion = qaRuntimeVersion("26.4", "neoforge", "26.4.0.34-beta")
            }
        }

        version("1.21.11") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":1.21.11:fabric") != null) fabric {
                loaderVersion = qaRuntimeVersion("1.21.11", "fabric_loader", "0.19.2")
                fabricApi(qaRuntimeVersion("1.21.11", "fabric_api", "0.141.4+1.21.11"))
            }
            neoforge {
                loaderVersion = qaRuntimeVersion("1.21.11", "neoforge", "21.11.42")
            }
        }

        version("1.21.1") {
            neoFormVersion = neoFormPins.getValue(minecraftVersion)
            if (rootProject.findProject(":1.21.1:fabric") != null) fabric {
                loaderVersion = qaRuntimeVersion("1.21.1", "fabric_loader", "0.16.10")
                fabricApi(qaRuntimeVersion("1.21.1", "fabric_api", "0.116.1+1.21.1"))
            }
            neoforge {
                loaderVersion = qaRuntimeVersion("1.21.1", "neoforge", "21.1.229")
            }
        }

        version("1.20.1") {
            if (rootProject.findProject(":1.20.1:fabric") != null) fabric {
                loaderVersion = qaRuntimeVersion("1.20.1", "fabric_loader", "0.16.10")
                fabricApi(qaRuntimeVersion("1.20.1", "fabric_api", "0.92.6+1.20.1"))
            }
            forge {
                loaderVersion = qaForgeVersion
            }
        }
    }

}

val sharedTextureSources = tasks.register<Exec>("verifySharedTextures") {
    group = "verification"
    description = "Checks shared texture ownership and prevents per-version source copies."
    commandLine("python", rootProject.file("tools/verify-shared-textures.py"))
}

subprojects {
    // Loader plugins add this repository before the mod repositories. Only
    // mappings belong here. Unrelated requests can otherwise block all targets.
    repositories.withType<MavenArtifactRepository>().configureEach {
        if (url.host == "maven.parchmentmc.org") {
            content { includeGroupAndSubgroups("org.parchmentmc") }
        }
    }
    if (System.getenv("GITHUB_ACTIONS") == "true") {
        // Loader plugins also declare Central in project repositories. A 429
        // there aborts resolution before Gradle can consult the loader's Maven.
        repositories.withType<MavenArtifactRepository>().configureEach {
            if (url.toString().trimEnd('/') == "https://repo.maven.apache.org/maven2") {
                url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
            }
        }
    }

    val minecraftVersion = parent?.name
    val compatibilityModule = path.startsWith(":compatibility:")
    val controlifyModule = path.startsWith(":controlify:")
    val coreModule = !compatibilityModule && !controlifyModule

    // Optional client hooks are adapted to each pinned upstream Minecraft/loader artifact.
    if (coreModule && minecraftVersion != null && name in setOf("fabric", "forge", "neoforge")
        && !(minecraftVersion == "26.4" && name == "neoforge")) {
        @Suppress("UNCHECKED_CAST")
        val targets = (JsonSlurper().parse(rootProject.file("gradle/spatial-gui-targets.json")) as Map<*, *>)["targets"] as List<Map<String, Any>>
        val spatial = targets.single { it["minecraft"] == minecraftVersion && it["loader"] == name }
        val generated = layout.buildDirectory.dir("generated/spatial-gui")
        val prepareSpatial = tasks.register<Exec>("prepareSpatialGuiIntegration") {
            inputs.files(rootProject.fileTree("core-integrations/spatial-gui/src/main"), rootProject.file("tools/generate-spatial-sources.py"), rootProject.file("gradle/spatial-gui-targets.json"))
            inputs.property("minecraft", minecraftVersion)
            inputs.property("loader", project.name)
            outputs.dir(generated)
            commandLine("python", rootProject.file("tools/generate-spatial-sources.py"), "--minecraft", minecraftVersion, "--loader", project.name, "--output", generated.get().asFile)
        }
        afterEvaluate {
            val mapped = (name == "fabric" && !minecraftVersion.startsWith("26.")) || name == "forge"
            dependencies.add(if (mapped) "modCompileOnly" else "compileOnly", spatial["coordinate"] as String)
            if(name=="forge") {
                dependencies.add("compileOnly", "io.github.llamalad7:mixinextras-common:0.5.3")
                dependencies.add("annotationProcessor", "io.github.llamalad7:mixinextras-common:0.5.3")
            }
            extensions.getByType<SourceSetContainer>().named("main") {
                java.srcDir(prepareSpatial.map { generated.get().dir("java") })
                resources.srcDir(prepareSpatial.map { generated.get().dir("resources") })
            }
            tasks.named("compileJava").configure { dependsOn(prepareSpatial) }
            tasks.named("processResources").configure { dependsOn(prepareSpatial) }
        }
    }

    if (compatibilityModule && minecraftVersion == "1.20.1" && name == "fabric") {
        repositories.maven {
            url = uri("https://maven.ladysnake.org/releases")
            content { includeGroup("dev.onyxstudios.cardinal-components-api") }
        }
        afterEvaluate {
            dependencies.add("modCompileOnly", "dev.onyxstudios.cardinal-components-api:cardinal-components-base:5.2.0")
            dependencies.add("modCompileOnly", "maven.modrinth:trinkets:AHxQGtuC")
            if (providers.gradleProperty("includeTrinketsRuntime").map { it.toBoolean() }.getOrElse(false)) {
                dependencies.add("modLocalRuntime", "maven.modrinth:trinkets:AHxQGtuC")
                dependencies.add("modLocalRuntime", "dev.onyxstudios.cardinal-components-api:cardinal-components-base:5.2.0")
                dependencies.add("modLocalRuntime", "dev.onyxstudios.cardinal-components-api:cardinal-components-entity:5.2.0")
            }
        }
    }

    // The hosted observer and Fzzy's reflective editor both need named types.
    if (coreModule && name == "fabric" && minecraftVersion in setOf("1.20.1", "1.21.1", "1.21.11")
        && System.getenv("RUNNER_ENVIRONMENT") == "github-hosted") {
        compatibilityQaManifest?.takeIf {
            it["minecraft"] == minecraftVersion && it["loader"] == name && it["scenario"] == "fzzy"
        }?.let {
            apply(from = rootProject.file("functional-tests/atm-fzzy/loom.gradle"))
        }
    }

    // Let Loom map the enum extensions in the Refabricated cooking book and
    // Iris' static 1.21.1 selectors before the hosted launch. Loader's runtime
    // remapper cannot handle these two inputs in the named development client.
    if (coreModule && minecraftVersion in setOf("1.21.1", "1.21.11") && name == "fabric") {
        compatibilityQaManifest?.takeIf {
            it["minecraft"] == minecraftVersion && it["loader"] == name &&
                (it["scenario"] == "pantry" || (minecraftVersion == "1.21.1" && it["scenario"] == "videomods"))
        }?.let { snapshot ->
            val inputs = snapshot["artifacts"] as List<*>
            val expected = if (snapshot["scenario"] == "pantry") "farmersdelight" else "iris"
            val mod = inputs.filterIsInstance<Map<*, *>>().single { it["loomMod"] == expected }
            val archive = rootProject.file(mod["path"] as String)
            val hash = MessageDigest.getInstance("SHA-512").digest(archive.readBytes()).joinToString("") { "%02x".format(it) }
            check(hash == mod["sha512"]) { "Changed $expected runtime input" }
            val runtime = if (expected == "iris") {
                val prepared = rootProject.file(mod["loomInput"] as String)
                val digest = MessageDigest.getInstance("SHA-512").digest(prepared.readBytes()).joinToString("") { "%02x".format(it) }
                check(digest == mod["loomSha512"]) { "Changed static Iris runtime input" }
                prepared
            } else archive
            afterEvaluate { dependencies.add("modLocalRuntime", files(runtime)) }
        }
    }

    if (minecraftVersion == "1.21.1" && name == "fabric") {
        // Loom resolves copies of the mod configurations before publishing local
        // remapped artifacts. Select Fabric API's loader at the source. Optional
        // integrations can otherwise pull an incompatible version into another scope.
        val apiGroup = "net.fabricmc.fabric-api"
        val resourceLoader = "fabric-resource-loader-v0"
        configurations.matching { name.startsWith("mod") }.configureEach {
            dependencies.withType<org.gradle.api.artifacts.ExternalModuleDependency>().configureEach {
                if (group != apiGroup || name != resourceLoader) {
                    exclude(mapOf("group" to apiGroup, "module" to resourceLoader))
                }
            }
        }
        afterEvaluate {
            dependencies.add("modImplementation", "$apiGroup:$resourceLoader:1.3.1+5b5275af19!!")
        }
    }
    if (compatibilityModule && minecraftVersion == "1.21.1" && name == "fabric") {
        repositories.maven {
            url = uri("https://maven.ladysnake.org/releases")
            content { includeGroup("org.ladysnake.cardinal-components-api") }
        }
        afterEvaluate {
            dependencies.add("modCompileOnly", "org.ladysnake.cardinal-components-api:cardinal-components-base:6.1.0")
            dependencies.add("modCompileOnly", "maven.modrinth:trinkets:JagCscwi")
            if (providers.gradleProperty("includeTrinketsRuntime").map { it.toBoolean() }.getOrElse(false)) {
                dependencies.add("modLocalRuntime", "maven.modrinth:trinkets:JagCscwi")
                dependencies.add("modLocalRuntime", "org.ladysnake.cardinal-components-api:cardinal-components-base:6.1.0")
                dependencies.add("modLocalRuntime", "org.ladysnake.cardinal-components-api:cardinal-components-entity:6.1.0")
            }
        }
    }

    if (compatibilityModule && minecraftVersion != null && name in setOf("fabric", "forge", "neoforge")) {
        @Suppress("UNCHECKED_CAST")
        val targets = (JsonSlurper().parse(rootProject.file("gradle/raised-targets.json")) as Map<*, *>)["targets"] as List<Map<String, Any>>
        val raised = targets.single { it["minecraft"] == minecraftVersion && it["loader"] == name }
        afterEvaluate {
            val mappedFabric = name == "fabric" && !minecraftVersion.startsWith("26.")
            dependencies.add(if (mappedFabric) "modCompileOnly" else "compileOnly", raised["coordinate"] as String)
            extensions.getByType<SourceSetContainer>().named("main") {
                java.srcDir(rootProject.file("compatibility/raised/src/main/java"))
            }
            if (providers.gradleProperty("includeRaisedRuntime").map { it.toBoolean() }.getOrElse(false)) {
                dependencies.add(if (mappedFabric) "modLocalRuntime" else "runtimeOnly", raised["coordinate"] as String)
            }
        }
    }

    if (coreModule && minecraftVersion != null && name in setOf("fabric", "forge", "neoforge")) {
        @Suppress("UNCHECKED_CAST")
        val targets = (JsonSlurper().parse(rootProject.file("gradle/mouse-tweaks-targets.json")) as Map<*, *>)["targets"] as List<Map<String, Any>>
        val mouseTweaks = targets.single { it["minecraft"] == minecraftVersion && it["loader"] == name }
        afterEvaluate {
            val configurationName = if (name == "fabric" && !minecraftVersion.startsWith("26.")) "modCompileOnly" else "compileOnly"
            dependencies.add(configurationName, mouseTweaks["coordinate"] as String)
        }
    }

    if (coreModule && minecraftVersion in coreVersionOverrides && name in setOf("common", "fabric", "forge", "neoforge")) {
        afterEvaluate {
            version = coreVersionFor(minecraftVersion!!)
            tasks.withType<AbstractArchiveTask>().configureEach {
                archiveVersion.set(project.version.toString())
            }
        }
    }

    if (controlifyModule && minecraftVersion != null && name in setOf("fabric", "forge", "neoforge")) {
        val fabricTarget = name == "fabric"
        val mappedFabric = fabricTarget && !minecraftVersion.startsWith("26.")
        val pin = controlifyTargetPins.single {
            it["minecraft"] == minecraftVersion && it["loader"] == name
        }
        fun coordinate(kind: String): String {
            val dependency = pin.getValue(kind) as Map<*, *>
            return "maven.modrinth:${dependency["project"]}:${dependency["version_id"]}"
        }
        if (name == "forge") {
            repositories.maven {
                name = "ControlifyForgeRuntime"
                url = uri("https://www.cursemaven.com")
                content { includeModule("curse.maven", "mixin-args-1257105") }
            }
        }
        afterEvaluate {
            dependencies.add(if (mappedFabric || name == "forge") "modImplementation" else "implementation", coordinate("controller"))
            dependencies.add(if (mappedFabric || name == "forge") "modRuntimeOnly" else "runtimeOnly", coordinate("yacl"))
            @Suppress("UNCHECKED_CAST")
            val runtimeDependencies = pin["runtime_dependencies"] as? List<Map<String, Any?>> ?: emptyList()
            runtimeDependencies.forEach { dependencies.add("runtimeOnly", it.getValue("coordinate") as String) }
        }
    }

    if (compatibilityModule && minecraftVersion == "1.20.1" && name == "forge") {
        afterEvaluate {
            @Suppress("UNCHECKED_CAST")
            val mappingsType = Class.forName("net.neoforged.moddevgradle.legacyforge.internal.MinecraftMappings") as Class<Named>
            val mappingsAttribute = Attribute.of("net.neoforged.moddevgradle.legacy.minecraft_mappings.v2", mappingsType)
            val nativeAe2 = configurations.maybeCreate("ae2NativeNamed").apply {
                isCanBeConsumed = false
                isCanBeResolved = true
                attributes {
                    attribute(mappingsAttribute, objects.named(mappingsType, "named"))
                    attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ArtifactTypeDefinition.JAR_TYPE)
                    attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage::class.java, Usage.JAVA_RUNTIME))
                }
            }
            dependencies.add(nativeAe2.name, "maven.modrinth:ae2:jYgSnxye")
            dependencies.add("compileOnly", files(nativeAe2))
            if (providers.gradleProperty("includeAe2Runtime").map(String::toBoolean).getOrElse(false)) {
                dependencies.add("runtimeOnly", files(nativeAe2))
                dependencies.add("modRuntimeOnly", "maven.modrinth:guideme:20.1.7")
            }
        }
    }

    plugins.withId("java") {
        if (minecraftVersion != null && name in setOf("fabric", "forge", "neoforge")) {
            if (coreModule) {
                if (name == "fabric" && minecraftVersion in setOf("1.20.1", "1.21.1")) {
                    extensions.getByType<SourceSetContainer>().named("test") {
                        java.srcDir(rootProject.file("versions/classic-shared/src/test/java"))
                    }
                }
                val main = extensions.getByType<SourceSetContainer>().named("main")
                tasks.register<Jar>("publicApiJar") {
                    group = "build"
                    description = "Exports the named API for consumers on this Minecraft and loader target."
                    dependsOn(tasks.named("classes"))
                    archiveClassifier.set("api-dev")
                    destinationDirectory.set(layout.buildDirectory.dir("api"))
                    from(main.map { it.output }) { include("com/salts_inventory_update/api/**") }
                }
            }
            val artworkModule = if (compatibilityModule) "compatibility" else if (controlifyModule) "controlify" else "core"
            extensions.getByType<SourceSetContainer>().named("main") {
                if (coreModule) {
                    if (minecraftVersion != "26.4") java.srcDir(rootProject.file("versions/native-shared/src/main/java"))
                    if (minecraftVersion == "1.21.1") {
                        // The ATM10 header has two additional commands. Keep the other
                        // releases' exhaustive control switches and artwork unchanged.
                        val oldControls = rootProject.file("versions/native-shared/src/main/java/com/salts_inventory_update/client/WindowControl.java")
                        java.exclude { it.file == oldControls }
                    }
                    if (minecraftVersion in setOf("1.20.1", "1.21.1")) {
                        java.srcDir(rootProject.file("versions/classic-shared/src/main/java"))
                    }
                    if (minecraftVersion != "1.20.1") java.srcDir(rootProject.file("versions/modern-shared/src/main/java"))
                    if (minecraftVersion !in setOf("1.20.1", "1.21.1")) {
                        java.srcDir(rootProject.file("versions/identifier-shared/src/main/java"))
                    }
                }
                if (minecraftVersion.startsWith("26.") && minecraftVersion != "26.4" && (coreModule || compatibilityModule)) {
                    val module = if (compatibilityModule) "compatibility/" else ""
                    java.srcDir(rootProject.file("${module}versions/extractor-shared/src/main/java"))
                }
                // Real source roots keep normal resource processing, incremental builds and source JARs in sync.
                resources.srcDir(rootProject.file("artwork/shared-resources/$artworkModule"))
                resources.exclude("**/*.pdn", "**/.gitkeep")
            }
            tasks.named("check").configure { dependsOn(sharedTextureSources) }
        }
        if (name == "fabric" && minecraftVersion != null &&
            (minecraftVersion == "1.20.1" || (compatibilityModule && minecraftVersion.startsWith("26.")))) {
            // Cupboard shares its config with Forge 1.20.1. Fabric uses inline
            // selectors or the official names on 26.x and ships no Forge map.
            tasks.named<ProcessResources>("processResources") {
                // Gradle tracks file contents, but a changed line filter alone can leave stale outputs.
                inputs.property("mixinRemapping", "inline")
                filesMatching("*.mixins.json") {
                    filter { line: String ->
                        if (line.trimStart().startsWith("\"refmap\":")) null else line
                    }
                }
            }
        }
        dependencies.add("compileOnly", "org.jspecify:jspecify:1.0.0")
        if (path == ":common") {
            dependencies.add("testImplementation", "org.junit.jupiter:junit-jupiter:5.11.4")
            dependencies.add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher:1.11.4")
            tasks.named<JavaCompile>("compileTestJava") {
                // Exercise the shared inference algorithm without bootstrapping Minecraft.
                source(rootProject.file("versions/native-shared/src/main/java/com/salts_inventory_update/client/automatic/AutomaticContainerLayout.java"))
            }
            tasks.withType<Test>().configureEach {
                useJUnitPlatform()
            }
        }
        tasks.withType<Jar>().configureEach {
            exclude("**/*.pdn")
            if ((coreModule || controlifyModule || compatibilityModule) && minecraftVersion == "1.21.11" && project.name == "neoforge") {
                // NeoForge synthesizes metadata separately for client resources and server data.
                // A single explicit 1.21.11 pack range cannot express both format codecs.
                exclude("pack.mcmeta")
            }
            from(rootProject.file("LICENSE")) {
                rename { "LICENSE_salts_inventory_update" }
            }
        }
        if ((coreModule || controlifyModule || compatibilityModule) && minecraftVersion == "1.21.11" && project.name == "neoforge") {
            // Keep ordinary development resources consistent with the production archive.
            tasks.named<ProcessResources>("processResources") { exclude("pack.mcmeta") }
        }
    }

    repositories {
        // A failing repository can stop resolution before Gradle reaches Central.
        // Only consult mod publishers for the groups they supply.
        maven {
            name = "Terraformers"
            url = uri("https://maven.terraformersmc.com/releases/")
            content {
                includeGroup("com.terraformersmc")
                includeGroup("dev.emi")
            }
        }
        maven {
            name = "Jared's Maven"
            url = uri("https://maven.blamejared.com/")
            content { includeGroup("mezz.jei") }
        }
        maven {
            name = "ModMaven"
            url = uri("https://modmaven.dev/")
            content { includeGroup("mezz.jei") }
        }
        maven {
            name = "Shedaniel"
            url = uri("https://maven.shedaniel.me/")
            content {
                includeGroupAndSubgroups("me.shedaniel")
                includeGroup("dev.architectury")
            }
        }
        maven {
            name = "Sleeping Town"
            url = uri("https://repo.sleeping.town/")
            content { includeGroup("dev.emi") }
        }
        maven {
            name = "Modrinth"
            url = uri("https://api.modrinth.com/maven")
            content {
                includeGroup("maven.modrinth")
            }
        }
    }

    val sophisticatedVersions = mapOf(
        "26.4" to listOf("maven.modrinth:nmoqTijg:HbT41oA4", "maven.modrinth:TyCTlI4b:7wzwMgw7", "maven.modrinth:hMlaZH8f:K7BJMvFZ"),
        "26.3" to listOf("maven.modrinth:nmoqTijg:LUel1F77", "maven.modrinth:TyCTlI4b:wfDx3oyJ", "maven.modrinth:hMlaZH8f:vbyKOzIR"),
        "1.20.1" to listOf(
            "maven.modrinth:nmoqTijg:JGT2DD0v", // Sophisticated Core 1.20.1-1.3.84.2308
            "maven.modrinth:TyCTlI4b:as0tf712", // Sophisticated Backpacks 1.20.1-3.24.67.2109
            "maven.modrinth:hMlaZH8f:JCxeJIsN"  // Sophisticated Storage 1.20.1-1.4.86.2131
        ),
        "1.21.1" to listOf(
            "maven.modrinth:nmoqTijg:zvRSOlro", // Sophisticated Core 1.21.1-1.4.90.2299
            "maven.modrinth:TyCTlI4b:6apvKKGZ", // Sophisticated Backpacks 1.21.1-3.25.78.2107
            "maven.modrinth:hMlaZH8f:H7wGZ8Sl"  // Sophisticated Storage 1.21.1-1.5.91.2127
        ),
        "1.21.11" to listOf(
            "maven.modrinth:nmoqTijg:pmCuOREP", // Sophisticated Core 1.21.11-1.4.97.2313
            "maven.modrinth:TyCTlI4b:NzDlKHxL", // Sophisticated Backpacks 1.21.11-3.25.84.2111
            "maven.modrinth:hMlaZH8f:PJ4lJy4t"  // Sophisticated Storage 1.21.11-1.5.102.2130
        ),
        "26.1.2" to listOf(
            "maven.modrinth:nmoqTijg:tU9HuNqP", // Sophisticated Core 26.1.2-1.4.104.2314
            "maven.modrinth:TyCTlI4b:M5qQesFi", // Sophisticated Backpacks 26.1.2-3.25.90.2106
            "maven.modrinth:hMlaZH8f:KmorqxvZ"  // Sophisticated Storage 26.1.2-1.5.112.2123
        ),
        "26.2" to listOf(
            "maven.modrinth:nmoqTijg:MNbKeSux", // Sophisticated Core 26.2-1.4.101.2276
            "maven.modrinth:TyCTlI4b:O6LyTNAu", // Sophisticated Backpacks 26.2-3.25.90.2091
            "maven.modrinth:hMlaZH8f:F4SdMde3"  // Sophisticated Storage 26.2-1.5.108.2088
        )
    )
    if (compatibilityModule && minecraftVersion != null && name in setOf("forge", "neoforge")) {
        afterEvaluate {
            val dependenciesForVersion = sophisticatedVersions[minecraftVersion].orEmpty()
            // The Forge artifacts override Minecraft methods under their production SRG names.
            // Give javac and the Mixin processor the same named classes as the development client.
            val compileConfiguration = if (name == "forge") "modCompileOnly" else "compileOnly"
            dependenciesForVersion.forEach { dependency ->
                dependencies.add(compileConfiguration, dependency)
            }
            if (!includeSophisticatedRuntime.get()) {
                return@afterEvaluate
            }
            if (name == "forge" && minecraftVersion == "1.20.1") {
                @Suppress("UNCHECKED_CAST")
                val mappingsType = Class.forName("net.neoforged.moddevgradle.legacyforge.internal.MinecraftMappings") as Class<Named>
                val mappingsAttribute = Attribute.of("net.neoforged.moddevgradle.legacy.minecraft_mappings.v2", mappingsType)
                val namedMappings = objects.named(mappingsType, "named")
                val sophisticatedForgeRuntimeNamed = configurations.maybeCreate("sophisticatedForgeRuntimeNamed").apply {
                    isCanBeConsumed = false
                    isCanBeResolved = true
                    attributes {
                        attribute(mappingsAttribute, namedMappings)
                        attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ArtifactTypeDefinition.JAR_TYPE)
                        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage::class.java, Usage.JAVA_RUNTIME))
                    }
                }
                dependenciesForVersion.forEach { dependency ->
                    dependencies.add(sophisticatedForgeRuntimeNamed.name, dependency)
                }
                tasks.named<JavaExec>("runClient") {
                    classpath += files(sophisticatedForgeRuntimeNamed)
                }
            } else {
                dependenciesForVersion.forEach { dependency ->
                    dependencies.add("runtimeOnly", dependency)
                }
            }
        }
    }

    tasks.withType<JavaExec>().configureEach {
        if (name == "runClient") {
            val runTask = this
            runTask.doFirst {
                val staleJeiJars = runTask.workingDir
                    .resolve("mods")
                    .listFiles { file -> file.isFile && file.name.startsWith("jei-") && file.name.endsWith(".jar") }
                    .orEmpty()
                if (staleJeiJars.isNotEmpty()) {
                    project.delete(staleJeiJars)
                    logger.lifecycle(
                        "Removed ${staleJeiJars.size} stale JEI jar(s) from ${runTask.workingDir.resolve("mods")}; " +
                            "the optional development JEI runtime is managed by -PincludeJeiRuntime"
                    )
                }
                if (enableDesktopRunDiagnostics.get()) {
                    runTask.systemProperty("salts_inventory_update.desktopDebug", "true")
                    if (enableDesktopRunTrace.get()) {
                        runTask.systemProperty("salts_inventory_update.desktopTrace", "true")
                    }
                    logger.lifecycle(
                        "Salt's Inventory Update desktop diagnostics enabled for ${runTask.path} " +
                            "(disable with -PsaltsDesktopRunDiagnostics=false)"
                    )
                }
            }
        }
    }

    if (minecraftVersion != null && name == "forge") {
        // Forge reads MixinConfigs from the manifest. Keep source launches and
        // packaged JARs on the same mod-owned list, including the client AE2 hooks.
        val forgeMixinConfigs = when {
            compatibilityModule -> {
                val descriptor = file("src/main/resources/META-INF/mods.toml")
                    .readText().replace("\${mod_id}", "salts_inventory_compat")
                val entry = Regex("""\[\[mixins\]\]\s*config\s*=\s*"([^"]+\.mixins\.json)"\s*""")
                val configs = entry.findAll(descriptor).map { it.groupValues[1] }.toList()
                require(configs.isNotEmpty() && configs.size == configs.distinct().size) {
                    "Expected a nonempty list of unique Forge Compatibility mixin configurations"
                }
                configs
            }
            controlifyModule -> listOf("salts_inventory_controlify.mixins.json")
            else -> listOf("salts_inventory_update.mixins.json", "salts_inventory_update.spatial.mixins.json")
        }
        afterEvaluate {
            if (minecraftVersion == "1.20.1") {
                dependencies.add("annotationProcessor", "org.spongepowered:mixin:0.8.5:processor")
                val mainSourceSet = extensions.findByType(SourceSetContainer::class.java)?.named("main")?.get()
                val mixinExtension = extensions.findByName("mixin")
                if (mainSourceSet != null && mixinExtension != null) {
                    val config = mixinExtension.javaClass.getMethod("config", String::class.java)
                    forgeMixinConfigs.forEach { config.invoke(mixinExtension, it) }
                    // The companion development source sets have no Core JAR manifest.
                    if (!coreModule) config.invoke(mixinExtension, "salts_inventory_update.mixins.json")
                    mixinExtension.javaClass
                        .getMethod("add", SourceSet::class.java, String::class.java)
                        .invoke(mixinExtension, mainSourceSet, when {
                            compatibilityModule -> "salts_inventory_compat.refmap.json"
                            controlifyModule -> "salts_inventory_controlify.refmap.json"
                            else -> "salts_inventory_update.refmap.json"
                        })
                    logger.lifecycle("Salt's Inventory Update Forge 1.20.1 mixin refmap generation enabled")
                } else {
                    logger.warn("Salt's Inventory Update Forge 1.20.1 mixin refmap generation could not be enabled")
                }
            }
        }
        plugins.withId("java") {
            tasks.named<Jar>("jar") {
                val productionMixinConfigs = forgeMixinConfigs.joinToString(",")
                manifest.attributes("MixinConfigs" to productionMixinConfigs)
                // Prism's deferred Forge setup replaces this attribute with its first
                // registered config. Restore the complete, mod-owned list at packaging.
                doFirst {
                    manifest.attributes("MixinConfigs" to productionMixinConfigs)
                }
            }
        }
    }

    if (minecraftVersion != null && name == "fabric") {
        afterEvaluate {
            extensions.findByType(SourceSetContainer::class.java)?.named("main") {
                if (compatibilityModule) addFabricModMenuSourceDir()
                else if (coreModule) {
                    addFabricPlatformSourceDir(minecraftVersion)
                    addCoreFabricModMenuSourceDir()
                }
            }
            if (compatibilityModule || coreModule) modMenuVersions[minecraftVersion]?.let { modMenuVersion ->
                val configurationName = if (minecraftVersion.startsWith("26.")) "compileOnly" else "modCompileOnly"
                if (configurations.findByName(configurationName) != null) {
                    dependencies.add(configurationName, "com.terraformersmc:modmenu:$modMenuVersion")
                }
            }
            if (compatibilityModule && minecraftVersion == "1.20.1") {
                dependencies.add("modCompileOnly", "maven.modrinth:ae2:xIOhOI9C")
                if (providers.gradleProperty("includeAe2Runtime").map(String::toBoolean).getOrElse(false)) {
                    dependencies.add("modLocalRuntime", "maven.modrinth:ae2:xIOhOI9C")
                    // Loom's development launcher does not load AE2's nested
                    // Energy JAR. Use the same upstream dependency for QA only.
                    dependencies.add("modLocalRuntime", "teamreborn:energy:3.0.0")
                }
            }
        }
    }

    // Compile the hosted native controls against the same releases as the packaged clients.
    val jeiVersions = mapOf(
        "26.4" to "32.5.0.18",
        "26.3" to "31.16.0.87",
        "26.2" to "30.47.0.239",
        "26.1.2" to "29.47.0.111",
        "1.21.11" to "27.53.0.109",
        "1.21.1" to "19.69.0.457",
        "1.20.1" to "15.74.0.227"
    )
    if (compatibilityModule && minecraftVersion != null && (name == "fabric" || name == "neoforge" || name == "forge")) {
        afterEvaluate {
            val jeiVersion = jeiVersions[minecraftVersion]
            jeiVersion?.let { resolvedJeiVersion ->
                val jeiGame = if (minecraftVersion == "26.4") "26.4.1" else minecraftVersion
                val jeiLoader = when (name) {
                    "forge" -> "forge"
                    "neoforge" -> "neoforge"
                    else -> "fabric"
                }
                val apiConfiguration = if (name == "fabric" && !minecraftVersion.startsWith("26.") && configurations.findByName("modCompileOnly") != null) {
                    "modCompileOnly"
                } else {
                    "compileOnly"
                }
                // The full jar contains the sidebar controllers and bundles mezz_config.
                dependencies.add(apiConfiguration, "mezz.jei:jei-$jeiGame-$jeiLoader:$resolvedJeiVersion@jar")
                if (!includeJeiRuntime.get()) {
                    return@let
                }
                if (name == "forge" && minecraftVersion == "1.20.1") {
                    @Suppress("UNCHECKED_CAST")
                    val mappingsType = Class.forName("net.neoforged.moddevgradle.legacyforge.internal.MinecraftMappings") as Class<Named>
                    val mappingsAttribute = Attribute.of("net.neoforged.moddevgradle.legacy.minecraft_mappings.v2", mappingsType)
                    val namedMappings = objects.named(mappingsType, "named")
                    val jeiForgeRuntimeNamed = configurations.maybeCreate("jeiForgeRuntimeNamed").apply {
                        isCanBeConsumed = false
                        isCanBeResolved = true
                        attributes {
                            attribute(mappingsAttribute, namedMappings)
                            attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ArtifactTypeDefinition.JAR_TYPE)
                            attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage::class.java, Usage.JAVA_RUNTIME))
                        }
                    }
                    dependencies.add(jeiForgeRuntimeNamed.name, "mezz.jei:jei-$jeiGame-$jeiLoader:$resolvedJeiVersion")
                    tasks.named<JavaExec>("runClient") {
                        classpath += files(jeiForgeRuntimeNamed)
                    }
                } else {
                    val runtimeConfiguration = if (name == "fabric" && !minecraftVersion.startsWith("26.") && configurations.findByName("modRuntimeOnly") != null) {
                        "modRuntimeOnly"
                    } else {
                        "runtimeOnly"
                    }
                    dependencies.add(runtimeConfiguration, "mezz.jei:jei-$jeiGame-$jeiLoader:$resolvedJeiVersion")
                }
            }
        }
    }

    val reiVersions = mapOf(
        "26.4" to "26.4.827",
        "26.3" to "26.3.824",
        "26.2" to "26.2.820",
        "26.1.2" to "26.1.819",
        "1.21.11" to "21.11.816",
        "1.21.1" to "16.0.799",
        "1.20.1" to "12.1.785"
    )
    val reiBasicMathVersions = mapOf(
        "26.4" to "0.6.1",
        "26.3" to "0.6.1",
        "26.2" to "0.6.1",
        "26.1.2" to "0.6.1",
        "1.21.11" to "0.6.1",
        "1.21.1" to "0.6.1",
        "1.20.1" to "0.6.1"
    )
    val reiClothConfigVersions = mapOf(
        "26.4" to "26.4.173",
        "26.3" to "26.3.159",
        "26.2" to "26.2.155",
        "26.1.2" to "26.1.154",
        "1.21.11" to "21.11.151",
        "1.21.1" to "15.0.130",
        "1.20.1" to "11.0.99"
    )
    val reiArchitecturyVersions = mapOf(
        "26.4" to "23.2.3",
        "26.3" to "22.0.5",
        "26.2" to "21.0.2",
        "26.1.2" to "20.0.6",
        "1.21.11" to "19.0.1",
        "1.21.1" to "13.0.6",
        "1.20.1" to "9.0.7"
    )
    if (compatibilityModule && minecraftVersion != null && (name == "fabric" || name == "neoforge" || name == "forge")) {
        afterEvaluate {
            reiVersions[minecraftVersion]?.let { reiVersion ->
                val reiLoader = name
                if (reiLoader != "fabric") {
                    // REI's Forge and NeoForge APIs retain Fabric @Environment annotations.
                    // javac needs their enum type, but the loader is never a runtime dependency.
                    repositories.maven {
                        url = uri("https://maven.fabricmc.net/")
                        content { includeModule("net.fabricmc", "fabric-loader") }
                    }
                    dependencies.add("compileOnly", "net.fabricmc:fabric-loader:0.16.10") {
                        isTransitive = false
                    }
                }
                val apiConfiguration = if (name == "fabric" && !minecraftVersion.startsWith("26.") && configurations.findByName("modCompileOnly") != null) {
                    "modCompileOnly"
                } else {
                    "compileOnly"
                }
                // REI's favorites panel and craftable filter live in the implementation artifact.
                dependencies.add(apiConfiguration, "me.shedaniel:RoughlyEnoughItems-$reiLoader:$reiVersion@jar")
                reiBasicMathVersions[minecraftVersion]?.let { basicMathVersion ->
                    dependencies.add(apiConfiguration, "me.shedaniel.cloth:basic-math:$basicMathVersion")
                }
                reiClothConfigVersions[minecraftVersion]?.let { clothConfigVersion ->
                    dependencies.add(apiConfiguration, "me.shedaniel.cloth:cloth-config-$reiLoader:$clothConfigVersion")
                }
                reiArchitecturyVersions[minecraftVersion]?.let { architecturyVersion ->
                    dependencies.add(apiConfiguration, "dev.architectury:architectury-$reiLoader:$architecturyVersion")
                }
                if (includeReiRuntime.get()) {
                    val runtimeConfiguration = if (name == "fabric" && !minecraftVersion.startsWith("26.") && configurations.findByName("modRuntimeOnly") != null) {
                        "modRuntimeOnly"
                    } else {
                        "runtimeOnly"
                    }
                    dependencies.add(runtimeConfiguration, "me.shedaniel:RoughlyEnoughItems-$reiLoader:$reiVersion")
                }
            }
        }
    }

    val emiVersions = mapOf(
        "1.20.1" to "1.1.24+1.20.1",
        "1.21.1" to "1.1.24+1.21.1"
    )
    if (compatibilityModule && minecraftVersion != null && name in setOf("fabric", "forge", "neoforge")) {
        afterEvaluate {
            emiVersions[minecraftVersion]?.let { emiVersion ->
                val apiConfiguration = if (name == "fabric" && configurations.findByName("modCompileOnly") != null) {
                    "modCompileOnly"
                } else {
                    "compileOnly"
                }
                // The desktop hosts EMI's actual recipe action widgets and material tree.
                dependencies.add(apiConfiguration, "dev.emi:emi-$name:$emiVersion")
                if (includeEmiRuntime.get()) {
                    if (name == "forge") {
                        @Suppress("UNCHECKED_CAST")
                        val mappingsType = Class.forName("net.neoforged.moddevgradle.legacyforge.internal.MinecraftMappings") as Class<Named>
                        val mappingsAttribute = Attribute.of("net.neoforged.moddevgradle.legacy.minecraft_mappings.v2", mappingsType)
                        val emiForgeRuntimeNamed = configurations.maybeCreate("emiForgeRuntimeNamed").apply {
                            isCanBeConsumed = false
                            isCanBeResolved = true
                            attributes {
                                attribute(mappingsAttribute, objects.named(mappingsType, "named"))
                                attribute(ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE, ArtifactTypeDefinition.JAR_TYPE)
                                attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage::class.java, Usage.JAVA_RUNTIME))
                            }
                        }
                        dependencies.add(emiForgeRuntimeNamed.name, "dev.emi:emi-forge:$emiVersion")
                        tasks.named<JavaExec>("runClient") { classpath += files(emiForgeRuntimeNamed) }
                    } else {
                        val runtimeConfiguration = if (configurations.findByName("modRuntimeOnly") != null) "modRuntimeOnly" else "runtimeOnly"
                        dependencies.add(runtimeConfiguration, "dev.emi:emi-$name:$emiVersion")
                    }
                }
            }
        }
    }

    if (minecraftVersion != null && (name == "forge" || name == "neoforge")) {
        val loaderName = name
        afterEvaluate {
            extensions.findByType(SourceSetContainer::class.java)?.named("main") {
                if (compatibilityModule) {
                    java.srcDir(rootProject.file("compatibility/versions/$minecraftVersion/fabric/src/main/java"))
                    java.exclude("**/SaltsInventoryCompatibilityFabric.java", "**/SaltsInventoryCompatibilityFabricClient.java", "**/compat/trinkets/**",
                        "**/compat/CorgiNotice.java", "**/compat/nativewindows/fabric/**",
                        "**/compat/accessories/fabric/**", "**/compat/aether/fabric/**", "**/compat/techreborn/**",
                        "**/compat/measurements/fabric/**", "**/compat/modernindustrialization/fabric/**",
                        "**/compat/rei/SaltsReiClientPlugin.java", "**/compat/emi/SaltsEmiClientPlugin.java")
                    if (minecraftVersion in setOf("1.20.1", "1.21.1", "26.1.2")) {
                        java.exclude("**/compat/alloyforgery/mixin/**", "**/compat/seasonsextras/mixin/**",
                            "**/compat/farmersdelight/mixin/**")
                    }
                } else if (coreModule) addLoaderSourceDirs(minecraftVersion, loaderName)
            }
        }
    }

    if (coreModule && minecraftVersion != null && (name == "fabric" || name == "forge" || name == "neoforge") && includeFunctionalTests.get()) {
        afterEvaluate {
            extensions.findByType(SourceSetContainer::class.java)?.named("main") {
                addFunctionalTestSourceDir()
            }
        }
    }
}

gradle.projectsEvaluated {
    val exampleCompiles = subprojects
        .filter { !it.path.startsWith(":compatibility:") && !it.path.startsWith(":controlify:") && it.parent?.name != null && it.name in setOf("fabric", "forge", "neoforge") }
        .map { loaderProject ->
            val gameVersion = loaderProject.parent!!.name
            val legacyInput = gameVersion in setOf("1.20.1", "1.21.1")
            val legacyGraphics = legacyInput || gameVersion == "1.21.11"
            val generated = loaderProject.layout.buildDirectory.dir("generated/api-examples")
            val prepare = loaderProject.tasks.register<Sync>("prepareApiExamples") {
                inputs.property("legacyEventPackage", "com.salts_inventory_update.api.client.input")
                from(rootProject.file("api-examples/ui/src/main/java"))
                from(rootProject.file("api-examples/hud/src/main/java"))
                into(generated)
                filter { line: String ->
                    var adapted = line
                    if (legacyInput) adapted = adapted.replace("Identifier", "ResourceLocation")
                    if (gameVersion == "1.20.1") adapted = adapted.replace("ResourceLocation.parse(", "ResourceLocation.tryParse(")
                    if (legacyGraphics) adapted = adapted.replace(".extractRenderState(", ".render(")
                    if (legacyInput) {
                        adapted = adapted.replace("net.minecraft.client.input.", "com.salts_inventory_update.api.client.input.")
                            .replace("edit.mouseClicked(event, doubleClick)", "edit.mouseClicked(event.x(), event.y(), event.button())")
                            .replace("edit.mouseDragged(event, dx, dy)", "edit.mouseDragged(event.x(), event.y(), event.button(), dx, dy)")
                            .replace("edit.keyPressed(event)", "edit.keyPressed(event.key(), event.scancode(), event.modifiers())")
                            .replace("edit.charTyped(event)", "edit.charTyped(event.codepoint(), event.modifiers())")
                            .replace("tag.getStringOr(\"query\", \"\")", "tag.getString(\"query\")")
                            .replace("recipe.placementInfo().ingredients()", "recipe.getIngredients()")
                            .replace("ingredients.get(0).items().map(Holder::value).map(Item::getDefaultInstance)", "java.util.Arrays.stream(ingredients.get(0).getItems()).map(ItemStack::copy)")
                    }
                    if (gameVersion !in setOf("26.3", "26.4")) adapted = adapted.replace("InputConstants.MOUSE_BUTTON_LEFT", "0")
                    adapted
                }
            }
            loaderProject.tasks.register<JavaCompile>("compileApiExamples") {
                group = "verification"
                description = "Compiles the external UI integration examples against this loader's actual API and Minecraft classes."
                dependsOn(prepare, loaderProject.tasks.named("classes"))
                source(generated)
                val main = loaderProject.extensions.getByType<SourceSetContainer>().named("main").get()
                classpath = main.compileClasspath + files(loaderProject.tasks.named<Jar>("publicApiJar").flatMap { it.archiveFile })
                destinationDirectory.set(loaderProject.layout.buildDirectory.dir("classes/api-examples"))
                javaCompiler.set(loaderProject.tasks.named<JavaCompile>("compileJava").flatMap { it.javaCompiler })
                options.encoding = "UTF-8"
            }
        }
    tasks.register("verifyApiExamples") {
        group = "verification"
        description = "Compiles machine, terminal and client-only integrations on all supported targets."
        dependsOn(exampleCompiles)
    }

    val companionDemoProject = project(":26.3:neoforge")
    val companionDemoClasses = companionDemoProject.layout.buildDirectory.dir("classes/companion-demo")
    val compileCompanionDemo = companionDemoProject.tasks.register<JavaCompile>("compileCompanionDemo") {
        group = "verification"
        description = "Compiles the standalone optional companion consumer without bundling Salt."
        dependsOn(companionDemoProject.tasks.named("compileApiExamples"))
        source(rootProject.file("api-examples/companion-demo/src/main/java"))
        val main = companionDemoProject.extensions.getByType<SourceSetContainer>().named("main").get()
        classpath = main.compileClasspath + files(companionDemoProject.tasks.named<Jar>("publicApiJar").flatMap { it.archiveFile }) +
            files(companionDemoProject.layout.buildDirectory.dir("classes/api-examples"))
        destinationDirectory.set(companionDemoClasses)
        javaCompiler.set(companionDemoProject.tasks.named<JavaCompile>("compileJava").flatMap { it.javaCompiler })
        options.encoding = "UTF-8"
    }
    companionDemoProject.tasks.register<Jar>("companionDemoJar") {
        group = "verification"
        description = "Packages the standalone API7 inventory companion demonstration for NeoForge 26.3."
        dependsOn(compileCompanionDemo)
        archiveFileName.set("companion-example-26.3-NeoForge-api7.jar")
        destinationDirectory.set(rootProject.layout.buildDirectory.dir("api-examples"))
        from(companionDemoClasses)
        from(companionDemoProject.layout.buildDirectory.dir("classes/api-examples")) {
            include("example/companion/**", "example/desktop/OriginalSlotArtwork.class")
        }
        from(rootProject.file("api-examples/companion-demo/src/main/resources"))
    }

    tasks.register("functionalTestCompile") {
        group = "verification"
        description = "Compiles every loader/version with the shared functional test harness. Use -PincludeFunctionalTests=true."
        doFirst {
            if (!includeFunctionalTests.get()) {
                throw GradleException("functionalTestCompile requires -PincludeFunctionalTests=true")
            }
        }
        dependsOn(subprojects
            .filter { !it.path.startsWith(":compatibility:") && !it.path.startsWith(":controlify:") && it.parent?.name != null && (it.name == "fabric" || it.name == "forge" || it.name == "neoforge") }
            .map { it.tasks.named("compileJava") })
    }

    val uploadableLoaderProjects = subprojects
        .filter { !it.path.startsWith(":compatibility:") && !it.path.startsWith(":controlify:") && it.parent?.name != null && it.name in setOf("fabric", "forge", "neoforge") }
    val allProjectBuildTasks = subprojects.mapNotNull { subproject ->
        subproject.tasks.findByName("build")?.let { subproject.tasks.named("build") }
    }
    val loaderAssembleTasks = uploadableLoaderProjects.map { it.tasks.named("assemble") }
    val modVersion = version.toString()

    // Version folders are grouping projects, not Java modules. Give the IDE and
    // CLI exact lifecycle tasks instead of Gradle abbreviating "build" to
    // "buildEnvironment". These aggregate only that version's Core loaders.
    uploadableLoaderProjects.groupBy { it.parent!! }.forEach { (gameProject, loaderProjects) ->
        listOf("assemble", "build").forEach { lifecycle ->
            val aggregate = gameProject.tasks.findByName(lifecycle)?.let { gameProject.tasks.named(lifecycle) }
                ?: gameProject.tasks.register(lifecycle)
            aggregate.configure {
                group = "build"
                description = "${if (lifecycle == "build") "Builds and checks" else "Assembles"} Core for Minecraft ${gameProject.name} on its supported loaders."
                dependsOn(loaderProjects.map { it.tasks.named(lifecycle) })
            }
        }
    }

    val collectModJars = tasks.register<Sync>("collectModJars") {
        group = "build"
        description = "Collects the uploadable mod jars into a clean versioned release directory."
        dependsOn(loaderAssembleTasks)
        mustRunAfter(allProjectBuildTasks)

        into(layout.buildDirectory.dir("release/$modVersion"))
        duplicatesStrategy = DuplicatesStrategy.FAIL

        uploadableLoaderProjects.forEach { loaderProject ->
            from(loaderProject.layout.buildDirectory.dir("libs")) {
                include("*-${loaderProject.version}.jar")
            }
        }

        doLast {
            logger.lifecycle("Collected uploadable mod jars in ${destinationDir}")
        }
    }

    val sourceFeatureParity = tasks.register<Exec>("sourceFeatureParity") {
        group = "verification"
        description = "Runs the cross-version and cross-loader source parity contract."
        val shell = if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "powershell" else "pwsh"
        commandLine(
            shell,
            "-NoProfile",
            "-ExecutionPolicy",
            "Bypass",
            "-File",
            rootProject.file("functional-tests/scripts/Test-SourceFeatureParity.ps1").absolutePath,
            "-RepoRoot",
            rootProject.projectDir.absolutePath
        )
    }

    val verifyNonFabricModJars = tasks.register("verifyNonFabricModJars") {
        group = "verification"
        description = "Fails if Forge or NeoForge upload jars contain Fabric packages or Fabric entrypoint classes."
        val nonFabricProjects = uploadableLoaderProjects.filter { it.name == "forge" || it.name == "neoforge" }
        dependsOn(nonFabricProjects.map { it.tasks.named("assemble") })

        doLast {
            val forbiddenEntries = listOf("fabric.mod.json")
            val forbiddenNameFragments = listOf(
                "SaltsInventoryUpdateFabric.class",
                "SaltsInventoryUpdateFabricClient.class"
            )
            nonFabricProjects.forEach { loaderProject ->
                val jars = loaderProject.layout.buildDirectory.dir("libs").get().asFileTree
                    .matching {
                        include("*-${loaderProject.version}.jar")
                        exclude("*-sources.jar")
                    }
                    .files
                jars.forEach { jarFile ->
                    ZipFile(jarFile).use { zip ->
                        val forbidden = zip.entries().asSequence()
                            .map { it.name }
                            .filter { entry ->
                                entry.startsWith("net/fabricmc/") ||
                                    entry in forbiddenEntries ||
                                    forbiddenNameFragments.any(entry::contains)
                            }
                            .toList()
                        if (forbidden.isNotEmpty()) {
                            throw GradleException(
                                "Non-Fabric jar ${jarFile.name} contains forbidden Fabric entries: " +
                                    forbidden.take(20).joinToString(", ")
                            )
                        }
                    }
                }
            }
        }
    }

    val verifyReleaseBundle = tasks.register("verifyReleaseBundle") {
        group = "verification"
        description = "Verifies release count, metadata, resources, loader isolation, and package hygiene."
        dependsOn(collectModJars)
        dependsOn(verifyNonFabricModJars)

        doLast {
            val releaseDirectory = collectModJars.get().destinationDir
            val jars = releaseDirectory.listFiles { file ->
                file.isFile && file.extension.equals("jar", ignoreCase = true)
            }?.sortedBy { it.name } ?: emptyList()
            if (jars.size != uploadableLoaderProjects.size) {
                throw GradleException("Expected exactly ${uploadableLoaderProjects.size} release jars in $releaseDirectory, found ${jars.size}")
            }

            val expectedLoaders = mapOf(
                "1.20.1" to mapOf("fabric" to null, "forge" to "[47.4.0,48)"),
                "1.21.1" to mapOf("fabric" to null, "neoforge" to "[21.1.229,21.2)"),
                "1.21.11" to mapOf("fabric" to null, "neoforge" to "[21.11.42,21.12)"),
                "26.1.2" to mapOf("fabric" to null, "neoforge" to "[26.1.2.59-beta,26.1.3)"),
                "26.2" to mapOf("fabric" to null, "neoforge" to "[26.2.0.90,26.3)"),
                "26.4" to mapOf("fabric" to null, "neoforge" to "[26.4.0.34-beta,26.4.2)"),
                "26.3" to mapOf("fabric" to null, "neoforge" to "[26.3.0.22-beta,26.4)")
            )
            val languageLoaderRanges = mapOf(
                "1.20.1" to "[47,48)",
                "1.21.1" to "[4.0.34,5)",
                "1.21.11" to "[10,11)",
                "26.1.2" to "[11,12)",
                "26.2" to "[11,12)",
                "26.4" to "[13,14)",
                "26.3" to "[12,13)"
            )
            val packFormats = mapOf(
                "1.20.1" to 15,
                "1.21.1" to 34,
                "1.21.11" to 75,
                "26.1.2" to 84,
                "26.2" to 88,
                "26.4" to 104,
                "26.3" to 97
            )
            val boundedPackFormatVersions = setOf("1.21.11", "26.1.2", "26.2", "26.3", "26.4")
            val fabricLoaderMinimums = mapOf(
                "1.20.1" to "0.16.10",
                "1.21.1" to "0.16.10",
                "1.21.11" to "0.19.2",
                "26.1.2" to "0.19.2",
                "26.2" to "0.19.3",
                "26.4" to "0.20.1",
                "26.3" to "0.19.5"
            )
            val javaRequirements = mapOf(
                "1.20.1" to 17,
                "1.21.1" to 21,
                "1.21.11" to 21,
                "26.1.2" to 25,
                "26.2" to 25,
                "26.4" to 25,
                "26.3" to 25
            )
            val javaMajors = mapOf(
                "1.20.1" to 61,
                "1.21.1" to 65,
                "1.21.11" to 65,
                "26.1.2" to 69,
                "26.2" to 69,
                "26.4" to 69,
                "26.3" to 69
            )
            val mixinCompatibility = mapOf(
                "1.20.1" to "JAVA_17",
                "1.21.1" to "JAVA_21",
                "1.21.11" to "JAVA_21",
                "26.1.2" to "JAVA_25",
                "26.2" to "JAVA_25",
                "26.4" to "JAVA_25",
                "26.3" to "JAVA_25"
            )

            expectedLoaders.forEach { (minecraftVersion, loaders) ->
                val targetModVersion = coreVersionFor(minecraftVersion)
                loaders.forEach { (loader, loaderRange) ->
                    val matches = jars.filter { jar ->
                        val name = jar.name.lowercase()
                        name.contains("-$minecraftVersion-") &&
                            name.contains("-${loader.lowercase()}-") &&
                            name.endsWith("-$targetModVersion.jar")
                    }
                    if (matches.size != 1) {
                        throw GradleException(
                            "Expected one $minecraftVersion $loader $targetModVersion jar, found ${matches.map { it.name }}"
                        )
                    }

                    val jarFile = matches.single()
                    ZipFile(jarFile).use { zip ->
                        val entries = zip.entries().asSequence().map { it.name }.toSet()
                        val synthesizedPackMetadata = minecraftVersion == "1.21.11" && loader == "neoforge"
                        val forbidden = entries.filter { entry ->
                            entry.endsWith(".pdn", ignoreCase = true) ||
                                entry.startsWith("org/jspecify/") ||
                                entry.contains("/functionaltest/") ||
                                entry.contains("FunctionalTestHarness") ||
                                entry.startsWith("example/") ||
                                entry.endsWith("/SaltsInventoryDesktopApi.class") ||
                                entry == "com/salts_inventory_update/internal/desktop/DesktopMenuSlots.class" ||
                                entry == "com/salts_inventory_update/client/DesktopMenuFactories.class" ||
                                entry.startsWith("com/salts_inventory_update/client/InternalDesktop")
                        }
                        if (forbidden.isNotEmpty()) {
                            throw GradleException("${jarFile.name} contains forbidden release entries: ${forbidden.take(20)}")
                        }

                        val required = setOf(
                            "assets/salts_inventory_update/textures/gui/creative_buttons.png",
                            "LICENSE-creative-buttons-fabric",
                            "assets/salts_inventory_update/icon.png",
                            "LICENSE_salts_inventory_update",
                            "pack.mcmeta",
                            "salts_inventory_update.mixins.json",
                            "com/salts_inventory_update/api/integration/DesktopIntegration.class",
                            "com/salts_inventory_update/api/integration/DesktopIntegrationContext.class",
                            "com/salts_inventory_update/api/integration/DesktopDiagnostics.class",
                            "com/salts_inventory_update/integration/DesktopIntegrationBootstrap.class",
                            "com/salts_inventory_update/api/client/desktop/DesktopClientApi.class",
                            "com/salts_inventory_update/api/client/desktop/DesktopWindowPresentation.class",
                            "com/salts_inventory_update/api/client/desktop/DesktopWindowHandle.class",
                            "com/salts_inventory_update/api/client/desktop/DesktopMenuFactories.class",
                            "com/salts_inventory_update/api/server/desktop/DesktopServerApi.class",
                            "com/salts_inventory_update/api/desktop/DesktopMenuBindings.class"
                        )
                        val missing = (if (synthesizedPackMetadata) required - "pack.mcmeta" else required) - entries
                        if (missing.isNotEmpty()) {
                            throw GradleException("${jarFile.name} is missing required entries: $missing")
                        }
                        // Core owns global redundant-sort input interoperability
                        // even without the optional UI Compatibility module.
                        // Its optional, compile-only Charm hook is not a window
                        // provider. Keep every other compatibility entry forbidden.
                        val coreSortInterop = setOf(
                            "com/salts_inventory_update/mixin/client/compat/",
                            "com/salts_inventory_update/mixin/client/compat/CharmInventoryTidyingMixin.class"
                        )
                        if (entries.any { (it.contains("/compat/") && it !in coreSortInterop) || it.contains("sophisticated.mixins") }) {
                            throw GradleException("${jarFile.name} contains compatibility implementation")
                        }

                        fun textEntry(name: String): String {
                            val entry = zip.getEntry(name)
                                ?: throw GradleException("${jarFile.name} is missing $name")
                            return zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() }
                        }

                        if (synthesizedPackMetadata && "pack.mcmeta" in entries) {
                            throw GradleException("${jarFile.name} must use NeoForge's per-type synthesized pack metadata")
                        }
                        val pack = if (synthesizedPackMetadata) "" else textEntry("pack.mcmeta")
                        if (!synthesizedPackMetadata && !pack.contains("\"pack_format\": ${packFormats.getValue(minecraftVersion)}")) {
                            throw GradleException("${jarFile.name} has the wrong pack format for $minecraftVersion")
                        }
                        if (!synthesizedPackMetadata && minecraftVersion in boundedPackFormatVersions) {
                            val expectedPackFormat = packFormats.getValue(minecraftVersion)
                            if (pack.contains("\"supported_formats\"")) {
                                throw GradleException("${jarFile.name} uses deprecated supported_formats with modern pack bounds")
                            }
                            if (!pack.contains("\"min_format\": $expectedPackFormat") ||
                                !pack.contains("\"max_format\": $expectedPackFormat")) {
                                throw GradleException("${jarFile.name} has incorrect pack format bounds for $minecraftVersion")
                            }
                        }

                        val mixin = textEntry("salts_inventory_update.mixins.json")
                        if (!mixin.contains("\"compatibilityLevel\": \"${mixinCompatibility.getValue(minecraftVersion)}\"")) {
                            throw GradleException("${jarFile.name} has a Mixin compatibility level inconsistent with its Java target")
                        }
                        val classEntry = zip.getEntry("com/salts_inventory_update/SaltsInventoryUpdate.class")
                            ?: throw GradleException("${jarFile.name} is missing its main mod class")
                        val classHeader = zip.getInputStream(classEntry).use { it.readNBytes(8) }
                        if (classHeader.size != 8) {
                            throw GradleException("${jarFile.name} has a truncated main mod class")
                        }
                        val classMajor = ((classHeader[6].toInt() and 0xFF) * 256) +
                            (classHeader[7].toInt() and 0xFF)
                        if (classMajor != javaMajors.getValue(minecraftVersion)) {
                            throw GradleException(
                                "${jarFile.name} class major $classMajor does not match Minecraft $minecraftVersion"
                            )
                        }

                        val metadataName = when (loader) {
                            "fabric" -> "fabric.mod.json"
                            "forge" -> "META-INF/mods.toml"
                            else -> "META-INF/neoforge.mods.toml"
                        }
                        val metadata = textEntry(metadataName)
                        val expandedFiles = listOf(metadataName to metadata, "pack.mcmeta" to pack)
                        expandedFiles.forEach { (name, contents) ->
                            if (contents.contains("${'$'}{")) {
                                throw GradleException("${jarFile.name} contains an unexpanded placeholder in $name")
                            }
                        }
                        if (loader == "fabric") {
                            if (!metadata.contains("\"id\": \"salts_inventory_update\"") ||
                                !metadata.contains("\"version\": \"$targetModVersion\"") ||
                                !metadata.contains("\"license\": \"MIT\"")) {
                                throw GradleException("${jarFile.name} has incorrect Fabric identity, version, or license metadata")
                            }
                            val minecraftRequirement = if (minecraftVersion == "26.4") ">=26.4 <=26.4.1" else minecraftVersion
                            if (!metadata.contains("\"minecraft\": \"$minecraftRequirement\"")) {
                                throw GradleException("${jarFile.name} does not target exactly Minecraft $minecraftVersion")
                            }
                            val fabricLoaderMinimum = fabricLoaderMinimums.getValue(minecraftVersion)
                            if (!metadata.contains("\"fabricloader\": \">=$fabricLoaderMinimum\"")) {
                                throw GradleException("${jarFile.name} has the wrong Fabric Loader requirement")
                            }
                            val javaRequirement = javaRequirements.getValue(minecraftVersion)
                            if (!metadata.contains("\"java\": \">=$javaRequirement\"")) {
                                throw GradleException("${jarFile.name} has the wrong Java runtime requirement")
                            }
                            if ("META-INF/mods.toml" in entries || "META-INF/neoforge.mods.toml" in entries) {
                                throw GradleException("${jarFile.name} contains non-Fabric loader metadata")
                            }
                            if (!metadata.contains("SaltsInventoryUpdateFabric") ||
                                !metadata.contains("SaltsInventoryUpdateFabricClient")) {
                                throw GradleException("${jarFile.name} is missing Fabric entrypoints")
                            }
                        } else {
                            if ("fabric.mod.json" in entries) {
                                throw GradleException("${jarFile.name} contains Fabric metadata")
                            }
                            if (!metadata.contains("modId = \"salts_inventory_update\"") ||
                                !metadata.contains("version = \"$targetModVersion\"") ||
                                !metadata.contains("license = \"MIT\"")) {
                                throw GradleException("${jarFile.name} has incorrect $loader identity, version, or license metadata")
                            }
                            fun dependencyBlock(dependencyModId: String): String? {
                                val blocks = Regex(
                                    """(?ms)^\[\[dependencies\.salts_inventory_update]]\s*\R.*?(?=^\[\[|\z)"""
                                ).findAll(metadata).map { it.value }
                                val modIdLine = "modId = \"$dependencyModId\""
                                return blocks.singleOrNull { block ->
                                    block.lineSequence().any { line -> line.trim() == modIdLine }
                                }
                            }

                            val minecraftDependency = dependencyBlock("minecraft")
                                ?: throw GradleException("${jarFile.name} is missing its structured Minecraft dependency")
                            val minecraftRange = if (minecraftVersion == "26.4") "[26.4,26.4.1]" else "[$minecraftVersion]"
                            if (!minecraftDependency.contains("versionRange = \"$minecraftRange\"")) {
                                throw GradleException("${jarFile.name} does not use an exact Minecraft dependency range")
                            }
                            val languageLoaderRange = languageLoaderRanges.getValue(minecraftVersion)
                            if (!metadata.contains("loaderVersion = \"$languageLoaderRange\"")) {
                                throw GradleException("${jarFile.name} has the wrong javafml language-loader range")
                            }
                            if (loaderRange != null) {
                                val loaderDependency = dependencyBlock(loader)
                                    ?: throw GradleException("${jarFile.name} is missing its structured $loader dependency")
                                if (!loaderDependency.contains("versionRange = \"$loaderRange\"")) {
                                    throw GradleException("${jarFile.name} has the wrong $loader dependency range")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val writeReleaseChecksums = tasks.register("writeReleaseChecksums") {
        group = "build"
        description = "Writes SHA-256 checksums for the verified release jars."
        dependsOn(verifyReleaseBundle)

        doLast {
            val releaseDirectory = collectModJars.get().destinationDir
            val digest = MessageDigest.getInstance("SHA-256")
            val lines = releaseDirectory.listFiles { file -> file.extension.equals("jar", ignoreCase = true) }
                ?.sortedBy { it.name }
                ?.map { jar ->
                    digest.reset()
                    val hash = digest.digest(jar.readBytes()).joinToString("") { byte -> "%02x".format(byte) }
                    "$hash  ${jar.name}"
                }
                ?: emptyList()
            releaseDirectory.resolve("SHA256SUMS.txt").writeText(lines.joinToString(System.lineSeparator(), postfix = System.lineSeparator()))
        }
    }

    val rootCheck = tasks.findByName("check")?.let { tasks.named("check") } ?: tasks.register("check") {
        group = "verification"
        description = "Runs root source-parity and release verification checks."
    }
    rootCheck.configure {
        dependsOn(sharedTextureSources)
        dependsOn(sourceFeatureParity)
        dependsOn(verifyReleaseBundle)
        dependsOn("verifyApiExamples")
    }

    val rootBuild = tasks.findByName("build")?.let { tasks.named("build") } ?: tasks.register("build") {
        group = "build"
        description = "Assembles and tests every project, then collects uploadable mod jars."
    }
    rootBuild.configure {
        dependsOn(sharedTextureSources)
        dependsOn(allProjectBuildTasks)
        dependsOn(sourceFeatureParity)
        dependsOn(writeReleaseChecksums)
        dependsOn("verifyApiExamples")
    }
}

apply(from = "gradle/compatibility.gradle")
apply(from = "gradle/minecraft-26.4.gradle")
apply(from = "gradle/sophisticated-fabric.gradle")
apply(from = "gradle/controlify.gradle")
apply(from = "gradle/native-templates.gradle")
apply(from = "functional-tests/qa-input.gradle")
