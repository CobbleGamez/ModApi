plugins {
    id("java")
    id("java-library")
    kotlin("jvm") version("2.3.0")
	alias(client.plugins.shadow) apply false
	alias(client.plugins.architectury.loom) apply false
	alias(client.plugins.architectury) apply false
}

allprojects {	
    group = project.properties["group"]!!
	
	repositories {
		mavenCentral()
		maven("https://artefacts.cobblemon.com/releases/")
	}
}

