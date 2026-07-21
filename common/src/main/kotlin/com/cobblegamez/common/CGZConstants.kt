package com.cobblegamez.common

import com.cobblegamez.common.client.CGZPack
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object CGZConstants {
	const val MOD_ID: String = "cobblegamez"
	const val MOD_NAME: String = "CobbleGameZ API"
	const val VERSION: String = "0.0.1"

	@JvmField
	val LOGGER: Logger = LogManager.getLogger()

	@JvmStatic
	val builtinPacks: List<CGZPack> = listOf()
}
