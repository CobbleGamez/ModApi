plugins {
	id("conventions")
	id("formatting")
	id("client-convention")
	
    id("dev.architectury.loom")
    id("architectury-plugin")
}

version = client.versions.version.get()

architectury {
    common("neoforge", "fabric")
}

loom {
    silentMojangMappingsLicense()
}

dependencies {
	minecraft(client.minecraft)
	mappings(loom.officialMojangMappings())

	implementation("com.cobblegamez:core")
	
	modImplementation(client.bundles.common) {
		isTransitive = false
	}
	modCompileOnly(client.bundles.common.compileOnly) {
		isTransitive = false
	}
	modRuntimeOnly(client.bundles.common.runtimeOnly) {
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