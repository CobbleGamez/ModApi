dependencyResolutionManagement {
	versionCatalogs {
		create("client") {
			from(files("gradle/client.libs.versions.toml"))
		}
		create("core") {
			from(files("../Core/gradle/core.libs.versions.toml"))
		}
	}
}
pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.architectury.dev/")
        maven("https://maven.neoforged.net/releases/")
        gradlePluginPortal()
    }
	includeBuild("../Core/gradle/core-build-logic")
	includeBuild("gradle/client-build-logic")
}


plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// This should match the folder name of the project, or else IDEA may complain (see https://youtrack.jetbrains.com/issue/IDEA-317606)
rootProject.name = "CobbleGameZ-ModApi"

includeBuild("../Core") {
	dependencySubstitution {
		substitute(module("com.cobblegamez:core"))
			.using(project(":core"))
	}
}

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
