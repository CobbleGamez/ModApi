package com.cobblegamez.common.client

import com.cobblegamez.common.client.api.data.PackActivation
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.packs.PackType

class CGZPack(
	val id: String,
	val name: String,
	val packType: PackType,
	val activationBehaviour: PackActivation,
	val neededMods: Set<String> = setOf(),
) {
	val displayName: MutableComponent = Component.literal(name)
}
