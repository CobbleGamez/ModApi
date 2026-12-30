package com.cobblegamez.common.client.network

/**
 * A short text on an [ItemGuidePage]. It starts at [x], or has its middle there when it [isCentered], and is made smaller when it is wider
 * than [maxWidth].
 *
 * @author MeAlam
 * @since December 30, 2026
 */
data class ItemGuideText(
	val text: String,
	val x: Int,
	val y: Int,
	val maxWidth: Int,
	val color: Int,
	val isCentered: Boolean,
)
