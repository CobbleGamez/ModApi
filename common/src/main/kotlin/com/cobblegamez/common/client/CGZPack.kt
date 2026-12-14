package com.cobblegamez.common.client

import com.cobblegamez.common.client.api.data.PackActivation
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.packs.PackType

/**
 * A resource or data pack shipped with the mod, registered when all [neededMods] are installed.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
class CGZPack(
	val id: String,
	val name: String,
	val packType: PackType,
	val activationBehaviour: PackActivation,
	val neededMods: Set<String> = setOf(),
) {
	val displayName: MutableComponent = Component.literal(name)
}
