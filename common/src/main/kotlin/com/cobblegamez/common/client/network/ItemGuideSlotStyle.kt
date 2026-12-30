package com.cobblegamez.common.client.network

/**
 * How an [ItemGuideSlot] looks: a normal chest slot, a large one like the result of a crafting recipe, or only the item. The server and
 * ModAPI send it as its place in this list, so new ones go at the end.
 *
 * @author MeAlam
 * @since December 30, 2026
 */
enum class ItemGuideSlotStyle {
	NORMAL,
	LARGE,
	BARE,
}
