plugins {
	id("formatting")
	id("conventions")
	id("client-convention")

	alias(client.plugins.moddevgradle)
}

val modId: String by project
val mcVersion = client.versions.minecraft.asProvider().get()

version = client.versions.version.get()

base {
	archivesName.set("${version}-common-${mcVersion}-${modId}")
}

repositories {
	maven("https://maven.impactdev.net/repository/development/")
	maven("https://maven.blamejared.com/")
	maven {
		name = "Modrinth"
		url = uri("https://api.modrinth.com/maven")
	}
}

dependencies {
	implementation(core.bundles.kotlin)
	compileOnly(client.mixin)
	compileOnly(client.mixinextras.common)
	implementation("com.cobblegamez:core")
	compileOnlyApi(client.jei.api)
	implementation(client.bundles.common) {
		isTransitive = false
	}
	compileOnly(client.bundles.common.integrations.compileOnly) {
		isTransitive = false
	}
	runtimeOnly(client.bundles.common.integrations.runtimeOnly) {
		isTransitive = false
	}
}

neoForge {
	neoFormVersion = client.versions.neoform.get()
	validateAccessTransformers.set(true)
	accessTransformers.files.setFrom("src/main/resources/META-INF/accesstransformer-nf.cfg")

	parchment.minecraftVersion.set(client.versions.parchment.minecraft.get())
	parchment.mappingsVersion.set(client.versions.parchment.asProvider().get())
}