import net.darkhax.curseforgegradle.TaskPublishCurseForge

plugins {
	id("convention")
	alias(client.plugins.minotaur)
	alias(client.plugins.curseforgegradle)
	alias(client.plugins.moddevgradle)
}

val modId: String by project
val mcVersion = client.versions.minecraft.asProvider().get()
val apiVersion = client.versions.version.get()

if (apiVersion.isEmpty()) {
	throw GradleException("client.libs.versions.toml is empty. Please set a valid version in your version catalog.")
}

version = apiVersion

base {
	archivesName.set("${version}-common-${mcVersion}-${modId}")
}

repositories {
	maven(url = "${rootProject.projectDir}/deps")
	maven("https://maven.blamejared.com/")
	maven {
		name = "Modrinth"
		url = uri("https://api.modrinth.com/maven")
	}
}

neoForge {
	neoFormVersion = client.versions.neoform.get()
	validateAccessTransformers.set(true)
	accessTransformers.files.setFrom("src/main/resources/META-INF/accesstransformer-nf.cfg")

	parchment.minecraftVersion.set(client.versions.parchment.minecraft.get())
	parchment.mappingsVersion.set(client.versions.parchment.asProvider().get())
}

dependencies {
	compileOnly(client.mixin)
	compileOnly(client.mixinextras.common)
	compileOnlyApi(client.jei.api)
	implementation("com.cobblegamez:web-api-core")
}

modrinth {
	token.set(System.getenv("MODRINTH") ?: "Invalid/No API Token Found")
	projectId.set("TBA")
	versionNumber.set(version.toString())
	versionName.set("${version}-common-${mcVersion}-${modId}")
	uploadFile.set(tasks.named<Jar>("jar"))
	changelog.set(rootProject.file("changelog.md").readText(Charsets.UTF_8))
	gameVersions.set(listOf(mcVersion))
	versionType.set("release")
	loaders.set(listOf("neoforge", "forge"))
	dependencies {
		required.project("bluelib")
		optional.project("jei")
	}

//debugMode = true
//https://github.com/modrinth/minotaur#available-properties
}

tasks.register<TaskPublishCurseForge>("publishToCurseForge") {
	group = "publishing"
	apiToken = System.getenv("CURSEFORGE") ?: "Invalid/No API Token Found"

	val mainFile = upload(-1, tasks.jar)
	mainFile.displayName = "${version}-common-${mcVersion}-${modId}"
	mainFile.releaseType = "release"
	mainFile.addModLoader("NeoForge", "Fabric", "Forge")
	mainFile.addGameVersion(mcVersion)
	mainFile.addJavaVersion("Java 21")
	mainFile.changelog = rootProject.file("changelog.md").readText(Charsets.UTF_8)

//debugMode = true
//https://github.com/Darkhax/CurseForgeGradle#available-properties
}

publishing {
	publications {
		create<MavenPublication>("bda") {
			from(components["java"])
			artifactId = base.archivesName.get()
		}
	}
}

tasks.named<DefaultTask>("publish").configure {
	finalizedBy("modrinth")
	finalizedBy("publishToCurseForge")
}