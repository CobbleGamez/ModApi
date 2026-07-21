package com.cobblegamez.common.data

import net.minecraft.server.packs.PackType

/**
 * Represents the folder classification for a pack, mapped to its filesystem prefix.
 *
 * Each constant corresponds to a category of Minecraft pack and carries the
 * directory prefix used when resolving pack locations on disk. Use [from]
 * to derive the appropriate folder from a [PackType].
 */
enum class PackFolder(val prefix: String) {

	/** Resource packs, stored under `resourcepacks/`. */
	RESOURCE("resourcepacks/"),

	/** Data packs, stored under `datapacks/`. */
	DATA("datapacks/"),
	;

	companion object {
		/**
		 * Returns the [PackFolder] corresponding to the given [PackType].
		 *
		 * @param pType the pack type to map
		 * @return the corresponding [PackFolder]
		 */
		@JvmStatic
		fun from(pType: PackType): PackFolder = when (pType) {
			PackType.CLIENT_RESOURCES -> RESOURCE
			PackType.SERVER_DATA -> DATA
		}
	}
}
