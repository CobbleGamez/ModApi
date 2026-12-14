package com.cobblegamez.common.client

import com.cobblegamez.common.client.platform.SideModManager
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Client lifecycle shared by both loaders: keeps the loader implementation and initializes the client plugins.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
object CGZClient {
	private val logger: Logger = LoggerFactory.getLogger(CGZClient::class.java)

	var implementation: CGZClientImplementation? = null
		private set

	fun preInitialize(implementation: CGZClientImplementation) {
		CGZClient.implementation = implementation
	}

	fun initialize() {
		logger.info("Initializing CGZ Client")
		SideModManager.init()
	}
}
