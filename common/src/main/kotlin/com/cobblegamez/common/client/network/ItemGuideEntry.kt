package com.cobblegamez.common.client.network

import net.minecraft.world.item.ItemStack

/**
 * One custom item the server sent: its stack and how to obtain it.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
data class ItemGuideEntry(val stack: ItemStack, val obtainInfo: List<String>)
