package com.cobblegamez.fabric.client

import com.cobblegamez.common.CGZConstants
import com.cobblegamez.common.client.CGZClient
import com.cobblegamez.common.client.CGZClientImplementation
import com.cobblegamez.common.client.api.contract.CGZPlugin
import com.cobblegamez.common.data.ModAPI
import com.cobblegamez.common.data.PackFolder
import com.cobblegamez.common.modResource
import com.cobblegamez.fabric.FabricToCommon
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.impl.resource.loader.ResourceManagerHelperImpl
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.chat.Component

@Environment(EnvType.CLIENT)
class CGZFabricClient :
	ClientModInitializer,
	CGZClientImplementation {
	override val modAPI = ModAPI.FABRIC

	override fun onInitializeClient() {
		CGZClient.preInitialize(this)

		CGZConstants.builtinPacks
			.filter { it.neededMods.all(CGZClient.implementation::isModInstalled) }
			.forEach { pack ->
				val mod = FabricLoader.getInstance().getModContainer(CGZConstants.MOD_ID).get()
				val activationType = FabricToCommon.packActivation(pack.activationBehaviour)

				val id = modResource(pack.id)

				val folder = PackFolder.from(pack.packType)
				val subPath = folder.prefix + id.path

				ResourceManagerHelperImpl.registerBuiltinResourcePack(
					id,
					subPath,
					mod,
					pack.displayName,
					activationType,
				)
			}

		CGZClient.initialize()
	}

	override fun loadSideMods(): MutableList<CGZPlugin> {
		val sideMods = mutableListOf<CGZPlugin>()

		val containers = FabricLoader.getInstance()
			.getEntrypointContainers(CGZConstants.MOD_ID, CGZPlugin::class.java)

		for (container in containers) {
			try {
				val entry = container.entrypoint

				if (entry == null) {
					CGZConstants.LOGGER.warn(
						// TODO: Translate
						Component.literal(
							"Fabric entrypoint for '${CGZConstants.MOD_ID}' returned null (container=$container)",
						),
					)
				} else {
					sideMods.add(entry)
				}
			} catch (t: Throwable) {
				CGZConstants.LOGGER.warn(
					// TODO: Translate
					Component.literal(
						"Unexpected error loading Fabric entrypoint for '${CGZConstants.MOD_ID}': ${t.message}",
					),
					t,
				)
			}
		}

		return sideMods
	}

	override fun isModInstalled(id: String): Boolean = FabricLoader.getInstance().isModLoaded(id)
}
