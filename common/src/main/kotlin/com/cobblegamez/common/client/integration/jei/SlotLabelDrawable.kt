package com.cobblegamez.common.client.integration.jei

import com.cobblegamez.common.client.integration.PageText
import mezz.jei.api.gui.drawable.IDrawable
import net.minecraft.client.gui.GuiGraphics

/**
 * The label of a slot, drawn by [PageText], as the overlay of a JEI slot.
 *
 * @author MeAlam
 * @since December 30, 2026
 */
class SlotLabelDrawable(private val text: String) : IDrawable {
	override fun getWidth(): Int = PageText.ITEM_SIZE

	override fun getHeight(): Int = PageText.ITEM_SIZE

	override fun draw(guiGraphics: GuiGraphics, xOffset: Int, yOffset: Int): Unit = PageText.drawLabel(guiGraphics, text, xOffset, yOffset)
}
