import com.cobblegamez.utils.requireCatalogVersions

plugins {
	id("dev.architectury.loom")
}

val versions = project.requireCatalogVersions(
	"client" to "version",
	"client" to "minecraft",
	"client" to "fabric-api",
	"client" to "fabric",
)

val modId: String by project
val modDisplayName: String by project
val modAuthors: String by project
val modLicense: String by project
val modDescription: String by project

val modVersion = versions["version"]!!
val mcVersion = versions["minecraft"]!!
val fapiVersion = versions["fabric-api"]!!
val fabricVersion = versions["fabric"]!!

tasks.withType<Jar>().configureEach {
	from(rootProject.file("LICENSE")) {
		rename { "${it}_${modDisplayName}" }
	}
	manifest {
		attributes(
			mapOf(
				"Specification-Title" to modDisplayName,
				"Specification-Vendor" to modAuthors,
				"Specification-Version" to modVersion,
				"Implementation-Title" to modDisplayName,
				"Implementation-Version" to modVersion,
				"Implementation-Vendor" to modAuthors,
				"Built-On-Minecraft" to mcVersion,
				"MixinConfigs" to "$modId.mixins.json"
			)
		)
	}
}

tasks.withType<ProcessResources>().configureEach {
	val expandProps = mapOf(
		"version" to modVersion,
		"group" to project.group,
		"minecraft_version" to mcVersion,
		"fabric_api_version" to fapiVersion,
		"fabric_loader_version" to fabricVersion,
		"mod_display_name" to modDisplayName,
		"mod_authors" to modAuthors,
		"mod_id" to modId,
		"mod_license" to modLicense,
		"mod_description" to modDescription,
	)
	filesMatching(listOf("pack.mcmeta", "fabric.mod.json", "META-INF/neoforge.mods.toml", "*.mixins.json")) {
		expand(expandProps)
	}
	inputs.properties(expandProps)
}