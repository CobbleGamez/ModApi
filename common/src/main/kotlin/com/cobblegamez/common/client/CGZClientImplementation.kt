package com.cobblegamez.common.client

import com.cobblegamez.common.client.api.contract.CGZPlugin

/**
 * The loader-specific side of the client API: finds the client plugins other mods provide.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
interface CGZClientImplementation {
	fun loadSideMods(): MutableList<CGZPlugin>
}
