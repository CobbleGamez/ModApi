package com.cobblegamez.common.client.network

import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items

/**
 * The tabs that the server's pages about items are in: the [id] the server uses, the [icon] of the tab and the [height] of its pages. The
 * name of the tab has the lang key that EMI expects.
 *
 * @author MeAlam
 * @since December 30, 2026
 */
enum class ItemGuideKind(val id: String, val icon: Item, val height: Int) {
	COLLECTION("collection", Items.BOOKSHELF, 62),
	TIER("tier", Items.SMITHING_TABLE, 78),
	AUCTION_HOUSE("auction_house", Items.BELL, 54),
	LIVE_AUCTION("live_auction", Items.GOAT_HORN, 54),
	BAZAAR("bazaar", Items.EMERALD, 54),
	MERCHANT("merchant", Items.GOLD_INGOT, 54),
	;

	val title: Component
		get() = Component.translatable("emi.category.cobblegamez.item_guide.$id")

	companion object {
		const val WIDTH: Int = 180

		fun fromId(id: String): ItemGuideKind? = entries.firstOrNull { it.id == id }
	}
}
