package com.cobblegamez.common.client.network

import com.cobblegamez.common.modResource
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.item.ItemStack

/**
 * The server's custom items and its pages about items, sent on join. Equal stacks are sent once, and everything else refers to them by
 * number. The wire format must match the server's copy of this payload in CobbleGameZ. Everything above the limits, and pages of a kind
 * this version doesn't know, are read and dropped, so the rest of the packet stays readable. A client only reads it, so writing it does
 * nothing.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
data class ItemGuidePayload(val items: List<ItemStack>, val pages: List<ItemGuidePage>) : CustomPacketPayload {
	override fun type(): CustomPacketPayload.Type<ItemGuidePayload> = TYPE

	companion object {
		private const val MAX_STACKS: Int = 65536
		private const val MAX_ITEMS: Int = 4096
		private const val MAX_PAGES: Int = 32768
		private const val MAX_PARTS: Int = 64

		@JvmField
		val TYPE: CustomPacketPayload.Type<ItemGuidePayload> = CustomPacketPayload.Type(modResource("item_guide_layouts"))

		@JvmField
		val CODEC: StreamCodec<RegistryFriendlyByteBuf, ItemGuidePayload> = StreamCodec.of({ _: RegistryFriendlyByteBuf, _: ItemGuidePayload -> }, ::read)

		private fun read(buf: RegistryFriendlyByteBuf): ItemGuidePayload {
			val stacks: List<ItemStack> = readList(buf, MAX_STACKS) { ItemStack.OPTIONAL_STREAM_CODEC.decode(buf) }
			val items: List<ItemStack> = readList(buf, MAX_ITEMS) { readStack(buf, stacks) }.filterNot(ItemStack::isEmpty)
			return ItemGuidePayload(items, readList(buf, MAX_PAGES) { readPage(buf, stacks) }.filterNotNull())
		}

		private fun readPage(buf: RegistryFriendlyByteBuf, stacks: List<ItemStack>): ItemGuidePage? {
			val kind: ItemGuideKind? = ItemGuideKind.fromId(buf.readUtf())
			val slots: List<ItemGuideSlot> = readList(buf, MAX_PARTS) { readSlot(buf, stacks) }.filterNot { it.stack.isEmpty }
			val texts: List<ItemGuideText> = readList(buf, MAX_PARTS) { readText(buf) }
			val arrows: List<ItemGuideArrow> = readList(buf, MAX_PARTS) { ItemGuideArrow(x = buf.readVarInt(), y = buf.readVarInt()) }
			return kind?.let { ItemGuidePage(it, slots, texts, arrows) }
		}

		private fun readSlot(buf: RegistryFriendlyByteBuf, stacks: List<ItemStack>): ItemGuideSlot = ItemGuideSlot(
			x = buf.readVarInt(),
			y = buf.readVarInt(),
			stack = readStack(buf, stacks),
			label = buf.readUtf(),
			style = ItemGuideSlotStyle.entries.getOrElse(buf.readVarInt()) { ItemGuideSlotStyle.NORMAL },
			isInput = buf.readBoolean(),
			isOutput = buf.readBoolean(),
		)

		private fun readText(buf: RegistryFriendlyByteBuf): ItemGuideText = ItemGuideText(
			text = buf.readUtf(),
			x = buf.readVarInt(),
			y = buf.readVarInt(),
			maxWidth = buf.readVarInt(),
			color = buf.readInt(),
			isCentered = buf.readBoolean(),
		)

		private fun readStack(buf: RegistryFriendlyByteBuf, stacks: List<ItemStack>): ItemStack = stacks.getOrElse(buf.readVarInt()) { ItemStack.EMPTY }

		private fun <T> readList(buf: RegistryFriendlyByteBuf, limit: Int, readElement: () -> T): List<T> {
			val size: Int = buf.readVarInt()
			val kept: List<T> = List(size.coerceIn(0, limit)) { readElement() }
			repeat(size - kept.size) { readElement() }
			return kept
		}
	}
}
