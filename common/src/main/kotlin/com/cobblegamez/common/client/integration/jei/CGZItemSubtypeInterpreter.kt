package com.cobblegamez.common.client.integration.jei

import com.cobblegamez.common.client.network.ItemGuideCache
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter
import mezz.jei.api.ingredients.subtypes.UidContext
import net.minecraft.world.item.ItemStack

/**
 * Tells JEI that a stack carrying a CobbleGameZ item id is its own ingredient, so custom items are listed and
 * searchable apart from their base item. Plain stacks keep no subtype.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
object CGZItemSubtypeInterpreter : ISubtypeInterpreter<ItemStack> {
	override fun getSubtypeData(ingredient: ItemStack, context: UidContext): Any? = ItemGuideCache.itemIdOf(ingredient)

	override fun getLegacyStringSubtypeInfo(ingredient: ItemStack, context: UidContext): String = ItemGuideCache.itemIdOf(ingredient) ?: ""
}
