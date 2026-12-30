package com.cobblegamez.common.client.network

import net.minecraft.world.item.ItemStack

/**
 * One item on an [ItemGuidePage], with the top left corner of the item at [x] and [y]. Its tooltip is that of the [stack], and the [label] is
 * drawn over it, such as a price. The page is found by looking up how to get the item of an [isOutput] slot, or what the item of an
 * [isInput] slot is for.
 *
 * @author MeAlam
 * @since December 30, 2026
 */
data class ItemGuideSlot(
	val x: Int,
	val y: Int,
	val stack: ItemStack,
	val label: String,
	val style: ItemGuideSlotStyle,
	val isInput: Boolean,
	val isOutput: Boolean,
)
