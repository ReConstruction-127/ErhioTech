package cn.erhio.stellaris.compat.jei.category;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.block.pit_kiln.PitSmelting;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitSmeltingRecipe;
import cn.erhio.stellaris.common.register.StRecipeTypes;
import cn.erhio.stellaris.common.register.item.StPotteryItems;
import cn.erhio.stellaris.common.register.item.StTools;
import cn.erhio.stellaris.tags.StItemTags;
import cn.erhio.stellaris.tags.StMaterialTags;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.integration.xei.jei.ModularUIRecipeCategory;
import lombok.Getter;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class PitSmeltingCategory extends ModularUIRecipeCategory<RecipeHolder<PitSmeltingRecipe>> {
	private static final int WIDTH = 158;
	private static final int HEIGHT = 86;
	private static final int COLUMNS = 4;
	private static final int TANK_X = 129;
	private static final int TANK_Y = 3;
	private static final int TANK_HEIGHT = 40;
	@Getter
	private final IDrawable icon;

	public PitSmeltingCategory(IGuiHelper helper) {
		super(PitSmeltingCategory::createUI);
		icon = helper.createDrawableItemStack(StPotteryItems.FIRED_CRUCIBLE.asStack());
	}

	@Override
	public RecipeType<RecipeHolder<PitSmeltingRecipe>> getRecipeType() {
		return StRecipeTypes.PIT_SMELTING.getJeiType();
	}

	@Override
	public Component getTitle() {
		return Component.translatable(StTranKeys.PIT_SMELTING_JEI_TITLE);
	}

	@Override
	public int getWidth() {
		return WIDTH;
	}

	@Override
	public int getHeight() {
		return HEIGHT;
	}

	// 原料单独索引，产物保留流体组件和实际用量
	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PitSmeltingRecipe> holder, IFocusGroup focuses) {
		List<SizedIngredient> inputs = holder.value().getInputs();
		int start = 47 - Math.min(inputs.size(), COLUMNS) * 10;
		for (int i = 0; i < inputs.size(); i++) {
			builder.addSlot(RecipeIngredientRole.INPUT, start + i % COLUMNS * 20, 7)
					.setStandardSlotBackground().addItemStacks(Arrays.asList(inputs.get(i).getItems()));
		}
		fuel(builder, 5, PitSmelting.BEDDING_COUNT, StTranKeys.PIT_SMELTING_JEI_BASE);
		builder.addSlot(RecipeIngredientRole.CATALYST, 27, 33).setStandardSlotBackground()
				.addItemStack(StPotteryItems.FIRED_CRUCIBLE.asStack());
		fuel(builder, 49, PitSmelting.FUEL_COUNT, StTranKeys.PIT_SMELTING_JEI_TOP);
		builder.addSlot(RecipeIngredientRole.CATALYST, 71, 33).setStandardSlotBackground()
				.addItemStack(StPotteryItems.FIRED_TUYERE.asStack());
		Ingredient igniters = CompoundIngredient.of(Ingredient.of(StTools.FIRE_DRILL.get(), Items.FLINT_AND_STEEL),
				Ingredient.of(StMaterialTags.FLINTS));
		builder.addSlot(RecipeIngredientRole.CATALYST, 93, 33).setStandardSlotBackground()
				.addIngredients(igniters).addRichTooltipCallback((view, tooltip) -> {
					if (view.getDisplayedItemStack().orElse(ItemStack.EMPTY).is(StMaterialTags.FLINTS)) {
						tooltip.add(Component.translatable(StTranKeys.PIT_SMELTING_JEI_FLINTS).withStyle(ChatFormatting.GOLD));
					}
				});
		FluidStack result = holder.value().getResult();
		builder.addSlot(RecipeIngredientRole.OUTPUT, TANK_X, TANK_Y)
				.setFluidRenderer(PitSmelting.CAPACITY, true, 16, TANK_HEIGHT)
				.addFluidStack(result.getFluid(), result.getAmount(), result.getComponentsPatch());
	}

	private static void fuel(IRecipeLayoutBuilder builder, int x, int count, String key) {
		SizedIngredient fuel = SizedIngredient.of(StItemTags.PIT_SMELTING_FUELS, count);
		builder.addSlot(RecipeIngredientRole.INPUT, x, 33).setStandardSlotBackground()
				.addItemStacks(Arrays.asList(fuel.getItems()))
				.addRichTooltipCallback((view, tooltip) -> {
					tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GOLD));
				});
	}

	// 超过一排的原料交给 JEI 滚动网格，燃料留在下排
	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<PitSmeltingRecipe> holder, IFocusGroup focuses) {
		super.createRecipeExtras(builder, holder, focuses);
		int count = holder.value().getInputs().size();
		if (count > COLUMNS) {
			builder.addScrollGridWidget(builder.getRecipeSlots().getSlots(RecipeIngredientRole.INPUT).subList(0, count),
					COLUMNS, 1).setPosition(2, 6);
		}
		builder.addAnimatedRecipeArrowWidget(60).setPosition(94, 7);
	}

	@Override
	public void draw(RecipeHolder<PitSmeltingRecipe> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
		PitSmeltingRecipe recipe = holder.value();
		Font font = Minecraft.getInstance().font;
		int bottom = TANK_Y + TANK_HEIGHT;
		graphics.fill(TANK_X - 1, TANK_Y - 1, TANK_X + 17, bottom + 1, 0xFFFFFFFF);
		graphics.fill(TANK_X - 1, TANK_Y - 1, TANK_X + 16, bottom, 0xFF373737);
		graphics.fill(TANK_X, TANK_Y, TANK_X + 16, bottom, 0xFF8B8B8B);
		for (int i = 1; i < 4; i++) {
			int y = bottom - i * TANK_HEIGHT / 4;
			graphics.fill(TANK_X + 18, y, TANK_X + 21, y + 1, 0xFF595959);
		}
		String amount = recipe.getResult().getAmount() + " mB";
		graphics.drawString(font, amount, TANK_X + 8 - font.width(amount) / 2, 47, 0xFF38332B, false);
		graphics.fill(4, 58, WIDTH - 4, 59, 0xFF999999);
		line(graphics, font, Component.translatable(StTranKeys.PIT_SMELTING_JEI_HOLD,
				recipe.getTemperature(), seconds(recipe.getTime())), 62, 0xFF803814);
		line(graphics, font, Component.translatable(StTranKeys.PIT_SMELTING_JEI_THERMAL,
				seconds(recipe.getBurnTime()), recipe.getFreezingPoint()), 74, 0xFF38332B);
		graphics.flush();
	}

	private static String seconds(int ticks) {
		return BigDecimal.valueOf(ticks)
				.divide(BigDecimal.valueOf(20))
				.toPlainString();
	}

	private static void line(GuiGraphics graphics, Font font, Component text, int y, int color) {
		int width = font.width(text);
		float scale = Math.min(1.0F, (WIDTH - 4.0F) / Math.max(1, width));
		graphics.pose().pushPose();
		graphics.pose().translate(WIDTH / 2.0F, y, 0.0F);
		graphics.pose().scale(scale, scale, 1.0F);
		graphics.drawString(font, text, -width / 2, 0, color, false);
		graphics.pose().popPose();
	}

	private static ModularUI createUI(RecipeHolder<PitSmeltingRecipe> holder) {
		UIElement root = new UIElement();
		root.layout((layout) -> {
			layout.width(WIDTH);
			layout.height(HEIGHT);
		});
		return ModularUI.of(UI.of(root));
	}
}