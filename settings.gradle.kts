pluginManagement {
    repositories {
        maven { url = uri("https://maven.leclowndu93150.dev/releases") }
        maven {
            url = uri("https://nexus.gtnewhorizons.com/repository/releases/")
            content { includeModule("com.gtnewhorizons", "retrofuturagradle") }
        }
        // The Plugin Portal redirects these plugin dependencies to Maven Central.
        // Use its mirror for GitHub runners subject to shared-IP throttling.
        if (System.getenv("GITHUB_ACTIONS") == "true") {
            maven {
                url = uri("https://maven.fabricmc.net/")
                content { includeGroupAndSubgroups("net.fabricmc") }
            }
            maven {
                url = uri("https://maven.minecraftforge.net/")
                content { includeGroupAndSubgroups("net.minecraftforge") }
            }
            maven {
                url = uri("https://maven.neoforged.net/releases")
                content { includeGroupAndSubgroups("net.neoforged") }
            }
            // Include transitive metadata (parent POMs and BOMs) as well.
            maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        }
        gradlePluginPortal()
        mavenCentral()
        maven { url = uri("https://maven.fabricmc.net/") }
        maven { url = uri("https://maven.neoforged.net/releases") }
        maven { url = uri("https://repo.spongepowered.org/repository/maven-public/") }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
    id("dev.prism.settings") version "0.7.1"
}

rootProject.name = "Salt's Inventory Update"

// Prism resolves Fabric API while configuring each Fabric project, even
// for an unrelated Forge game. Only isolate one packaged launch or one
// loader's test task. Aggregate builds and the IDE keep every project.
val requestedGame = providers.gradleProperty("qaMinecraft").orNull
val requestedLoader = providers.gradleProperty("qaLoader").orNull
val launchTask = gradle.startParameter.taskNames.singleOrNull()
val packagedLaunch = providers.gradleProperty("compatibilityQaManifest").isPresent &&
    requestedGame != null && requestedLoader in setOf("forge", "neoforge", "fabric") &&
    launchTask in listOf(":$requestedGame:$requestedLoader:runAtmReference",
                         ":$requestedGame:$requestedLoader:runFullGameplayQa")
val singleTest = Regex(
    """:(?:(?:compatibility|controlify):)?([0-9.]+):(fabric|forge|neoforge):test(?: --tests [A-Za-z0-9_.*]+)?"""
).matchEntire(gradle.startParameter.taskNames.joinToString(" "))
val assemblyTarget = gradle.startParameter.taskNames.map {
    Regex(""":(?:(?:compatibility|controlify):)?([0-9.]+):(fabric|forge|neoforge):(?:assemble|writeControlifyClasspath)""")
        .matchEntire(it)?.groupValues?.drop(1)
}.distinct().singleOrNull()
val fabricGames = when {
    assemblyTarget != null -> if (assemblyTarget[1] == "fabric") setOf(assemblyTarget[0]) else emptySet()
    singleTest != null -> if (singleTest.groupValues[2] == "fabric") setOf(singleTest.groupValues[1]) else emptySet()
    !packagedLaunch -> null
    requestedLoader == "fabric" -> setOf(requireNotNull(requestedGame))
    else -> emptySet<String>()
}
fabricGames?.let { gradle.extra["focusedFabricGames"] = it }
fun includeFabric(game: String) = fabricGames?.contains(game) ?: true

prism {
    sharedCommon("versions/common")

    version("26.1.2") {
        common()
        if (includeFabric("26.1.2")) fabric()
        neoforge()
    }
    version("26.2") {
        common()
        if (includeFabric("26.2")) fabric()
        neoforge()
    }
    version("26.3") {
        common()
        if (includeFabric("26.3")) fabric()
        neoforge()
    }
    version("26.4") {
        common()
        if (includeFabric("26.4")) fabric()
        neoforge()
    }
    version("1.21.11") {
        common()
        if (includeFabric("1.21.11")) fabric()
        neoforge()
    }
    version("1.21.1") {
        common()
        if (includeFabric("1.21.1")) fabric()
        neoforge()
    }
    version("1.20.1") {
        common()
        if (includeFabric("1.20.1")) fabric()
        forge()
    }
    mod("controlify") {
        version("1.20.1") {
            common()
            if (includeFabric("1.20.1")) fabric()
            forge()
        }
        version("1.21.1") {
            common()
            if (includeFabric("1.21.1")) fabric()
            neoforge()
        }
        version("1.21.11") {
            common()
            if (includeFabric("1.21.11")) fabric()
            neoforge()
        }
        version("26.1.2") {
            common()
            if (includeFabric("26.1.2")) fabric()
            neoforge()
        }
        version("26.2") {
            common()
            if (includeFabric("26.2")) fabric()
            neoforge()
        }
        version("26.3") {
            common()
            if (includeFabric("26.3")) fabric()
            neoforge()
        }
        version("26.4") {
            common()
            if (includeFabric("26.4")) fabric()
            neoforge()
        }
    }
    mod("compatibility") {
        version("26.1.2") {
            common()
            if (includeFabric("26.1.2")) fabric()
            neoforge()
        }
        version("26.2") {
            common()
            if (includeFabric("26.2")) fabric()
            neoforge()
        }
        version("26.3") {
            common()
            if (includeFabric("26.3")) fabric()
            neoforge()
        }
        version("26.4") {
            common()
            if (includeFabric("26.4")) fabric()
            neoforge()
        }
        version("1.21.11") {
            common()
            if (includeFabric("1.21.11")) fabric()
            neoforge()
        }
        version("1.21.1") {
            common()
            if (includeFabric("1.21.1")) fabric()
            neoforge()
        }
        version("1.20.1") {
            common()
            if (includeFabric("1.20.1")) fabric()
            forge()
        }
    }

}

// Keep core project paths stable; the optional mod has its own source tree.
for (gameVersion in listOf("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3", "26.4")) {
    project(":compatibility:$gameVersion").projectDir = file("compatibility/versions/$gameVersion")
    for (loader in listOf("common", "fabric", if (gameVersion == "1.20.1") "forge" else "neoforge")) {
        if (loader == "fabric" && !includeFabric(gameVersion)) continue
        project(":compatibility:$gameVersion:$loader").projectDir = file("compatibility/versions/$gameVersion/$loader")
    }
}
project(":compatibility").projectDir = file("compatibility")

project(":controlify").projectDir = file("controlify")
for (gameVersion in listOf("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3", "26.4")) {
    project(":controlify:$gameVersion").projectDir = file("controlify/versions/$gameVersion")
    for (loader in listOf("common", "fabric", if (gameVersion == "1.20.1") "forge" else "neoforge")) {
        if (loader == "fabric" && !includeFabric(gameVersion)) continue
        project(":controlify:$gameVersion:$loader").projectDir = file("controlify/versions/$gameVersion/$loader")
    }
}
include(":controlify:model")
project(":controlify:model").projectDir = file("controlify/model")
