plugins {
	id("mod.fabric")
}

repositories {
	maven("https://maven.terraformersmc.com/releases/")
}


dependencies {
	modImplementation(libs.bundles.fabric) {
		isTransitive = false
	}
	modCompileOnly(libs.bundles.fabric.compileOnly) {
		isTransitive = false
	}
}
