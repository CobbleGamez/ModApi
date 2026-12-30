package com.cobblegamez.common.client.network

import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.world.item.ItemStack
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The custom items the current server sent, each with an id of its own, and its pages about items. Recipe viewer integrations listen for
 * changes; everything is cleared when the player leaves the server. A listener that fails is logged and doesn't stop the others.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
object ItemGuideCache {
	private val logger: Logger = LoggerFactory.getLogger(ItemGuideCache::class.java)

	private const val ITEM_ID_KEY: String = "cobblegamez:item_id"

	@Volatile
	private var items: List<ItemStack> = emptyList()

	@Volatile
	private var pages: List<ItemGuidePage> = emptyList()

	private val listeners: MutableList<() -> Unit> = CopyOnWriteArrayList()

	fun items(): List<ItemStack> = items

	fun pages(): List<ItemGuidePage> = pages

	fun receive(payload: ItemGuidePayload) {
		items = payload.items.filter { itemIdOf(it) != null }.distinctBy(::itemIdOf)
		pages = payload.pages
		ItemGuideBaseItems.remember(items.map(ItemStack::getItem))
		notifyListeners()
	}

	fun clear() {
		if (items.isEmpty() && pages.isEmpty()) return
		items = emptyList()
		pages = emptyList()
		notifyListeners()
	}

	private fun notifyListeners() {
		listeners.forEach { listener: () -> Unit ->
			try {
				listener()
			} catch (ex: RuntimeException) {
				logger.error("A recipe viewer could not show the {} items of the server", items.size, ex)
			} catch (ex: LinkageError) {
				logger.error("A recipe viewer could not show the {} items of the server", items.size, ex)
			}
		}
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
