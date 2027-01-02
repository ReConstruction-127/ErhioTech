package cn.erhio.stellaris.compat.jei.category;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.block.pit_kiln.PitKilnBlockEntity;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitKilnBatchRecipe;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.stellaris.common.register.StRecipeTypes;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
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
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * 上排展示单件转化, 下排展示整窑共用的燃料
 */
public class PitKilnCategory extends ModularUIRecipeCategory<RecipeHolder<PitKilnRecipe>> {
	/**
	 * 留出整窑燃料说明的宽度
	 */
	private static final int WIDTH = 150;

	/**
	 * 两排槽位与说明文字的总高度
	 */
	private static final int HEIGHT = 68;

	@Getter
	private final IDrawable icon;

	/**
	 * 坑窑没有方块物品, 使用泥土作图标
	 */
	public PitKilnCategory(IGuiHelper helper) {
		super(PitKilnCategory::createUI);
		icon = helper.createDrawableItemStack(Items.DIRT.getDefaultInstance());
	}

	/**
	 * 坑窑配方分类
	 */
	@Override
	public RecipeType<RecipeHolder<PitKilnRecipe>> getRecipeType() {
		return StRecipeTypes.PIT_KILN.getJeiType();
	}

	/**
	 * 使用坑窑方块名称
	 */
	@Override
	public Component getTitle() {
		return FunctionalBlocks.PIT_KILN.get().getName();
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
	 * 根据单件配方定位同步到客户端的整窑方案
	 */
	@Nullable
	private static PitKilnBatchRecipe batch(RecipeHolder<PitKilnRecipe> holder) {
		Level level = Minecraft.getInstance().level;
		return level == null ? null : PitKilnBatchRecipe.find(level, holder.value().getBatchId());
	}

	/**
	 * 铺底材料, 燃料和点火工具均按方案轮换显示
	 */
	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PitKilnRecipe> holder, IFocusGroup focuses) {
		PitKilnBatchRecipe batch = batch(holder);
		if (batch == null) {
			return;
		}
		builder.addSlot(RecipeIngredientRole.INPUT, 42, 4).setStandardSlotBackground().addIngredients(holder.value().getIngredient());
		builder.addSlot(RecipeIngredientRole.OUTPUT, 92, 4).setStandardSlotBackground().addItemStack(holder.value().getResult());
		builder.addSlot(RecipeIngredientRole.INPUT, 42, 31).setStandardSlotBackground().addItemStacks(Arrays.asList(batch.getBedding().getItems()));
		builder.addSlot(RecipeIngredientRole.INPUT, 92, 31).setStandardSlotBackground().addItemStacks(Arrays.asList(batch.getFuel().getItems()));
		builder.addSlot(RecipeIngredientRole.CATALYST, 122, 31).setStandardSlotBackground().addIngredients(batch.getIgniter());
	}

	/**
	 * 放置两排槽位之间的连接符号与整窑方案说明
	 *
	 * @param holder 坑窑配方条目
	 * @return 配方页的 LDLib2 界面
	 */
	private static ModularUI createUI(RecipeHolder<PitKilnRecipe> holder) {
		UIElement root = new UIElement();
		root.layout((layout) -> {
			layout.width(WIDTH);
			layout.height(HEIGHT);
		});
		root.addChild(label(Component.literal("→"), 71, 8, 20, Horizontal.LEFT));
		root.addChild(label(Component.literal("+"), 72, 35, 20, Horizontal.LEFT));
		PitKilnBatchRecipe rules = batch(holder);
		if (rules != null) {
			Component batch = Component.translatable(
					StTranKeys.PIT_KILN_BATCH,
					PitKilnBlockEntity.CAPACITY,
					(rules.getTime() + 19L) / 20,
					rules.getPeakTemperature()
			);
			root.addChild(label(batch, 0, 55, WIDTH, Horizontal.CENTER));
		}
		return ModularUI.of(UI.of(root));
	}

	/**
	 * 在配方页指定位置创建单行文字
	 *
	 * @param text  显示的文字
	 * @param left  文字左边缘
	 * @param top   文字上边缘
	 * @param width 文字可用的宽度
	 * @param align 文字在可用宽度内的水平对齐
	 * @return 文字标签
	 */
	private static Label label(Component text, int left, int top, int width, Horizontal align) {
		Label label = new Label();
		label.setText(text);
		label.layout((layout) -> {
			layout.positionType(TaffyPosition.ABSOLUTE);
			layout.left(left);
			layout.top(top);
			layout.width(width);
			layout.height(9);
		});
		label.textStyle((style) -> {
			style.fontSize(9.0F);
			style.textColor(0xFF404040);
			style.textShadow(false);
			style.textAlignHorizontal(align);
		});
		return label;
	}
}