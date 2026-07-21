import com.cobblegamez.utils.requireCatalogVersions

val versions = project.requireCatalogVersions(
	"client" to "version",
	"client" to "minecraft",
	"client" to "minecraft-range",
	"client" to "fabric-api",
	"client" to "fabric-api-range",
	"client" to "fabric",
	"client" to "fabric-range",
	"client" to "neoforge-range",
	"client" to "neoforge-loader-range",
	"client" to "jei-api",
	"client" to "mod-menu"
)

val modId: String by project
val modDisplayName: String by project
val modAuthors: String by project
val modLicense: String by project
val modDescription: String by project

val modVersion = versions["version"]!!
val mcVersion = versions["minecraft"]!!
val mcVersionRange = versions["minecraft-range"]!!
val fapiVersion = versions["fabric-api"]!!
val fapiVersionRange = versions["fabric-api-range"]!!
val fabricVersion = versions["fabric"]!!
val fabricVersionRange = versions["fabric-range"]!!
val neoforgeVersionRange = versions["neoforge-range"]!!
val neoforgeLoaderVersionRange = versions["neoforge-loader-range"]!!
val jeiApiVersion = versions["jei-api"]!!
val modMenuVersion = versions["mod-menu"]!!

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
		"minecraft_version_range" to mcVersionRange,
		"fabric_api_version" to fapiVersion,
		"fabric_api_version_range" to fapiVersionRange,
		"fabric_loader_version" to fabricVersion,
		"fabric_loader_version_range" to fabricVersionRange,
		"mod_display_name" to modDisplayName,
		"mod_authors" to modAuthors,
		"mod_id" to modId,
		"mod_license" to modLicense,
		"mod_description" to modDescription,
		"neoforge_version_range" to neoforgeVersionRange,
		"neoforge_loader_range" to neoforgeLoaderVersionRange,
		"jei_api_version" to jeiApiVersion,
		"mod_menu_version" to modMenuVersion
	)
	filesMatching(listOf("pack.mcmeta", "fabric.mod.json", "META-INF/neoforge.mods.toml", "*.mixins.json")) {
		expand(expandProps)
	}
	inputs.properties(expandProps)
}