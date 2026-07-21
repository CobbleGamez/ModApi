package com.cobblegamez.common.client

import com.cobblegamez.common.client.api.contract.CGZPlugin

interface CGZClientImplementation {
	fun loadSideMods(): MutableList<CGZPlugin>
}
