plugins {
	id("conventions")
	id("formatting")
	id("client-convention")
	
    id("com.gradleup.shadow")
    id("dev.architectury.loom")
    id("architectury-plugin")
}

version = client.versions.version.get()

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
	minecraft(client.minecraft)
	mappings(loom.officialMojangMappings())

	modImplementation(client.fabric)
	modApi(client.fabric.api)

	implementation(project(":common", configuration = "namedElements"))
	"developmentFabric"(project(":common", configuration = "namedElements"))
	shadowCommon(project(":common", configuration = "transformProductionFabric"))

	modImplementation(client.bundles.fabric) {
		isTransitive = false
	}
	modCompileOnly(client.bundles.fabric.compileOnly) {
		isTransitive = false
	}
	modRuntimeOnly(client.bundles.fabric.runtimeOnly) {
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
