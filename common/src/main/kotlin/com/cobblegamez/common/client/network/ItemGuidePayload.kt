package com.cobblegamez.common.client.network

import com.cobblegamez.common.modResource
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.item.ItemStack

/**
 * The server's list of custom items with how to obtain them, sent on join. The wire format must match the server's
 * copy of this payload in CobbleGameZ.
 *
 * @author MeAlam
 * @since December 15, 2026
 */
data class ItemGuidePayload(val entries: List<ItemGuideEntry>) : CustomPacketPayload {
	override fun type(): CustomPacketPayload.Type<ItemGuidePayload> = TYPE

	companion object {
		private const val MAX_ENTRIES: Int = 4096
		private const val MAX_LINES: Int = 32

		@JvmField
		val TYPE: CustomPacketPayload.Type<ItemGuidePayload> = CustomPacketPayload.Type(modResource("item_guide"))

		@JvmField
		val CODEC: StreamCodec<RegistryFriendlyByteBuf, ItemGuidePayload> = StreamCodec.of(::write, ::read)

		private fun write(buf: RegistryFriendlyByteBuf, payload: ItemGuidePayload) {
			val entries: List<ItemGuideEntry> = payload.entries.take(MAX_ENTRIES)
			buf.writeVarInt(entries.size)
			entries.forEach { entry: ItemGuideEntry ->
				ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, entry.stack)
				val lines: List<String> = entry.obtainInfo.take(MAX_LINES)
				buf.writeVarInt(lines.size)
				lines.forEach(buf::writeUtf)
			}
		}

		private fun read(buf: RegistryFriendlyByteBuf): ItemGuidePayload {
			val size: Int = buf.readVarInt().coerceIn(0, MAX_ENTRIES)
			val entries: List<ItemGuideEntry> = List(size) {
				val stack: ItemStack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)
				val lines: List<String> = List(buf.readVarInt().coerceIn(0, MAX_LINES)) { buf.readUtf() }
				ItemGuideEntry(stack, lines)
			}
			return ItemGuidePayload(entries)
		}
	}
}
