package com.cobblegamez.fabric.client

import com.cobblegamez.common.CGZConstants
import com.cobblegamez.common.client.CGZClient
import com.cobblegamez.common.client.CGZClientImplementation
import com.cobblegamez.common.client.CGZPack
import com.cobblegamez.common.client.api.contract.CGZPlugin
import com.cobblegamez.common.client.network.BotScreenPayload
import com.cobblegamez.common.client.network.ItemGuideCache
import com.cobblegamez.common.client.network.ItemGuidePayload
import com.cobblegamez.common.client.spy.BotSpyOverlay
import com.cobblegamez.common.data.PackFolder
import com.cobblegamez.common.modResource
import com.cobblegamez.fabric.FabricToCommon
import com.cobblemon.mod.common.Cobblemon
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.resource.ResourcePackActivationType
import net.fabricmc.fabric.impl.resource.loader.ResourceManagerHelperImpl
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
import net.fabricmc.loader.api.entrypoint.EntrypointContainer
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.resources.ResourceLocation
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * The Fabric client entrypoint of the client API: registers the payloads, the test bot spy overlay and built-in packs
 * and loads client plugins from the `cobblegamez` entrypoint.
 *
 * @author MeAlam
 * @since July 20, 2026
 */
@Environment(EnvType.CLIENT)
class CGZFabricClient :
	ClientModInitializer,
	CGZClientImplementation {
	override fun onInitializeClient() {
		CGZClient.preInitialize(this)
		registerPayloads()
		registerBuiltinPacks()
		CGZClient.initialize()
	}

	private fun registerPayloads() {
		PayloadTypeRegistry.playS2C().register(ItemGuidePayload.TYPE, ItemGuidePayload.CODEC)
		ClientPlayNetworking.registerGlobalReceiver(ItemGuidePayload.TYPE) { payload: ItemGuidePayload, _: ClientPlayNetworking.Context ->
			ItemGuideCache.receive(payload)
		}
		PayloadTypeRegistry.playS2C().register(BotScreenPayload.TYPE, BotScreenPayload.CODEC)
		ClientPlayNetworking.registerGlobalReceiver(BotScreenPayload.TYPE) { payload: BotScreenPayload, _: ClientPlayNetworking.Context ->
			BotSpyOverlay.receive(payload)
		}
		HudRenderCallback.EVENT.register { graphics: GuiGraphics, _: DeltaTracker -> BotSpyOverlay.render(graphics) }
		ClientPlayConnectionEvents.DISCONNECT.register { _: ClientPacketListener, _: Minecraft ->
			ItemGuideCache.clear()
			BotSpyOverlay.clear()
		}
	}

	private fun registerBuiltinPacks() {
		val mod: ModContainer? = FabricLoader.getInstance().getModContainer(CGZConstants.MOD_ID).orElse(null)
		if (mod == null) {
			logger.error("Mod container '{}' not found, skipped the built-in packs", CGZConstants.MOD_ID)
			return
		}
		CGZConstants.builtinPacks
			.filter { pack: CGZPack -> pack.neededMods.all(Cobblemon.implementation::isModInstalled) }
			.forEach { pack: CGZPack ->
				val activationType: ResourcePackActivationType = FabricToCommon.packActivation(pack.activationBehaviour)
				val id: ResourceLocation = modResource(pack.id)
				val subPath: String = PackFolder.from(pack.packType).prefix + id.path
				ResourceManagerHelperImpl.registerBuiltinResourcePack(
					id,
					subPath,
					mod,
					pack.displayName,
					activationType,
				)
			}
	}

	override fun loadSideMods(): MutableList<CGZPlugin> {
		val sideMods: MutableList<CGZPlugin> = mutableListOf()
		val containers: List<EntrypointContainer<CGZPlugin>> = FabricLoader.getInstance()
			.getEntrypointContainers(CGZConstants.MOD_ID, CGZPlugin::class.java)

		for (container: EntrypointContainer<CGZPlugin> in containers) {
			val modId: String = container.provider.metadata.id
			try {
				val entry: CGZPlugin? = container.entrypoint
				if (entry == null) {
					logger.warn("Fabric entrypoint '{}' of {} returned null", CGZConstants.MOD_ID, modId)
				} else {
					sideMods.add(entry)
				}
			} catch (ex: Exception) {
				logger.warn("Failed to load Fabric entrypoint '{}' of {}", CGZConstants.MOD_ID, modId, ex)
			} catch (ex: LinkageError) {
				logger.warn("Failed to load Fabric entrypoint '{}' of {}", CGZConstants.MOD_ID, modId, ex)
			}
		}

		return sideMods
	}

	companion object {
		private val logger: Logger = LoggerFactory.getLogger(CGZFabricClient::class.java)
	}
}
