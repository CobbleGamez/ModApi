package com.cobblegamez.common.client.integration.jei

import com.cobblegamez.common.client.integration.PageText
import com.cobblegamez.common.client.network.ItemGuideArrow
import com.cobblegamez.common.client.network.ItemGuideKind
import com.cobblegamez.common.client.network.ItemGuidePage
import com.cobblegamez.common.client.network.ItemGuideSlot
import com.cobblegamez.common.client.network.ItemGuideSlotStyle
import com.cobblegamez.common.client.network.ItemGuideText
import com.cobblegamez.common.modResource
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.builder.IRecipeSlotBuilder
import mezz.jei.api.gui.drawable.IDrawable
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeIngredientRole
import mezz.jei.api.recipe.RecipeType
import mezz.jei.api.recipe.category.IRecipeCategory
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component

/**
 * The JEI tab of one [ItemGuideKind], which draws its pages.
 *
 * @author MeAlam
 * @since December 30, 2026
 */
class ItemGuideCategory(guiHelper: IGuiHelper, private val kind: ItemGuideKind) : IRecipeCategory<ItemGuidePage> {
	private val icon: IDrawable = guiHelper.createDrawableItemLike(kind.icon)

	override fun getRecipeType(): RecipeType<ItemGuidePage> = typeOf(kind)

	override fun getTitle(): Component = kind.title

	override fun getIcon(): IDrawable = icon

	override fun getWidth(): Int = ItemGuideKind.WIDTH

	override fun getHeight(): Int = kind.height

	override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: ItemGuidePage, focuses: IFocusGroup) {
		recipe.slots.forEach { slot: ItemGuideSlot ->
			val role: RecipeIngredientRole = when {
				slot.isOutput -> RecipeIngredientRole.OUTPUT
				slot.isInput -> RecipeIngredientRole.INPUT
				else -> RecipeIngredientRole.RENDER_ONLY
			}
			val drawn: IRecipeSlotBuilder = builder.addSlot(role, slot.x, slot.y).addItemStack(slot.stack)
			when (slot.style) {
				ItemGuideSlotStyle.NORMAL -> drawn.setStandardSlotBackground()
				ItemGuideSlotStyle.LARGE -> drawn.setOutputSlotBackground()
				ItemGuideSlotStyle.BARE -> Unit
			}
			if (slot.label.isNotEmpty()) drawn.setOverlay(SlotLabelDrawable(slot.label), 0, 0)
			if (slot.isInput && slot.isOutput) builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStack(slot.stack)
		}
	}

	override fun createRecipeExtras(builder: IRecipeExtrasBuilder, recipe: ItemGuidePage, focuses: IFocusGroup): Unit = recipe.arrows.forEach { arrow: ItemGuideArrow ->
		builder.addRecipeArrow().setPosition(arrow.x, arrow.y)
	}

	override fun draw(recipe: ItemGuidePage, recipeSlotsView: IRecipeSlotsView, guiGraphics: GuiGraphics, mouseX: Double, mouseY: Double): Unit = recipe.texts.forEach { text: ItemGuideText -> PageText.draw(guiGraphics, text) }

	companion object {
		private val TYPES: Map<ItemGuideKind, RecipeType<ItemGuidePage>> = ItemGuideKind.entries.associateWith(::createType)

		fun typeOf(kind: ItemGuideKind): RecipeType<ItemGuidePage> = TYPES[kind] ?: createType(kind)

		private fun createType(kind: ItemGuideKind): RecipeType<ItemGuidePage> = RecipeType(modResource("item_guide/${kind.id}"), ItemGuidePage::class.java)
	}
}
