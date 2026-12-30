package com.cobblegamez.common.client.network

/**
 * One page about an item that the server sent: items in slots, short texts and arrows, each at its own place.
 *
 * @author MeAlam
 * @since December 30, 2026
 */
data class ItemGuidePage(
	val kind: ItemGuideKind,
	val slots: List<ItemGuideSlot>,
	val texts: List<ItemGuideText>,
	val arrows: List<ItemGuideArrow>,
)
