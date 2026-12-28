package cn.erhio.unlit_stellaris.compat.jei.category;

import cn.erhio.unlit_stellaris.api.client.lang.StTranKeys;
import cn.erhio.unlit_stellaris.common.block.pit_kiln.PitKilnBlockEntity;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnBatchRecipe;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.unlit_stellaris.common.register.item.StPotteryItems;
import cn.erhio.unlit_stellaris.compat.jei.api.JeiRecipeType;
import lombok.Getter;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/** 上排展示单件转化, 下排展示整窑共用的燃料 */
public class PitKilnCategory implements IRecipeCategory<RecipeHolder<PitKilnRecipe>> {
	@Getter
	private final IDrawable icon;

	/** 坑窑没有方块物品, 使用陶罐作图标 */
	public PitKilnCategory(IGuiHelper helper) {
		icon = helper.createDrawableItemStack(StPotteryItems.CERAMIC_POT.asStack());
	}

	/** 坑窑配方分类 */
	@Override
	public RecipeType<RecipeHolder<PitKilnRecipe>> getRecipeType() {
		return JeiRecipeType.PIT_KILN;
	}

	/** 使用坑窑方块名称 */
	@Override
	public Component getTitle() {
		return FunctionalBlocks.PIT_KILN.get().getName();
	}

	/** 留出整窑燃料说明的宽度 */
	@Override
	public int getWidth() {
		return 150;
	}

	/** 两排槽位与说明文字的总高度 */
	@Override
	public int getHeight() {
		return 68;
	}

	/** 根据单件配方定位同步到客户端的整窑方案 */
	@Nullable
	private PitKilnBatchRecipe batch(RecipeHolder<PitKilnRecipe> holder) {
		Level level = Minecraft.getInstance().level;
		return level == null ? null : PitKilnBatchRecipe.find(level, holder.value().getBatchId());
	}

	/** 铺底材料, 燃料和点火工具均按方案轮换显示 */
	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PitKilnRecipe> holder, IFocusGroup focuses) {
		PitKilnBatchRecipe batch = batch(holder);
		if (batch == null) {
			return;
		}
		builder.addSlot(RecipeIngredientRole.INPUT, 42, 4).setStandardSlotBackground().addIngredients(holder.value().getIngredient());
		builder.addSlot(RecipeIngredientRole.OUTPUT, 92, 4).setOutputSlotBackground().addItemStack(holder.value().getResult());
		builder.addSlot(RecipeIngredientRole.INPUT, 42, 31).setStandardSlotBackground().addItemStacks(Arrays.asList(batch.getBedding().getItems()));
		builder.addSlot(RecipeIngredientRole.INPUT, 92, 31).setStandardSlotBackground().addItemStacks(Arrays.asList(batch.getFuel().getItems()));
		builder.addSlot(RecipeIngredientRole.CATALYST, 122, 31).setStandardSlotBackground().addIngredients(batch.getIgniter());
	}

	/** 区分单件产出与整窑消耗 */
	@Override
	public void draw(RecipeHolder<PitKilnRecipe> recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
		graphics.drawString(Minecraft.getInstance().font, "→", 71, 8, 0xFF404040, false);
		graphics.drawString(Minecraft.getInstance().font, "+", 72, 35, 0xFF404040, false);
		PitKilnBatchRecipe rules = batch(recipe);
		if (rules == null) {
			return;
		}
		Component batch = Component.translatable(
				StTranKeys.langKey("pit_kiln", "batch"),
				PitKilnBlockEntity.CAPACITY,
				(rules.getTime() + 19L) / 20,
				rules.getPeakTemperature()
		);
		int x = (getWidth() - Minecraft.getInstance().font.width(batch)) / 2;
		graphics.drawString(Minecraft.getInstance().font, batch, x, 55, 0xFF404040, false);
	}
}