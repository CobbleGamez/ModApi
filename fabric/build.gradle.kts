plugins {
	id("formatting")
	id("conventions")
	id("client-convention")

	alias(client.plugins.loom)
}

val modId: String by project
val mcVersion = client.versions.minecraft.asProvider().get()
val parchmentMcVersion = client.versions.parchment.minecraft.get()
val parchmentVersion = client.versions.parchment.asProvider().get()

version = client.versions.version.get()

base {
	archivesName.set("${version}-fabric-${mcVersion}-${modId}")
}

repositories {
	maven("https://maven.impactdev.net/repository/development/")
	maven {
		name = "ParchmentMC"
		url = uri("https://maven.parchmentmc.org")
	}
	maven("https://maven.blamejared.com/")
	maven(url = "https://maven.terraformersmc.com/")
	maven {
		name = "Modrinth"
		url = uri("https://api.modrinth.com/maven")
	}
	mavenCentral()
}

dependencies {
	minecraft(client.minecraft)
	mappings(loom.layered {
		officialMojangMappings()
		parchment("org.parchmentmc.data:parchment-${parchmentMcVersion}:${parchmentVersion}@zip")
	})
	compileOnly(project(":common"))
	modImplementation(client.fabric)
	modImplementation(client.fabric.api)
	modImplementation(client.bundles.fabric)
	modCompileOnly(client.bundles.fabric.integrations.compileOnly)
	modRuntimeOnly(client.bundles.fabric.integrations.runtimeOnly)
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