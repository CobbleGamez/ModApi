package com.cobblegamez.common.data

import net.minecraft.server.packs.PackType

/**
 * The folder a built-in pack is stored in: resource packs under `resourcepacks/`, data packs under `datapacks/`.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
enum class PackFolder(val prefix: String) {
	RESOURCE("resourcepacks/"),
	DATA("datapacks/"),
	;

	companion object {
		@JvmStatic
		fun from(pType: PackType): PackFolder = when (pType) {
			PackType.CLIENT_RESOURCES -> RESOURCE
			PackType.SERVER_DATA -> DATA
		}
	}
}
