package com.cobblegamez.common.client.api.data

enum class PackActivation {
	/**
	 * The resource pack will start disabled.
	 */
	DISABLED,

	/**
	 * The resource pack will start enabled.
	 */
	ENABLED,

	/**
	 * The resource pack will always be enabled.
	 * The user can reorder it but cannot remove it.
	 */
	ALWAYS_ENABLED,
}
