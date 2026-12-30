package com.cobblegamez.common.client.integration.jei

import com.cobblegamez.common.client.network.ItemGuideBaseItems
import com.cobblegamez.common.client.network.ItemGuideCache
import com.cobblegamez.common.client.network.ItemGuideKind
import com.cobblegamez.common.modResource
import mezz.jei.api.IModPlugin
import mezz.jei.api.JeiPlugin
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.ISubtypeRegistration
import mezz.jei.api.runtime.IJeiRuntime
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item

/**
 * The JEI plugin of the client API: lists the server's custom items apart from their base item, and has an
 * [ItemGuideCategory] for each kind of page the server sends.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
@JeiPlugin
class CGZJeiPlugin : IModPlugin {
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

	override fun registerCategories(registration: IRecipeCategoryRegistration): Unit = ItemGuideKind.entries.forEach { kind: ItemGuideKind ->
		registration.addRecipeCategories(ItemGuideCategory(registration.jeiHelpers.guiHelper, kind))
	}

	companion object {
		init {
			ItemGuideCache.onChange { ItemGuideJei.apply(jeiRuntime) }
		}

		var jeiRuntime: IJeiRuntime? = null
		val ID: ResourceLocation = modResource("jei_plugin")
	}
}
