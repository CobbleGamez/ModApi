package com.cobblegamez.common

import com.cobblegamez.common.client.CGZPack

/**
 * Mod-wide constants for the CobbleGameZ client API, and the built-in packs it ships. The mod has its own [MOD_ID], so it can be installed next to
 * the server mod. Network channels, resources and the plugin entrypoint keep the [NAMESPACE] they share with the server.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
object CGZConstants {
	const val MOD_ID: String = "cobblegamez_api"
	const val NAMESPACE: String = "cobblegamez"
	const val MOD_NAME: String = "CobbleGameZ API"
	const val VERSION: String = "0.0.1"

	@JvmStatic
	val builtinPacks: List<CGZPack> = listOf()
}
