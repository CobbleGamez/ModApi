package com.cobblegamez.common.client.integration.jei

import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration

interface CGZJeiProvider {
	fun registerCategory(registration: IRecipeCategoryRegistration)
	fun registerRecipes(registration: IRecipeRegistration)
	fun registerRecipeCatalsysts(registration: IRecipeCatalystRegistration)
}
