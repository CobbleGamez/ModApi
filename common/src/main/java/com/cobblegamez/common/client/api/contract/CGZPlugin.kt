package com.cobblegamez.common.client.api.contract

interface CGZPlugin {
	val modId: String

	fun initializeClient(clientApi: CGZClientApi) {}
}
