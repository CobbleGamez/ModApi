dependencyResolutionManagement {
	versionCatalogs {
		create("client") {
			from(files("gradle/client.libs.versions.toml"))
		}
		create("core") {
			from(files("WebApi/gradle/core.libs.versions.toml"))
		}
	}
}

pluginManagement {
	repositories {
		gradlePluginPortal()
		maven {
			name = "Fabric"
			url = uri("https://maven.fabricmc.net/")
			content {
				includeGroupAndSubgroups("net.fabricmc")
				includeGroup("fabric-loom")
			}
		}
		maven {
			name = "Parchment"
			url = uri("https://maven.parchmentmc.org")
			content {
				includeGroupAndSubgroups("org.parchmentmc")
			}
		}
		maven {
			name = "NeoForge"
			url = uri("https://maven.neoforged.net/")
			content {
				includeGroupAndSubgroups("net.neoforged")
				includeGroup("codechicken")
				includeGroup("net.covers1624")
			}
		}
		maven {
			name = "Sponge"
			url = uri("https://repo.spongepowered.org/repository/maven-public/")
			content {
				includeGroupAndSubgroups("org.spongepowered")
			}
		}
		exclusiveContent {
			forRepository {
				maven {
					name = "Modrinth"
					url = uri("https://api.modrinth.com/maven")
				}
			}
			filter {
				includeGroup("maven.modrinth")
			}
		}
	}
	includeBuild("WebApi/gradle/web-build-logic")
	includeBuild("gradle/client-build-logic")
}

plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// This should match the folder name of the project, or else IDEA may complain (see https://youtrack.jetbrains.com/issue/IDEA-317606)
rootProject.name = "CobbleGameZ-ModApi"

listOf(
	"WebApi",
).forEach { includeBuild(it) }

listOf(
	"common",
	"fabric",
	"neoforge"
).forEach { setupProject(it, file(it)) }

fun setupProject(pName: String, pProjectDirectory: File) = setupProject(pName) {
	projectDir = pProjectDirectory
}

inline fun setupProject(pName: String, pBlock: ProjectDescriptor.() -> Unit) {
	include(pName)
	project(":$pName").apply(pBlock)
}
