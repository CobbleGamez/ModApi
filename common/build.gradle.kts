plugins {
	id("conventions")
	id("formatting")
	id("cgz-convention")
	
    id("dev.architectury.loom")
    id("architectury-plugin")
}

version = cgz.versions.version.get()

architectury {
    common("neoforge", "fabric")
}

loom {
    silentMojangMappingsLicense()
}

dependencies {
	minecraft(cgz.minecraft)
	mappings(loom.officialMojangMappings())

	implementation("com.cobblegamez:core")
	
	modImplementation(cgz.bundles.common) {
		isTransitive = false
	}
	modCompileOnly(cgz.bundles.common.compileOnly) {
		isTransitive = false
	}
	modRuntimeOnly(cgz.bundles.common.runtimeOnly) {
		isTransitive = false
	}

	// Database TODO: Move to versions.toml
	implementation("com.zaxxer:HikariCP:7.0.2") {
		exclude(group = "org.slf4j", module = "slf4j-api")
	}

	implementation("org.mariadb.jdbc:mariadb-java-client:3.5.7") {
		exclude(group = "org.slf4j", module = "slf4j-api")
	}
}