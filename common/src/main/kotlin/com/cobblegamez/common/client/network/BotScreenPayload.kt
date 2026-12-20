package com.cobblegamez.common.client.network

import com.cobblegamez.common.ResourceLocations
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.item.ItemStack

/**
 * A test bot's screen, sent by the TestBots server mod to staff that run `/bot spy`: the bot's name, the open screen's
 * [title] (`null` when none is open), its [slots] and the slot the bot clicked last. A blank [botName] ends the spy
 * view. The wire format must match the server's copy of this payload in TestBots.
 *
 * @author MeAlam
 * @since December 20, 2026
 */
data class BotScreenPayload(val botName: String, val title: Component?, val slots: List<ItemStack>, val clickedSlot: Int) : CustomPacketPayload {
	override fun type(): CustomPacketPayload.Type<BotScreenPayload> = TYPE

	companion object {
		private const val MAX_SLOTS: Int = 256

		@JvmField
		val TYPE: CustomPacketPayload.Type<BotScreenPayload> = CustomPacketPayload.Type(ResourceLocations.of("testbots:bot_screen"))

		@JvmField
		val CODEC: StreamCodec<RegistryFriendlyByteBuf, BotScreenPayload> = StreamCodec.of(::write, ::read)

		private fun write(buf: RegistryFriendlyByteBuf, payload: BotScreenPayload) {
			buf.writeUtf(payload.botName)
			val title: Component? = payload.title
			buf.writeBoolean(title != null)
			if (title != null) {
				ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, title)
			}
			val slots: List<ItemStack> = payload.slots.take(MAX_SLOTS)
			buf.writeVarInt(slots.size)
			slots.forEach { stack: ItemStack -> ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack) }
			buf.writeInt(payload.clickedSlot)
		}

		private fun read(buf: RegistryFriendlyByteBuf): BotScreenPayload {
			val botName: String = buf.readUtf()
			val title: Component? = if (buf.readBoolean()) ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf) else null
			val slots: List<ItemStack> = List(buf.readVarInt().coerceIn(0, MAX_SLOTS)) { ItemStack.OPTIONAL_STREAM_CODEC.decode(buf) }
			return BotScreenPayload(botName, title, slots, buf.readInt())
		}
	}
}
