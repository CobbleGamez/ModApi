import org.slf4j.event.Level

plugins {
	id("formatting")
	id("conventions")
	id("client-convention")

	alias(client.plugins.moddevgradle)
}

val modId: String by project
val mcVersion = client.versions.minecraft.asProvider().get()
val parchmentMcVersion = client.versions.parchment.minecraft.get()
val parchmentVersion = client.versions.parchment.asProvider().get()
val neoforgeVersion = client.versions.neoforge.asProvider().get()

version = client.versions.version.get()

base {
	archivesName.set("${version}-neoforge-${mcVersion}-${modId}")
}

repositories {
	maven("https://maven.impactdev.net/repository/development/")
	maven("https://maven.blamejared.com/")
	maven(url = "https://thedarkcolour.github.io/KotlinForForge/")
	maven {
		name = "Modrinth"
		url = uri("https://api.modrinth.com/maven")
	}
}

dependencies {
	compileOnly(project(":common"))
	implementation(client.bundles.neoforge)
	compileOnly(client.bundles.neoforge.integrations.compileOnly)
	runtimeOnly(client.bundles.neoforge.integrations.runtimeOnly)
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
	}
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