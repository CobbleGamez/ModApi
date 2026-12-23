package com.cobblegamez.common.client.network

import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * Remembers which base items servers used for their custom items, in `config/cobblegamez/jei_base_items.txt`. Recipe
 * viewers register their subtype rules before the server's item list arrives, so they read this file to know which
 * items to split up; a base item seen for the first time is split from the next join on. When the list is full the
 * items seen longest ago are dropped first. New items are written on Minecraft's IO threads, which finish their work
 * before the game closes.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
object ItemGuideBaseItems {
	private val logger: Logger = LoggerFactory.getLogger(ItemGuideBaseItems::class.java)

	private const val MAX_ITEMS: Int = 1024

	private val file: Path
		get() = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("cobblegamez").resolve("jei_base_items.txt")

	@Synchronized
	fun load(): Set<Item> {
		val path: Path = file
		if (!Files.exists(path)) return emptySet()
		return try {
			Files.readAllLines(path, StandardCharsets.UTF_8)
				.mapNotNull { line: String -> ResourceLocation.tryParse(line.trim()) }
				.map { id: ResourceLocation -> BuiltInRegistries.ITEM.get(id) }
				.filter { item: Item -> item != Items.AIR }
				.toSet()
		} catch (ex: IOException) {
			logger.warn("Could not read {}", path, ex)
			emptySet()
		}
	}

	fun remember(items: Collection<Item>) {
		Util.ioPool().execute { write(items) }
	}

	@Synchronized
	private fun write(items: Collection<Item>) {
		val known: Set<Item> = load()
		if (known.containsAll(items)) return
		val all: List<Item> = ((known - items.toSet()) + items).toList().takeLast(MAX_ITEMS)
		val path: Path = file
		try {
			Files.createDirectories(path.parent)
			Files.write(path, all.map { BuiltInRegistries.ITEM.getKey(it).toString() }, StandardCharsets.UTF_8)
		} catch (ex: IOException) {
			logger.warn("Could not write {}", path, ex)
		}
	}
}
