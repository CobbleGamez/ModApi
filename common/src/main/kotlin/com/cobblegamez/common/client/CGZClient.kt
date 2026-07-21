package com.cobblegamez.common.client

import com.cobblegamez.common.CGZConstants
import com.cobblegamez.common.client.platform.SideModManager
import net.minecraft.network.chat.Component

object CGZClient {
	lateinit var implementation: CGZClientImplementation

	fun preInitialize(implementation: CGZClientImplementation) {
		CGZClient.implementation = implementation
	}

	fun initialize() {
		CGZConstants.LOGGER.info(Component.literal("Initializing CGZ Client")) // TODO: Translateble

		SideModManager.init()
	}
}
