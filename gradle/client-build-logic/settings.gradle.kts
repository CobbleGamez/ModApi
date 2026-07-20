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
			from(files("../../WebApi/gradle/core.libs.versions.toml"))
		}
	}
	includeBuild("../../WebApi/gradle/web-build-logic")
}

rootProject.name = "client-build-logic"