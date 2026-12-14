package com.cobblegamez.common.client.integration.jei

import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration

/**
 * Registers one kind of JEI recipe: its category, recipes and catalysts.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
interface CGZJeiProvider {
	fun registerCategory(registration: IRecipeCategoryRegistration)
	fun registerRecipes(registration: IRecipeRegistration)
	fun registerRecipeCatalsysts(registration: IRecipeCatalystRegistration)
}
