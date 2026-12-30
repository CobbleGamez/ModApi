package com.cobblegamez.common.client.integration.jei

import com.cobblegamez.common.client.network.ItemGuideCache
import com.cobblegamez.common.client.network.ItemGuideKind
import com.cobblegamez.common.client.network.ItemGuidePage
import mezz.jei.api.constants.VanillaTypes
import mezz.jei.api.runtime.IIngredientManager
import mezz.jei.api.runtime.IJeiRuntime
import net.minecraft.world.item.ItemStack
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Shows the server's custom items in JEI: adds their stacks to the ingredient list and the server's pages to their tabs. JEI can't remove
 * pages at runtime, so new pages hide the old ones. The recipes of these items are normal crafting recipes, which JEI shows by itself.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
object ItemGuideJei {
	private val logger: Logger = LoggerFactory.getLogger(ItemGuideJei::class.java)

	private var added: List<ItemStack> = emptyList()

	private var pages: Map<ItemGuideKind, List<ItemGuidePage>> = emptyMap()

	fun apply(runtime: IJeiRuntime?) {
		if (runtime == null) return
		try {
			val ingredients: IIngredientManager = runtime.ingredientManager
			if (added.isNotEmpty()) ingredients.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, added)
			added = ItemGuideCache.items()
			if (added.isNotEmpty()) ingredients.addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, added)
			pages.forEach { (kind: ItemGuideKind, old: List<ItemGuidePage>) -> runtime.recipeManager.hideRecipes(ItemGuideCategory.typeOf(kind), old) }
			pages = ItemGuideCache.pages().groupBy(ItemGuidePage::kind)
			pages.forEach { (kind: ItemGuideKind, new: List<ItemGuidePage>) -> runtime.recipeManager.addRecipes(ItemGuideCategory.typeOf(kind), new) }
		} catch (ex: RuntimeException) {
			logger.error("Could not show the server's custom items in JEI", ex)
		}
	}

	fun reset() {
		added = emptyList()
		pages = emptyMap()
	}
}
