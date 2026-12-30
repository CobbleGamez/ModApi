package com.cobblegamez.common.client.integration.emi

import com.cobblegamez.common.client.integration.PageText
import com.cobblegamez.common.client.network.ItemGuideArrow
import com.cobblegamez.common.client.network.ItemGuideKind
import com.cobblegamez.common.client.network.ItemGuidePage
import com.cobblegamez.common.client.network.ItemGuideSlot
import com.cobblegamez.common.client.network.ItemGuideSlotStyle
import com.cobblegamez.common.client.network.ItemGuideText
import com.cobblegamez.common.modResource
import dev.emi.emi.api.recipe.EmiRecipe
import dev.emi.emi.api.recipe.EmiRecipeCategory
import dev.emi.emi.api.render.EmiTexture
import dev.emi.emi.api.stack.EmiIngredient
import dev.emi.emi.api.stack.EmiStack
import dev.emi.emi.api.widget.WidgetHolder
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation

/**
 * One page of the server about an item in EMI. Its [number] sets its id apart from those of other pages.
 *
 * @author MeAlam
 * @since December 30, 2026
 */
class ItemGuideEmiRecipe(private val page: ItemGuidePage, private val category: EmiRecipeCategory, private val number: Int) : EmiRecipe {
	override fun getCategory(): EmiRecipeCategory = category

	override fun getId(): ResourceLocation = modResource("/item_guide/${page.kind.id}/$number")

	override fun getInputs(): List<EmiIngredient> = page.slots.filter(ItemGuideSlot::isInput).map { EmiStack.of(it.stack) }

	override fun getOutputs(): List<EmiStack> = page.slots.filter(ItemGuideSlot::isOutput).map { EmiStack.of(it.stack) }

	override fun getDisplayWidth(): Int = ItemGuideKind.WIDTH

	override fun getDisplayHeight(): Int = page.kind.height

	override fun supportsRecipeTree(): Boolean = false

	override fun addWidgets(widgets: WidgetHolder) {
		page.arrows.forEach { arrow: ItemGuideArrow -> widgets.addTexture(EmiTexture.EMPTY_ARROW, arrow.x, arrow.y) }
		widgets.addDrawable(0, 0, 0, 0) { graphics: GuiGraphics, _: Int, _: Int, _: Float -> page.texts.forEach { text: ItemGuideText -> PageText.draw(graphics, text) } }
		page.slots.forEach { slot: ItemGuideSlot ->
			val isLarge: Boolean = slot.style == ItemGuideSlotStyle.LARGE
			val border: Int = if (isLarge) LARGE_BORDER else NORMAL_BORDER
			widgets.addSlot(EmiStack.of(slot.stack), slot.x - border, slot.y - border).large(isLarge).drawBack(slot.style != ItemGuideSlotStyle.BARE)
			if (slot.label.isNotEmpty()) addLabel(widgets, slot)
		}
	}

	private fun addLabel(widgets: WidgetHolder, slot: ItemGuideSlot) {
		widgets.addDrawable(slot.x, slot.y, PageText.ITEM_SIZE, PageText.ITEM_SIZE) { graphics: GuiGraphics, _: Int, _: Int, _: Float ->
			graphics.pose().pushPose()
			graphics.pose().translate(0f, 0f, ABOVE_ITEMS)
			PageText.drawLabel(graphics, slot.label, 0, 0)
			graphics.pose().popPose()
		}
	}

	private companion object {
		const val ABOVE_ITEMS: Float = 200f
		const val NORMAL_BORDER: Int = 1
		const val LARGE_BORDER: Int = 5
	}
}
