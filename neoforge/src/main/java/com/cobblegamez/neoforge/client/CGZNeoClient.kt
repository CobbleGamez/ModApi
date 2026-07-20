package com.cobblegamez.neoforge.client

import com.cobblegamez.common.CGZConstants
import com.cobblegamez.common.client.CGZClient
import com.cobblegamez.common.client.CGZClientImplementation
import com.cobblegamez.common.client.api.contract.CGZPlugin
import com.cobblegamez.common.client.api.contract.CGZPluginEntry
import com.cobblegamez.common.client.api.data.PackActivation
import com.cobblegamez.common.data.ModAPI
import com.cobblegamez.common.data.PackFolder
import com.cobblegamez.common.modResource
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
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.event.AddPackFindersEvent
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS
import java.util.Optional

@OnlyIn(Dist.CLIENT)
@Mod(value = CGZConstants.MOD_ID, dist = [Dist.CLIENT])
class CGZNeoClient : CGZClientImplementation {
	override val modAPI = ModAPI.NEOFORGE

	init {
		with(MOD_BUS) {
			addListener(::onAddPackFindersEvent)
		}
	}

	fun onAddPackFindersEvent(event: AddPackFindersEvent) {
		if (event.packType != PackType.CLIENT_RESOURCES) return

		val modFile = ModList.get().getModContainerById(CGZConstants.MOD_ID).get().modInfo
		CGZConstants.builtinPacks
			.filter { it.neededMods.all(CGZClient.implementation::isModInstalled) }
			.forEach { cgzPack ->
				val subPath = PackFolder.from(cgzPack.packType)
				val packLocation = modResource("$subPath/${cgzPack.id}")
				val resourcePath = modFile.owningFile.file.findResource(packLocation.path)

				val version = modFile.version

				val pack: Pack? = Pack.readMetaAndCreate(
					PackLocationInfo(
						"mod/$packLocation",
						cgzPack.displayName,
						PackSource.BUILT_IN,
						Optional.of(KnownPack("neoforge", "mod/$packLocation", version.toString())),
					),
					BuiltInPackSource.fromName { PathPackResources(it, resourcePath) },
					cgzPack.packType,
					PackSelectionConfig(
						cgzPack.activationBehaviour == PackActivation.ALWAYS_ENABLED,
						Position.TOP,
						false,
					),
				)

				if (pack == null) {
					// TODO: Translate
					CGZConstants.LOGGER.error("Failed to register built-in pack ${cgzPack.id}. If you are in dev you can ignore this")
					return@forEach
				}

				event.addRepositorySource { source -> source.accept(pack) }
			}
	}

	override fun loadSideMods(): MutableList<CGZPlugin> = mutableListOf<CGZPlugin>().apply {
		ModList.get().allScanData.forEach { scan ->
			scan.annotations.forEach { annotationData ->
				if (annotationData.annotationType().className == CGZPluginEntry::class.java.name) {
					try {
						val clazz = Class.forName(annotationData.memberName)

						if (CGZPlugin::class.java.isAssignableFrom(clazz)) {
							add(
								clazz.getDeclaredConstructor()
									.newInstance() as CGZPlugin,
							)
						}
					} catch (e: Throwable) {
						// TODO: Translate
						CGZConstants.LOGGER.warn(
							"Failed to load plugin '{}'",
							annotationData.memberName,
							e,
						)
					}
				}
			}
		}
	}

	override fun isModInstalled(id: String): Boolean = ModList.get().isLoaded(id)
}
