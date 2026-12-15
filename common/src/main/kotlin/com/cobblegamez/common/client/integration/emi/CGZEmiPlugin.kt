package com.cobblegamez.common.client.integration.emi

import com.cobblegamez.common.client.network.ItemGuideCache
import com.cobblegamez.common.client.network.ItemGuideEntry
import com.cobblegamez.common.modResource
import dev.emi.emi.api.EmiEntrypoint
import dev.emi.emi.api.EmiPlugin
import dev.emi.emi.api.EmiRegistry
import dev.emi.emi.api.recipe.EmiInfoRecipe
import dev.emi.emi.api.stack.Comparison
import dev.emi.emi.api.stack.EmiIngredient
import dev.emi.emi.api.stack.EmiStack
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item

/**
 * The EMI plugin of the client API: lists the server's custom items apart from their base item (so a Backpack is
 * found by searching "backpack", not under its horse armor) and gives each one an information page with how to obtain
 * it. The server's item list arrives after EMI's first load, so EMI is reloaded once it does.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
@EmiEntrypoint
class CGZEmiPlugin : EmiPlugin {
	override fun register(registry: EmiRegistry) {
		val entries: List<ItemGuideEntry> = ItemGuideCache.entries().filter { ItemGuideCache.itemIdOf(it.stack) != null }
		val comparison: Comparison = Comparison.compareData { stack: EmiStack -> ItemGuideCache.itemIdOf(stack.itemStack) }
		entries.map { it.stack.item }.distinct().forEach { item: Item -> registry.setDefaultComparison(item, comparison) }
		entries.forEach { entry: ItemGuideEntry ->
			val stack: EmiStack = EmiStack.of(entry.stack.copyWithCount(1))
			registry.addEmiStack(stack)
			val id: String = ItemGuideCache.itemIdOf(entry.stack) ?: return@forEach
			if (entry.obtainInfo.isNotEmpty()) {
				val recipeId: ResourceLocation = modResource("/item_guide/${id.replace(':', '/')}")
				registry.addRecipe(EmiInfoRecipe(listOf<EmiIngredient>(stack), entry.obtainInfo.map { Component.literal(it) }, recipeId))
			}
		}
	}

	companion object {
		init {
			ItemGuideCache.onChange(EmiReload::request)
		}
	}
}
