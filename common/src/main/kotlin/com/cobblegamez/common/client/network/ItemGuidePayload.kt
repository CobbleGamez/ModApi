package com.cobblegamez.common.client.network

import com.cobblegamez.common.modResource
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.item.ItemStack

/**
 * The server's list of custom items with how to obtain them, sent on join. The wire format must match the server's
 * copy of this payload in CobbleGameZ. Entries and lines above the limits are read and dropped, so the rest of the
 * packet stays readable.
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
			val entries: List<ItemGuideEntry> = readList(buf, MAX_ENTRIES) {
				val stack: ItemStack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)
				ItemGuideEntry(stack, readList(buf, MAX_LINES) { buf.readUtf() })
			}
			return ItemGuidePayload(entries)
		}

		private fun <T> readList(buf: RegistryFriendlyByteBuf, limit: Int, readElement: () -> T): List<T> {
			val size: Int = buf.readVarInt()
			val kept: List<T> = List(size.coerceIn(0, limit)) { readElement() }
			repeat(size - kept.size) { readElement() }
			return kept
		}
	}
}
