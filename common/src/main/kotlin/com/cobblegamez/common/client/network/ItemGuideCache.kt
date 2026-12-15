package com.cobblegamez.common.client.network

import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.world.item.ItemStack
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The custom items the current server sent. Recipe viewer integrations listen for changes; the list is cleared when
 * the player leaves the server.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
object ItemGuideCache {
	private const val ITEM_ID_KEY: String = "cobblegamez:item_id"

	@Volatile
	private var entries: List<ItemGuideEntry> = emptyList()

	private val listeners: MutableList<() -> Unit> = CopyOnWriteArrayList()

	fun entries(): List<ItemGuideEntry> = entries

	fun receive(payload: ItemGuidePayload) {
		entries = payload.entries.filter { !it.stack.isEmpty }
		ItemGuideBaseItems.remember(entries.map { it.stack.item })
		listeners.forEach { it() }
	}

	fun clear() {
		if (entries.isEmpty()) return
		entries = emptyList()
		listeners.forEach { it() }
	}

	fun onChange(listener: () -> Unit) {
		listeners += listener
	}

	fun itemIdOf(stack: ItemStack): String? {
		val tag: CompoundTag = stack.get(DataComponents.CUSTOM_DATA)?.copyTag() ?: return null
		if (!tag.contains(ITEM_ID_KEY, Tag.TAG_COMPOUND.toInt())) return null
		return tag.getCompound(ITEM_ID_KEY).getString("value").ifEmpty { null }
	}
}
