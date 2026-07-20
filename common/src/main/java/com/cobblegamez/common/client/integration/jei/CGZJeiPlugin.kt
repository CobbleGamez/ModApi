package com.cobblegamez.common.client.integration.jei

import com.cobblegamez.common.modResource
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import mezz.jei.api.runtime.IJeiRuntime
import net.minecraft.resources.ResourceLocation

@JeiPlugin
class CGZJeiPlugin : IModPlugin {

	private val jeiProviders: Set<CGZJeiProvider> = setOf(
		// Add your JeiProviders here
	)

	override fun getPluginUid(): ResourceLocation = ID

	override fun onRuntimeAvailable(jeiRuntime: IJeiRuntime) {
		CGZJeiPlugin.jeiRuntime = jeiRuntime
	}

	override fun registerCategories(registration: IRecipeCategoryRegistration) {
		jeiProviders.forEach {
			it.registerCategory(registration)
		}
	}

	override fun registerRecipes(registration: IRecipeRegistration) {
		jeiProviders.forEach {
			it.registerRecipes(registration)
		}
	}

	override fun registerRecipeCatalysts(registration: IRecipeCatalystRegistration) {
		jeiProviders.forEach {
			it.registerRecipeCatalsysts(registration)
		}
	}

	companion object {
		var jeiRuntime: IJeiRuntime? = null
		val ID = modResource("jei_plugin")
	}
}
