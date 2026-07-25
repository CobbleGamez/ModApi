plugins {
    id("java")
    id("java-library")
    kotlin("jvm") version("2.3.0")
	alias(cgz.plugins.shadow) apply false
	alias(cgz.plugins.architectury.loom) apply false
	alias(cgz.plugins.architectury) apply false
}

allprojects {	
    group = project.properties["group"]!!
	
	repositories {
		mavenCentral()
		maven("https://artefacts.cobblemon.com/releases/")
	}
}

