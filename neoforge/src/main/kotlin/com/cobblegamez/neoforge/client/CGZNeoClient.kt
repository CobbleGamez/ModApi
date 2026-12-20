package com.cobblegamez.neoforge.client

import com.cobblegamez.common.CGZConstants
import com.cobblegamez.common.ResourceLocations
import com.cobblegamez.common.client.CGZClient
import com.cobblegamez.common.client.CGZClientImplementation
import com.cobblegamez.common.client.CGZPack
import com.cobblegamez.common.client.api.contract.CGZPlugin
import com.cobblegamez.common.client.api.contract.CGZPluginEntry
import com.cobblegamez.common.client.api.data.PackActivation
import com.cobblegamez.common.client.network.BotScreenPayload
import com.cobblegamez.common.client.network.ItemGuideCache
import com.cobblegamez.common.client.network.ItemGuidePayload
import com.cobblegamez.common.client.spy.BotSpyOverlay
import com.cobblegamez.common.data.PackFolder
import com.cobblegamez.common.modResource
import com.cobblemon.mod.common.Cobblemon
import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.LayeredDraw
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackLocationInfo
import net.minecraft.server.packs.PackSelectionConfig
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.PathPackResources
import net.minecraft.server.packs.repository.BuiltInPackSource
import net.minecraft.server.packs.repository.KnownPack
import net.minecraft.server.packs.repository.Pack
import net.minecraft.server.packs.repository.Pack.Position
import net.minecraft.server.packs.repository.PackSource
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.AddPackFindersEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.handling.IPayloadContext
import net.neoforged.neoforgespi.language.IModInfo
import net.neoforged.neoforgespi.language.ModFileScanData
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS
import java.nio.file.Path
import java.util.Optional

/**
 * The NeoForge client entrypoint of the client API: registers the payloads, the test bot spy overlay and built-in
 * packs and loads client plugins marked with [CGZPluginEntry].
 *
 * @author MeAlam
 * @since July 20, 2026
 */
@OnlyIn(Dist.CLIENT)
@Mod(value = CGZConstants.MOD_ID, dist = [Dist.CLIENT])
class CGZNeoClient : CGZClientImplementation {
	init {
		CGZClient.preInitialize(this)
		MOD_BUS.addListener(::onAddPackFindersEvent)
		MOD_BUS.addListener(::onRegisterPayloads)
		MOD_BUS.addListener(::onRegisterGuiLayers)
		NeoForge.EVENT_BUS.addListener { _: ClientPlayerNetworkEvent.LoggingOut ->
			ItemGuideCache.clear()
			BotSpyOverlay.clear()
		}
		CGZClient.initialize()
	}

	private fun onRegisterPayloads(event: RegisterPayloadHandlersEvent) {
		event.registrar(PAYLOAD_VERSION).optional().playToClient(ItemGuidePayload.TYPE, ItemGuidePayload.CODEC) { payload: ItemGuidePayload, _: IPayloadContext ->
			ItemGuideCache.receive(payload)
		}
		event.registrar(PAYLOAD_VERSION).optional().playToClient(BotScreenPayload.TYPE, BotScreenPayload.CODEC) { payload: BotScreenPayload, _: IPayloadContext ->
			BotSpyOverlay.receive(payload)
		}
	}

	private fun onRegisterGuiLayers(event: RegisterGuiLayersEvent) {
		event.registerAboveAll(ResourceLocations.of("bot_spy"), LayeredDraw.Layer { graphics: GuiGraphics, _: DeltaTracker -> BotSpyOverlay.render(graphics) })
	}

	fun onAddPackFindersEvent(event: AddPackFindersEvent) {
		if (event.packType != PackType.CLIENT_RESOURCES) return

		val container: ModContainer? = ModList.get().getModContainerById(CGZConstants.MOD_ID).orElse(null)
		if (container == null) {
			logger.error("Mod container '{}' not found, skipped the built-in packs", CGZConstants.MOD_ID)
			return
		}
		val modInfo: IModInfo = container.modInfo
		CGZConstants.builtinPacks
			.filter { pack: CGZPack -> pack.neededMods.all(Cobblemon.implementation::isModInstalled) }
			.forEach { cgzPack: CGZPack ->
				val packLocation: ResourceLocation = modResource(PackFolder.from(cgzPack.packType).prefix + cgzPack.id)
				val resourcePath: Path = modInfo.owningFile.file.findResource(packLocation.path)
				val pack: Pack? = Pack.readMetaAndCreate(
					PackLocationInfo(
						"mod/$packLocation",
						cgzPack.displayName,
						PackSource.BUILT_IN,
						Optional.of(KnownPack("neoforge", "mod/$packLocation", modInfo.version.toString())),
					),
					BuiltInPackSource.fromName { id: PackLocationInfo -> PathPackResources(id, resourcePath) },
					cgzPack.packType,
					PackSelectionConfig(
						cgzPack.activationBehaviour == PackActivation.ALWAYS_ENABLED,
						Position.TOP,
						false,
					),
				)
				if (pack == null) {
					logger.error("Failed to register built-in pack {}. If you are in dev you can ignore this", cgzPack.id)
					return@forEach
				}
				event.addRepositorySource { consumer: java.util.function.Consumer<Pack> -> consumer.accept(pack) }
			}
	}

	override fun loadSideMods(): MutableList<CGZPlugin> {
		val plugins: MutableList<CGZPlugin> = mutableListOf()
		ModList.get().allScanData.forEach { scan: ModFileScanData ->
			scan.annotations
				.filter { annotation: ModFileScanData.AnnotationData -> annotation.annotationType().className == CGZPluginEntry::class.java.name }
				.forEach { annotation: ModFileScanData.AnnotationData ->
					val plugin: CGZPlugin? = instantiate(annotation.memberName)
					if (plugin != null) {
						plugins.add(plugin)
					}
				}
		}
		return plugins
	}

	private fun instantiate(className: String): CGZPlugin? = try {
		val clazz: Class<*> = Class.forName(className)
		if (CGZPlugin::class.java.isAssignableFrom(clazz)) {
			clazz.getDeclaredConstructor().newInstance() as CGZPlugin
		} else {
			logger.warn("Plugin entry '{}' does not implement CGZPlugin", className)
			null
		}
	} catch (ex: ReflectiveOperationException) {
		logger.warn("Failed to load plugin '{}'", className, ex)
		null
	} catch (ex: LinkageError) {
		logger.warn("Failed to load plugin '{}'", className, ex)
		null
	}

	companion object {
		private const val PAYLOAD_VERSION: String = "1"

		private val logger: Logger = LoggerFactory.getLogger(CGZNeoClient::class.java)
	}
}
