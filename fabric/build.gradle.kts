plugins {
	id("mod.fabric")
}

dependencies {
	modImplementation(libs.bundles.fabric) {
		isTransitive = false
	}
}
