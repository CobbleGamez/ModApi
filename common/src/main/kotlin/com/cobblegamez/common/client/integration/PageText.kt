package com.cobblegamez.common.client.integration

import com.cobblegamez.common.client.network.ItemGuideText
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

/**
 * Draws the texts of the server's pages, for every recipe viewer. The label of a slot goes in the bottom right corner of the item, where its
 * amount normally is. A text that is too wide is made smaller.
 *
 * @author MeAlam
 * @since December 30, 2026
 */
object PageText {
	const val ITEM_SIZE: Int = 16
	private const val LABEL_EDGE: Float = 17f
	private const val LABEL_COLOR: Int = 0xFFFFFF

	fun draw(graphics: GuiGraphics, text: ItemGuideText) {
		val scale: Float = scaleOf(text.text, text.maxWidth.toFloat())
		val left: Float = if (text.isCentered) text.x - widthOf(text.text) * scale / 2 else text.x.toFloat()
		draw(graphics, text.text, left, text.y + lineHeight() * (1 - scale) / 2, scale, text.color, false)
	}

	fun drawLabel(graphics: GuiGraphics, label: String, x: Int, y: Int) {
		val scale: Float = scaleOf(label, LABEL_EDGE)
		draw(graphics, label, x + LABEL_EDGE - widthOf(label) * scale, y + LABEL_EDGE - (lineHeight() - 1) * scale, scale, LABEL_COLOR, true)
	}

	private fun draw(graphics: GuiGraphics, text: String, x: Float, y: Float, scale: Float, color: Int, hasShadow: Boolean) {
		graphics.pose().pushPose()
		graphics.pose().translate(x, y, 0f)
		graphics.pose().scale(scale, scale, 1f)
		graphics.drawString(font(), text, 0, 0, color, hasShadow)
		graphics.pose().popPose()
	}

	private fun scaleOf(text: String, maxWidth: Float): Float = minOf(1f, maxWidth / widthOf(text).coerceAtLeast(1))

	private fun widthOf(text: String): Int = font().width(text)

	private fun lineHeight(): Int = font().lineHeight

	private fun font(): Font = Minecraft.getInstance().font
}
