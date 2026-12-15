package com.cobblegamez.common.client.integration.jei

import com.cobblegamez.common.client.network.ItemGuideCache
import com.cobblegamez.common.client.network.ItemGuideEntry
import mezz.jei.api.constants.RecipeTypes
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.ingredients.ITypedIngredient
import mezz.jei.api.runtime.IIngredientManager
import mezz.jei.api.runtime.IJeiRuntime
import net.minecraft.network.chat.FormattedText
import net.minecraft.world.item.ItemStack
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Shows the server's custom items in JEI: adds their stacks to the ingredient list and an information page with how
 * to obtain each one. Information pages can't be removed at runtime, so each item gets its page once per JEI runtime.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
object ItemGuideJei {
	private val logger: Logger = LoggerFactory.getLogger(ItemGuideJei::class.java)

	private var added: List<ItemStack> = emptyList()

	private val described: MutableSet<String> = mutableSetOf()

	fun apply(runtime: IJeiRuntime?) {
		if (runtime == null) return
		try {
			val ingredients: IIngredientManager = runtime.ingredientManager
			if (added.isNotEmpty()) ingredients.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, added)
			val entries: List<ItemGuideEntry> = ItemGuideCache.entries().filter { ItemGuideCache.itemIdOf(it.stack) != null }
			added = entries.map { it.stack }
			if (added.isNotEmpty()) ingredients.addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, added)
			val pages: List<ObtainInfoRecipe> = entries.mapNotNull { entry: ItemGuideEntry -> page(ingredients, entry) }
			if (pages.isNotEmpty()) runtime.recipeManager.addRecipes(RecipeTypes.INFORMATION, pages)
		} catch (ex: RuntimeException) {
			logger.error("Could not show the server's custom items in JEI", ex)
		}
	}

	fun reset() {
		added = emptyList()
		described.clear()
	}

	private fun page(ingredients: IIngredientManager, entry: ItemGuideEntry): ObtainInfoRecipe? {
		if (entry.obtainInfo.isEmpty()) return null
		val id: String = ItemGuideCache.itemIdOf(entry.stack) ?: return null
		if (!described.add(id)) return null
		val typed: ITypedIngredient<ItemStack> = ingredients.createTypedIngredient(VanillaTypes.ITEM_STACK, entry.stack).orElse(null) ?: return null
		return ObtainInfoRecipe(typed, entry.obtainInfo.map { FormattedText.of(it) })
	}
}
