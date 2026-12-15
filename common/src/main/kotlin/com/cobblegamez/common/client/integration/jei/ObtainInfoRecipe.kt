package com.cobblegamez.common.client.integration.jei

import mezz.jei.api.ingredients.ITypedIngredient
import mezz.jei.api.recipe.vanilla.IJeiIngredientInfoRecipe
import net.minecraft.network.chat.FormattedText

/**
 * A JEI information page that explains how to obtain one custom item.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
class ObtainInfoRecipe(private val ingredient: ITypedIngredient<*>, private val lines: List<FormattedText>) : IJeiIngredientInfoRecipe {
	override fun getIngredients(): List<ITypedIngredient<*>> = listOf(ingredient)

	override fun getDescription(): List<FormattedText> = lines
}
