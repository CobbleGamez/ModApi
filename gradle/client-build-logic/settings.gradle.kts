dependencyResolutionManagement {
	@Suppress("UnstableApiUsage")
	repositories {
		gradlePluginPortal()
		mavenCentral()
	}

	versionCatalogs {
		create("client") {
			from(files("../client.libs.versions.toml"))
		}
		create("core") {
			from(files("../../Core/gradle/core.libs.versions.toml"))
		}
	}
	includeBuild("../../Core/gradle/core-build-logic")
}

rootProject.name = "client-build-logic"