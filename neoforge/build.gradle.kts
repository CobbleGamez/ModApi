import net.darkhax.curseforgegradle.TaskPublishCurseForge
import org.slf4j.event.Level

plugins {
	id("convention")

	alias(client.plugins.minotaur)
	alias(client.plugins.curseforgegradle)
	alias(client.plugins.moddevgradle)
}

val modId: String by project
val mcVersion = client.versions.minecraft.asProvider().get()
val parchmentMcVersion = client.versions.parchment.minecraft.get()
val parchmentVersion = client.versions.parchment.asProvider().get()
val neoforgeVersion = client.versions.neoforge.asProvider().get()
val apiVersion = client.versions.version.get()

if (apiVersion.isEmpty()) {
	throw GradleException("client.libs.versions.toml is empty. Please set a valid version in your version catalog.")
}

version = apiVersion

base {
	archivesName.set("${version}-neoforge-${mcVersion}-${modId}")
}

neoForge {
	version = neoforgeVersion

	accessTransformers.files.setFrom(project(":common").file("src/main/resources/META-INF/accesstransformer-nf.cfg"))
	parchment.minecraftVersion.set(parchmentMcVersion)
	parchment.mappingsVersion.set(parchmentVersion)

	runs {
		configureEach {
			logLevel.set(Level.DEBUG)
		}

		mods.create(modId).sourceSet(project.sourceSets.getByName("main"))

		create("client") {
			client()
		}

		create("server") {
			server()
			programArgument("--nogui")
		}
	}
}

repositories {
	maven(url = "${rootProject.projectDir}/deps")
	maven("https://maven.blamejared.com/")
	maven {
		name = "Modrinth"
		url = uri("https://api.modrinth.com/maven")
	}
}

dependencies {
	compileOnly(project(":common"))
	runtimeOnly(client.jei.neoforge)
}

tasks.withType<Test>().configureEach {
	enabled = false
}

tasks.named<JavaCompile>("compileJava").configure {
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
}

modrinth {
	token.set(System.getenv("MODRINTH") ?: "Invalid/No API Token Found")
	projectId.set("TBA")
	versionNumber.set("neoforge-${version}")
	versionName.set("${version}-neoforge-${mcVersion}-${modId}")
	uploadFile.set(tasks.named<Jar>("jar"))
	changelog.set(rootProject.file("changelog.md").readText(Charsets.UTF_8))
	gameVersions.set(listOf(mcVersion))
	versionType.set("release")
	loaders.set(listOf("neoforge"))
	dependencies {
		optional.project("jei")
	}

	//debugMode = true
	//https://github.com/modrinth/minotaur#available-properties
}

tasks.register<TaskPublishCurseForge>("publishToCurseForge") {
	group = "publishing"
	apiToken = System.getenv("CURSEFORGE") ?: "Invalid/No API Token Found"

	val mainFile = upload(-1, tasks.jar)
	mainFile.displayName = "${version}-neoforge-${mcVersion}-${modId}"
	mainFile.releaseType = "release"
	mainFile.addModLoader("NeoForge")
	mainFile.addGameVersion(mcVersion)
	mainFile.addJavaVersion("Java 21")
	mainFile.changelog = rootProject.file("changelog.md").readText(Charsets.UTF_8)

	//debugMode = true
	//https://github.com/Darkhax/CurseForgeGradle#available-properties
}

publishing {
	publishing {
		publications {
			create<MavenPublication>("bda") {
				from(components["java"])
				artifactId = base.archivesName.get()
			}
		}
	}
}

tasks.named<DefaultTask>("publish").configure {
	finalizedBy("modrinth")
	finalizedBy("publishToCurseForge")
}