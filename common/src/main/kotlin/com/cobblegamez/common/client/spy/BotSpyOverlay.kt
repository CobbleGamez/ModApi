package com.cobblegamez.common.client.spy

import com.cobblegamez.common.client.network.BotScreenPayload
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Draws the screen of the test bot you spy on (`/bot spy <name>`) over your HUD, like a read-only chest screen, with
 * the bot's last clicked slot highlighted. Only shown while the server sends [BotScreenPayload]s; it never takes
 * input. A drawing error is logged and hides the overlay instead of crashing the client.
 *
 * @author MeAlam
 * @since December 20, 2026
 */
object BotSpyOverlay {
	private const val TEXTURE_WIDTH: Int = 176
	private const val HEADER_HEIGHT: Int = 17
	private const val FOOTER_V: Int = 215
	private const val FOOTER_HEIGHT: Int = 7
	private const val SLOT_SIZE: Int = 18
	private const val SLOT_INSET: Int = 8
	private const val ROW_WIDTH: Int = 9
	private const val MAX_ROWS: Int = 6
	private const val LABEL_MARGIN: Int = 4
	private const val TITLE_Y: Int = 6
	private const val WHITE: Int = 0xFFFFFF
	private const val TITLE_COLOR: Int = 0x404040
	private const val HIGHLIGHT_COLOR: Int = 0x80FFFFFF.toInt()
	private val CHEST_TEXTURE: ResourceLocation = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png")
	private val logger: Logger = LoggerFactory.getLogger(BotSpyOverlay::class.java)

	@Volatile
	private var screen: BotScreenPayload? = null

	fun receive(payload: BotScreenPayload) {
		screen = if (payload.botName.isBlank()) null else payload
	}

	fun clear() {
		screen = null
	}

	fun render(graphics: GuiGraphics) {
		val current: BotScreenPayload = screen ?: return
		try {
			draw(graphics, current)
		} catch (ex: RuntimeException) {
			logger.warn("Could not draw the screen of bot {}, hiding the spy overlay", current.botName, ex)
			screen = null
		}
	}

	private fun draw(graphics: GuiGraphics, current: BotScreenPayload) {
		val font: Font = Minecraft.getInstance().font
		val title: Component? = current.title
		val label: String = if (title == null) "Spying ${current.botName}: no screen open" else "Spying ${current.botName}"
		graphics.drawString(font, label, LABEL_MARGIN, LABEL_MARGIN, WHITE, true)
		if (title == null) return
		val slots: List<ItemStack> = current.slots.take(ROW_WIDTH * MAX_ROWS)
		val columns: Int = if (slots.size % ROW_WIDTH == 0) ROW_WIDTH else slots.size.coerceIn(1, ROW_WIDTH)
		val rows: Int = ((slots.size + columns - 1) / columns).coerceAtLeast(1)
		val bodyHeight: Int = rows * SLOT_SIZE + HEADER_HEIGHT
		val left: Int = (graphics.guiWidth() - TEXTURE_WIDTH) / 2
		val top: Int = (graphics.guiHeight() - bodyHeight - FOOTER_HEIGHT) / 2
		graphics.blit(CHEST_TEXTURE, left, top, 0, 0, TEXTURE_WIDTH, bodyHeight)
		graphics.blit(CHEST_TEXTURE, left, top + bodyHeight, 0, FOOTER_V, TEXTURE_WIDTH, FOOTER_HEIGHT)
		graphics.drawString(font, title, left + SLOT_INSET, top + TITLE_Y, TITLE_COLOR, false)
		slots.forEachIndexed { index: Int, stack: ItemStack ->
			val x: Int = left + SLOT_INSET + (index % columns) * SLOT_SIZE
			val y: Int = top + SLOT_SIZE + (index / columns) * SLOT_SIZE
			graphics.renderItem(stack, x, y)
			graphics.renderItemDecorations(font, stack, x, y)
			if (index == current.clickedSlot) {
				graphics.fill(x, y, x + SLOT_SIZE - 2, y + SLOT_SIZE - 2, HIGHLIGHT_COLOR)
			}
		}
	}
}
