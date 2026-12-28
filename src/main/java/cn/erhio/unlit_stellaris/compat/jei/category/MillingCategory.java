package cn.erhio.unlit_stellaris.compat.jei.category;

import cn.erhio.unlit_stellaris.common.recipe.milling.MillingRecipe;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.unlit_stellaris.compat.jei.api.JeiRecipeType;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.integration.xei.jei.ModularUIRecipeCategory;
import dev.vfyjxf.taffy.style.TaffyPosition;
import lombok.Getter;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * 研磨配方分类
 */
public class MillingCategory extends ModularUIRecipeCategory<RecipeHolder<MillingRecipe>> {
	/**
	 * 配方页宽度
	 */
	private static final int WIDTH = 152;

	/**
	 * 配方页高度
	 */
	private static final int HEIGHT = 26;

	@Getter
	private final IDrawable icon;

	/**
	 * 以石磨物品作为分类图标
	 */
	public MillingCategory(IGuiHelper helper) {
		super(MillingCategory::createUI);
		icon = helper.createDrawableItemStack(FunctionalBlocks.STONE_MILL.asStack());
	}

	/**
	 * 关联研磨配方分类
	 */
	@Override
	public RecipeType<RecipeHolder<MillingRecipe>> getRecipeType() {
		return JeiRecipeType.MILLING;
	}

	/**
	 * 沿用石磨的本地化名称
	 */
	@Override
	public Component getTitle() {
		return FunctionalBlocks.STONE_MILL.get().getName();
	}

	/**
	 * 返回配方页宽度
	 */
	@Override
	public int getWidth() {
		return WIDTH;
	}

	/**
	 * 返回配方页高度
	 */
	@Override
	public int getHeight() {
		return HEIGHT;
	}

	/**
	 * 放置可轮换的原料与成品槽
	 */
	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MillingRecipe> holder, IFocusGroup focuses) {
		MillingRecipe recipe = holder.value();
		builder.addSlot(RecipeIngredientRole.INPUT, 36, 4).addIngredients(recipe.getIngredient());
		builder.addSlot(RecipeIngredientRole.OUTPUT, 100, 4).addItemStack(recipe.getResult()).setOutputSlotBackground();
	}

	/**
	 * 用箭头连接单次研磨的原料和产物
	 */
	private static ModularUI createUI(RecipeHolder<MillingRecipe> holder) {
		UIElement root = new UIElement();
		root.layout((layout) -> {
			layout.width(WIDTH);
			layout.height(HEIGHT);
		});
		root.addChild(label(Component.literal("→"), 7));
		return ModularUI.of(UI.of(root));
	}

	/**
	 * 在指定高度居中显示文字
	 */
	private static Label label(Component text, int top) {
		Label label = new Label();
		label.setText(text);
		label.layout((layout) -> {
			layout.positionType(TaffyPosition.ABSOLUTE);
			layout.left(0);
			layout.top(top);
			layout.width(WIDTH);
			layout.height(12);
		});
		label.textStyle((style) -> {
			style.fontSize(9.0F);
			style.textColor(0xFF38332B);
			style.textShadow(false);
			style.textAlignHorizontal(Horizontal.CENTER);
		});
		return label;
	}
}