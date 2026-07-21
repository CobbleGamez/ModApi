package com.cobblegamez.common.client.platform

import com.cobblegamez.common.CGZConstants
import com.cobblegamez.common.client.CGZClient
import com.cobblegamez.common.client.api.contract.CGZPlugin
import com.cobblegamez.common.client.api_constract_impl.CGZClientApiImpl
import net.minecraft.network.chat.Component
import java.util.Collections

object SideModManager {

	private val sideMods = mutableListOf<CGZPlugin>()

	private var initialized = false

	fun init() {
		if (initialized) return
		initialized = true

		val loadedMods = CGZClient.implementation.loadSideMods()

		CGZConstants.LOGGER.info(
			Component.literal("Loaded ${loadedMods.size} client plugin(s)"),
		)

		for (plugin in loadedMods) {
			try {
				plugin.initializeClient(CGZClientApiImpl)
				sideMods.add(plugin)
			} catch (t: Throwable) {
				CGZConstants.LOGGER.warn(
					Component.literal(
						"Failed to initialize client plugin '${plugin.modId}'",
					),
					t,
				)
			}
		}

		CGZConstants.LOGGER.info(
			Component.literal(
				"Initialized ${sideMods.size} client plugin(s)",
			),
		)
	}

	fun getSideMods(): List<CGZPlugin> = Collections.unmodifiableList(sideMods)
}
