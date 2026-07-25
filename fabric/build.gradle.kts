plugins {
	id("conventions")
	id("formatting")
	id("cgz-convention")
	
    id("com.gradleup.shadow")
    id("dev.architectury.loom")
    id("architectury-plugin")
}

version = cgz.versions.version.get()

architectury {
    platformSetupLoomIde()
    fabric()
}

loom {
    enableTransitiveAccessWideners.set(true)
    silentMojangMappingsLicense()

    mixin {
        defaultRefmapName.set("mixins.${project.name}.refmap.json")
    }
}
val shadowCommon: Configuration = configurations.maybeCreate("shadowCommon")

dependencies {
	minecraft(cgz.minecraft)
	mappings(loom.officialMojangMappings())

	modImplementation(cgz.fabric)
	modApi(cgz.fabric.api)

	implementation(project(":common", configuration = "namedElements"))
	"developmentFabric"(project(":common", configuration = "namedElements"))
	shadowCommon(project(":common", configuration = "transformProductionFabric"))

	modImplementation(cgz.bundles.fabric) {
		isTransitive = false
	}
	modCompileOnly(cgz.bundles.fabric.compileOnly) {
		isTransitive = false
	}
	modRuntimeOnly(cgz.bundles.fabric.runtimeOnly) {
		isTransitive = false
	}
}

tasks {
    processResources {
        inputs.property("version", project.version)

        filesMatching("fabric.mod.json") {
            expand(project.properties)
        }
    }

    jar {
		archiveBaseName.set("${rootProject.property("modId")}-fabric")
		archiveVersion.set(project.version.toString())
        archiveClassifier.set("dev-slim")
    }

    shadowJar {
        archiveClassifier.set("dev-shadow")
		archiveBaseName.set("${rootProject.property("modId")}-fabric")
		archiveVersion.set(project.version.toString())
        configurations = listOf(shadowCommon)
    }

    remapJar {
        dependsOn(shadowJar)
        inputFile.set(shadowJar.flatMap { it.archiveFile })
		archiveBaseName.set("${rootProject.property("modId")}-fabric")
		archiveVersion.set(project.version.toString())
        archiveVersion.set("${rootProject.version}")
    }
}
