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
    neoForge()
}

loom {
    enableTransitiveAccessWideners.set(true)
    silentMojangMappingsLicense()
}

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/groups/public/")
    maven("https://thedarkcolour.github.io/KotlinForForge/")
    maven("https://maven.neoforged.net/releases/")
}

val shadowBundle: Configuration by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

dependencies {
	minecraft(client.minecraft)
	mappings(loom.officialMojangMappings())

	neoForge(client.neoforge)

	forgeRuntimeLibrary(client.neo.kotlin) {
		exclude("net.neoforged.fancymodloader", "loader")
	}

	implementation(project(":common", configuration = "namedElements"))
	"developmentNeoForge"(project(":common", configuration = "namedElements"))
	shadowBundle(project(":common", configuration = "transformProductionFabric"))

	modImplementation(client.bundles.neoforge) {
		isTransitive = false
	}
	modCompileOnly(client.bundles.neoforge.compileOnly) {
		isTransitive = false
	}
	modRuntimeOnly(client.bundles.neoforge.runtimeOnly) {
		isTransitive = false
	}
}

tasks {
    processResources {
        inputs.property("version", project.version)

        filesMatching("META-INF/neoforge.mods.toml") {
            expand(project.properties)
        }
    }

    jar {
		archiveBaseName.set("${rootProject.property("modId")}-neoforge")
		archiveVersion.set(project.version.toString())
        archiveClassifier.set("dev-slim")
    }

    shadowJar {
        exclude("fabric.mod.json")
        archiveClassifier.set("dev-shadow")
		archiveBaseName.set("${rootProject.property("modId")}-neoforge")
		archiveVersion.set(project.version.toString())
        configurations = listOf(shadowBundle)
    }

    remapJar {
        dependsOn(shadowJar)
        inputFile.set(shadowJar.flatMap { it.archiveFile })
		archiveBaseName.set("${rootProject.property("modId")}-neoforge")
		archiveVersion.set(project.version.toString())
        archiveVersion.set("${rootProject.version}")
    }
}
