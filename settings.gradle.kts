pluginManagement {
	repositories {
		maven("https://maven.fabricmc.net/")
		maven("https://maven.architectury.dev/")
		maven("https://maven.neoforged.net/releases/")
		gradlePluginPortal()
	}
	includeBuild("../Core/gradle/mod-build-logic")
}

plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
	versionCatalogs {
		create("core") {
			from(files("../Core/gradle/core.libs.versions.toml"))
		}
	}
}

rootProject.name = "CobbleGameZ-ModApi"

includeBuild("../Core")

include("common", "fabric", "neoforge")
