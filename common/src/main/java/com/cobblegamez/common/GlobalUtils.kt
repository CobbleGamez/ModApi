package com.cobblegamez.common

import net.minecraft.resources.ResourceLocation
import org.jetbrains.annotations.NotNull

@NotNull
fun modResource(@NotNull path: String): ResourceLocation = if (path.contains(':')) {
	ResourceLocation.parse(path)
} else {
	ResourceLocation.fromNamespaceAndPath(
		CGZConstants.MOD_ID,
		path,
	)
}
