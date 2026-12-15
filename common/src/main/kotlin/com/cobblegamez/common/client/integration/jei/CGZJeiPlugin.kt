package com.cobblegamez.common.client.integration.jei

import com.cobblegamez.common.client.network.ItemGuideBaseItems
import com.cobblegamez.common.client.network.ItemGuideCache
import com.cobblegamez.common.modResource
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.registration.IRecipeCatalystRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import mezz.jei.api.registration.ISubtypeRegistration
import mezz.jei.api.runtime.IJeiRuntime
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item

// TODO: Add the JEI providers to jeiProviders once there are any.
/**
 * The JEI plugin of the client API: registers the categories, recipes and catalysts of every [CGZJeiProvider], and
 * lists the server's custom items apart from their base item, each with how to obtain it.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
@JeiPlugin
class CGZJeiPlugin : IModPlugin {

	private val jeiProviders: Set<CGZJeiProvider> = setOf()

	override fun getPluginUid(): ResourceLocation = ID

	override fun registerItemSubtypes(registration: ISubtypeRegistration) {
		ItemGuideBaseItems.load().forEach { item: Item -> registration.registerSubtypeInterpreter(item, CGZItemSubtypeInterpreter) }
	}

	override fun onRuntimeAvailable(jeiRuntime: IJeiRuntime) {
		CGZJeiPlugin.jeiRuntime = jeiRuntime
		ItemGuideJei.reset()
		ItemGuideJei.apply(jeiRuntime)
	}

	override fun onRuntimeUnavailable() {
		jeiRuntime = null
		ItemGuideJei.reset()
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
		init {
			ItemGuideCache.onChange { ItemGuideJei.apply(jeiRuntime) }
		}

		var jeiRuntime: IJeiRuntime? = null
		val ID: ResourceLocation = modResource("jei_plugin")
	}
}
