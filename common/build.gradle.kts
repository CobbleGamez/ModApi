plugins {
	id("mod.common")
}

repositories {
	maven("https://maven.blamejared.com/")
}

dependencies {
	implementation("com.cobblegamez:core")

	compileOnlyApi(libs.jei.api)
	
	modImplementation(libs.bundles.common) {
		isTransitive = false
	}
	modCompileOnly(libs.bundles.common.compileOnly) {
		isTransitive = false
	}
}
