package com.cobblegamez.common

import net.minecraft.resources.ResourceLocation
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Creates resource locations without throwing: an invalid location is logged and replaced by `cobblegamez:invalid`.
 *
 * @author MeAlam
 * @since December 14, 2026
 */
object ResourceLocations {
	private val logger: Logger = LoggerFactory.getLogger(ResourceLocations::class.java)

	fun of(path: String): ResourceLocation {
		val location: ResourceLocation? = if (path.contains(':')) {
			ResourceLocation.tryParse(path)
		} else {
			ResourceLocation.tryBuild(CGZConstants.NAMESPACE, path)
		}
		if (location == null) {
			logger.warn("Invalid resource location '{}', using {}:invalid", path, CGZConstants.NAMESPACE)
			return ResourceLocation.fromNamespaceAndPath(CGZConstants.NAMESPACE, "invalid")
		}
		return location
	}
}
