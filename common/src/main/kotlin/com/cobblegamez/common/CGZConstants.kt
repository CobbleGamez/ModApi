package com.cobblegamez.common

import com.cobblegamez.common.client.CGZPack

/**
 * Mod-wide constants for the CobbleGameZ client API, and the built-in packs it ships.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
object CGZConstants {
	const val MOD_ID: String = "cobblegamez"
	const val MOD_NAME: String = "CobbleGameZ API"
	const val VERSION: String = "0.0.1"

	@JvmStatic
	val builtinPacks: List<CGZPack> = listOf()
}
