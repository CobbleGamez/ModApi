package com.cobblegamez.common.client.platform

import com.cobblegamez.common.client.CGZClient
import com.cobblegamez.common.client.CGZClientImplementation
import com.cobblegamez.common.client.api.contract.CGZPlugin
import com.cobblegamez.common.client.api_impl.CGZClientApiImpl
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.Collections

/**
 * Loads and initializes the client plugins other mods provide, once. A plugin that fails to initialize is logged
 * and skipped.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
object SideModManager {
	private val logger: Logger = LoggerFactory.getLogger(SideModManager::class.java)

	private val sideMods: MutableList<CGZPlugin> = mutableListOf()

	private var initialized: Boolean = false

	fun init() {
		if (initialized) return
		initialized = true

		val implementation: CGZClientImplementation? = CGZClient.implementation
		if (implementation == null) {
			logger.error("No client implementation registered, skipped loading client plugins")
			return
		}
		val loadedMods: List<CGZPlugin> = implementation.loadSideMods()
		logger.info("Loaded {} client plugin(s)", loadedMods.size)

		for (plugin: CGZPlugin in loadedMods) {
			try {
				plugin.initializeClient(CGZClientApiImpl)
				sideMods.add(plugin)
			} catch (ex: Exception) {
				logger.warn("Failed to initialize client plugin '{}'", plugin.modId, ex)
			} catch (ex: LinkageError) {
				logger.warn("Failed to initialize client plugin '{}'", plugin.modId, ex)
			}
		}

		logger.info("Initialized {} client plugin(s)", sideMods.size)
	}

	fun getSideMods(): List<CGZPlugin> = Collections.unmodifiableList(sideMods)
}
