import java.util.jar.Manifest

// Forge reads the manifest, not the NeoForge [[mixins]] metadata. Feed the same
// optional integrations to development launches and the packaged client.
val extraMixins = layout.projectDirectory.file("feeding-trough-manifest.mf")
val extraConfigs = extraMixins.asFile.inputStream().use {
    Manifest(it).mainAttributes.getValue("MixinConfigs").split(',')
}
tasks.withType<org.gradle.jvm.tasks.Jar>().matching { it.name == "jar" }.configureEach {
    inputs.file(extraMixins)
    // Merge at archive writing time, after the shared loader tooling sets its configs.
    manifest.from(extraMixins.asFile) {
        eachEntry {
            if (key == "MixinConfigs") value = listOfNotNull(baseValue, mergeValue)
                .flatMap { it.split(',') }.distinct().joinToString(",")
        }
    }
}

afterEvaluate {
    dependencies.add("compileOnly", "maven.modrinth:KDvYkUg3:ZITLFjjf")
    dependencies.add("compileOnly", "maven.modrinth:UsLNxQgK:i99hKWi2") // Cable Tiers
    dependencies.add("compileOnly", "maven.modrinth:kpMfA312:jl1ouh7x") // Universal Grid
    dependencies.add("compileOnly", "maven.modrinth:60kmgb0W:aKncGrVU") // Insert / Export Upgrade
    dependencies.add("compileOnly", "io.github.llamalad7:mixinextras-common:0.5.5")
    dependencies.add("annotationProcessor", "io.github.llamalad7:mixinextras-common:0.5.5")
    dependencies.add("jarJar", "io.github.llamalad7:mixinextras-forge:0.5.5")
    extensions.findByName("mixin")?.let { mixin ->
        val config = mixin.javaClass.getMethod("config", String::class.java)
        extraConfigs.forEach { name -> config.invoke(mixin, name) }
    }
}
