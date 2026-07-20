package com.cobblegamez.common.client

import com.cobblegamez.common.client.api.contract.CGZPlugin
import com.cobblegamez.common.data.ModAPI

interface CGZClientImplementation {
	val modAPI: ModAPI

	fun loadSideMods(): MutableList<CGZPlugin>

	fun isModInstalled(id: String): Boolean
}
