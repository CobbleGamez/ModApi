plugins {
	id("mod.neoforge")
}

dependencies {
	modImplementation(libs.bundles.neoforge) {
		isTransitive = false
	}
}
