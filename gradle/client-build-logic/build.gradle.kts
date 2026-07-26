plugins {
	`kotlin-dsl`
}

kotlin {
	jvmToolchain(rootProject.extensions.findByType(VersionCatalogsExtension::class.java)?.find("core")?.get()?.findVersion("java")?.get()?.requiredVersion?.toInt() ?: 21)
}

dependencies {
	implementation(core.kotlinGradlePlugin)
	implementation(client.architecturyLib)
	implementation(core.bundles.formatting)
	implementation("com.cobblegamez:core-build-logic")
}