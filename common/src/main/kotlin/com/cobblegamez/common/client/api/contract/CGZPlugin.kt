package com.cobblegamez.common.client.api.contract

/**
 * A client plugin another mod provides, initialized with the client API on startup.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
interface CGZPlugin {
	val modId: String

	fun initializeClient(clientApi: CGZClientApi) {}
}
