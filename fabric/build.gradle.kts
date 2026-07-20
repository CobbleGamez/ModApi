import net.darkhax.curseforgegradle.TaskPublishCurseForge
import net.fabricmc.loom.task.RemapJarTask

plugins {
	id("convention")

	alias(client.plugins.minotaur)
	alias(client.plugins.curseforgegradle)
	alias(client.plugins.loom)
}

val modId: String by project
val mcVersion = client.versions.minecraft.asProvider().get()
val parchmentMcVersion = client.versions.parchment.minecraft.get()
val parchmentVersion = client.versions.parchment.asProvider().get()
val apiVersion = client.versions.version.get()

if (apiVersion.isEmpty()) {
	throw GradleException("client.libs.versions.toml is empty. Please set a valid version in your version catalog.")
}

version = apiVersion

base {
	archivesName.set("${version}-fabric-${mcVersion}-${modId}")
}

repositories {
	maven {
		name = "ParchmentMC"
		url = uri("https://maven.parchmentmc.org")
	}
	maven(url = "${rootProject.projectDir}/deps")
	maven("https://maven.blamejared.com/")
	maven {
		name = "Modrinth"
		url = uri("https://api.modrinth.com/maven")
	}
}

dependencies {
	minecraft(client.minecraft)
	mappings(loom.layered {
		officialMojangMappings()
		parchment("org.parchmentmc.data:parchment-${parchmentMcVersion}:${parchmentVersion}@zip")
	})
	modImplementation(client.fabric)
	modImplementation(client.fabric.api)
	modCompileOnlyApi(client.jei.api)
	modRuntimeOnly(client.jei.fabric)
}

loom {
	accessWidenerPath.set(file("src/main/resources/${modId}.accesswidener"))

	mixin.defaultRefmapName.set("${modId}.refmap.json")

	runs {
		named("client") {
			configName = "Fabric Client"

			client()
			ideConfigGenerated(true)
			runDir("runs/$name")
			programArg("--username=Dev")
		}

		named("server") {
			configName = "Fabric Server"

			server()
			ideConfigGenerated(true)
			runDir("runs/$name")
		}
	}
}

tasks.withType<JavaCompile>().configureEach {
	source(project(":common").sourceSets.getByName("main").allSource)
}

tasks.named<Jar>("sourcesJar").configure {
	from(project(":common").sourceSets.getByName("main").allSource)
}

tasks.withType<Javadoc>().configureEach {
	source(project(":common").sourceSets.getByName("main").allJava)
}

tasks.withType<ProcessResources>().configureEach {
	from(project(":common").sourceSets.getByName("main").resources)
	exclude("**/accesstransformer-nf.cfg")
}

modrinth {
	token.set(System.getenv("MODRINTH") ?: "Invalid/No API Token Found")
	projectId.set("TBA")
	versionNumber.set("fabric-${version}")
	versionName.set("${version}-fabric-${mcVersion}-${modId}")
	uploadFile.set(tasks.named<RemapJarTask>("remapJar"))
	changelog.set(rootProject.file("changelog.md").readText(Charsets.UTF_8))
	gameVersions.set(listOf(mcVersion))
	versionType.set("release")
	loaders.set(listOf("fabric"))
	dependencies {
		required.project("fabric-api")
		optional.project("jei")
	}

	//debugMode = true
	//https://github.com/modrinth/minotaur#available-properties
}

tasks.register<TaskPublishCurseForge>("publishToCurseForge") {
	group = "publishing"
	apiToken = System.getenv("CURSEFORGE") ?: "Invalid/No API Token Found"

	val mainFile = upload(-1, tasks.remapJar)
	mainFile.displayName = "${version}-fabric-${mcVersion}-${modId}"
	mainFile.releaseType = "release"
	mainFile.addModLoader("Fabric")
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