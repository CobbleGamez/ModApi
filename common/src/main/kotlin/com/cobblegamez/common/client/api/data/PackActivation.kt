package com.cobblegamez.common.client.api.data

/**
 * How a built-in pack starts: `DISABLED` starts disabled, `ENABLED` starts enabled, and `ALWAYS_ENABLED` is always
 * enabled (players can reorder it but not remove it).
 *
 * @author MeAlam
 * @since July 20, 2026
 */
enum class PackActivation {
	DISABLED,
	ENABLED,
	ALWAYS_ENABLED,
}
