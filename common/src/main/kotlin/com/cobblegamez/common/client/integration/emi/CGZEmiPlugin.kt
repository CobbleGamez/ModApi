package com.cobblegamez.common.client.integration.emi

import com.cobblegamez.common.client.network.ItemGuideCache
import com.cobblegamez.common.client.network.ItemGuideKind
import com.cobblegamez.common.client.network.ItemGuidePage
import com.cobblegamez.common.modResource
import dev.emi.emi.api.EmiEntrypoint
import dev.emi.emi.api.EmiPlugin
import dev.emi.emi.api.EmiRegistry
import dev.emi.emi.api.recipe.EmiRecipeCategory
import dev.emi.emi.api.stack.Comparison
import dev.emi.emi.api.stack.EmiStack
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

/**
 * The EMI plugin of the client API: lists the server's custom items apart from their base item (so a Backpack is
 * found by searching "backpack", not under its horse armor) and adds the server's pages to a tab for each [ItemGuideKind]. The recipes of
 * these items are normal crafting recipes, which EMI shows by itself. The server's item list arrives after EMI's first load, so EMI is
 * reloaded once it does.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
@EmiEntrypoint
class CGZEmiPlugin : EmiPlugin {
	override fun register(registry: EmiRegistry) {
		val items: List<ItemStack> = ItemGuideCache.items()
		val comparison: Comparison = Comparison.compareData { stack: EmiStack -> ItemGuideCache.itemIdOf(stack.itemStack) }
		items.map(ItemStack::getItem).distinct().forEach { item: Item -> registry.setDefaultComparison(item, comparison) }
		items.forEach { stack: ItemStack -> registry.addEmiStack(EmiStack.of(stack.copyWithCount(1))) }
		val pages: Map<ItemGuideKind, List<ItemGuidePage>> = ItemGuideCache.pages().groupBy(ItemGuidePage::kind)
		ItemGuideKind.entries.forEach { kind: ItemGuideKind ->
			val category: EmiRecipeCategory = EmiRecipeCategory(modResource("item_guide/${kind.id}"), EmiStack.of(kind.icon))
			registry.addCategory(category)
			pages[kind].orEmpty().forEachIndexed { number: Int, page: ItemGuidePage -> registry.addRecipe(ItemGuideEmiRecipe(page, category, number)) }
		}
	}

	companion object {
		init {
			ItemGuideCache.onChange(EmiReload::request)
		}
	}
}
