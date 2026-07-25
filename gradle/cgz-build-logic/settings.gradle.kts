dependencyResolutionManagement {
	@Suppress("UnstableApiUsage")
	repositories {
		gradlePluginPortal()
		mavenCentral()
		maven("https://maven.architectury.dev/")
		maven("https://maven.fabricmc.net/")
		maven("https://maven.minecraftforge.net/")
		maven("https://repo.papermc.io/repository/maven-public/")
	}

	versionCatalogs {
		create("cgz") {
			from(files("../cgz.libs.versions.toml"))
		}
		create("core") {
			from(files("../../Core/gradle/core.libs.versions.toml"))
		}
	}
	includeBuild("../../Core/gradle/core-build-logic") {
		dependencySubstitution {
			substitute(module("com.cobblegamez:core-build-logic"))
				.using(project(":"))
		}
	}
}

rootProject.name = "cgz-build-logic"