plugins { id("dev.prism") }

group = "siu.qa"
version = "1.0.0"
val game = providers.gradleProperty("game").get()
val loader = providers.gradleProperty("loader").get()

prism {
    metadata {
        modId = "siu_patch_probe"
        name = "SIU patch probe"
        description = "Checks packaged SIU on a clean client."
        license = "MIT"
    }
    sharedCommon { }
    version(game) {
        neoFormVersion = "$game-1"
        if (loader == "fabric") fabric {
            loaderVersion = "0.20.1"
            fabricApi("0.170.1+26.4.1")
        }
        if (loader == "neoforge") neoforge {
            loaderVersion = if (game == "26.4") "26.4.0.34-beta" else "26.4.1.7-beta"
        }
    }
}

gradle.projectsEvaluated {
    val client = project(":$game:$loader")
    client.tasks.named<JavaExec>("runClient").configure {
        workingDir = rootProject.file("game")
        maxHeapSize = "3g"
    }
}
