package cn.erhio.stellaris.compat.jei.category.processing;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.stellaris.common.register.StDataComponents;
import cn.erhio.stellaris.common.register.StRecipeTypes;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.stellaris.common.register.item.StPotteryItems;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.integration.xei.jei.ModularUIRecipeCategory;
import lombok.Getter;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import java.util.ArrayList;
import java.util.List;

/**
 * 手工与木槽加工分类
 */
public class ProcessingCategory extends ModularUIRecipeCategory<RecipeHolder<ProcessingRecipe>> {
	/**
	 * 配方页宽度
	 */
	private static final int WIDTH = 178;

	/**
	 * 配方页高度
	 */
	private static final int HEIGHT = 72;

	@Getter
	private final IDrawable icon;

	/**
	 * 以木槽物品作为分类图标
	 */
	public ProcessingCategory(IGuiHelper helper) {
		super(ProcessingCategory::createUI);
		icon = helper.createDrawableItemStack(FunctionalBlocks.WOODEN_TROUGH.asStack());
	}

	/**
	 * 关联手工与木槽加工分类
	 */
	@Override
	public RecipeType<RecipeHolder<ProcessingRecipe>> getRecipeType() {
		return StRecipeTypes.PROCESSING.getJeiType();
	}

	/**
	 * 手工和浸泡共用分类名
	 */
	@Override
	public Component getTitle() {
		return Component.translatable(StTranKeys.PROCESSING_TITLE);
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

	static final int ROW = 18;

	// 下排左侧展示注液容器, 右侧展示产出流体
	static final int LIQUID_ROW = 52;
	static final int FLUID_CENTER = 150;

	// 主行只排列操作和固体产物, 末列预留双产物宽度
	private static final int[] FOUR_COLUMNS = {19, 59, 99, 150};
	private static final int[] FIVE_COLUMNS = {19, 50, 81, 112, 155};

	/**
	 * 按实际操作次序放置可查询的原生槽位
	 */
	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ProcessingRecipe> holder, IFocusGroup focuses) {
		ProcessingRecipe recipe = holder.value();
		List<FluidStack> fluids = displayFluids(recipe);
		List<ItemStack> inputs = inputs(recipe, fluids);
		switch (recipe.getAction()) {
			case "trough" -> trough(builder, recipe, inputs, fluids);
			case "boil" -> {
				bath(builder, recipe, fluids, 20);
				slot(builder, RecipeIngredientRole.INPUT, 60).addItemStacks(inputs);
				slot(builder, RecipeIngredientRole.CATALYST, 100).addItemStack(new ItemStack(Items.CAMPFIRE));
				slot(builder, RecipeIngredientRole.OUTPUT, 137).addItemStack(recipe.getResult());
				slot(builder, RecipeIngredientRole.OUTPUT, 157).addIngredients(recipe.getIngredient());
			}
			case "strip" -> {
				tool(builder, recipe, 31);
				slot(builder, RecipeIngredientRole.INPUT, 89).addItemStacks(inputs);
				outputs(builder, recipe, 147);
			}
			default -> {
				if (!recipe.getTool().isEmpty()) {
					tool(builder, recipe, 21);
				}
				boolean single = recipe.getTool().isEmpty();
				hand(slot(builder, RecipeIngredientRole.INPUT, single ? 40 : 59), single).addItemStacks(inputs);
				slot(builder, RecipeIngredientRole.CATALYST, 97).addItemStack(new ItemStack(Items.STONE));
				outputs(builder, recipe, 146);
			}
		}
	}

	/**
	 * JEI 只接受非空源流体，排除标签中的流动态
	 */
	static List<FluidStack> displayFluids(ProcessingRecipe recipe) {
		List<FluidStack> fluids = new ArrayList<>();
		for (FluidStack stack : recipe.getBath().getStacks()) {
			Fluid fluid = stack.getFluid();
			if (!stack.isEmpty() && fluid.isSource(fluid.defaultFluidState())) {
				fluids.add(stack);
			}
		}
		return fluids;
	}

	/**
     * 剥皮排除已去皮的木头, 煮灰展示装液后的罐
     */
	private static List<ItemStack> inputs(ProcessingRecipe recipe, List<FluidStack> fluids) {
		List<ItemStack> inputs = new ArrayList<>();
		for (ItemStack stack : recipe.getIngredient().getItems()) {
			if (recipe.getAction().equals("strip") && BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().startsWith("stripped_")) {
				continue;
			}
			if (recipe.getAction().equals("boil")) {
				for (FluidStack fluid : fluids) {
					ItemStack copy = stack.copyWithCount(recipe.getCount());
					copy.set(StDataComponents.FLUID, SimpleFluidContent.copyOf(fluid.copyWithAmount(recipe.getAmount())));
					inputs.add(copy);
				}
			} else {
				inputs.add(stack.copyWithCount(recipe.getCount()));
			}
		}
		return inputs;
	}

	/**
     * 先注液再投料, 筛子在浸取结束后使用
     */
	private static void trough(IRecipeLayoutBuilder builder, ProcessingRecipe recipe, List<ItemStack> inputs, List<FluidStack> fluids) {
		int[] x = columns(recipe);
		bath(builder, recipe, fluids, x[0]);
		List<ItemStack> containers = new ArrayList<>();
		for (FluidStack fluid : fluids) {
			if (fluid.getFluid().getBucket() != Items.AIR && fluid.getComponentsPatch().isEmpty()) {
				containers.add(new ItemStack(fluid.getFluid().getBucket()));
			}
			for (ItemStack pot : List.of(StPotteryItems.CERAMIC_POT.asStack(), StPotteryItems.GLAZED_POT.asStack())) {
				pot.set(StDataComponents.FLUID, SimpleFluidContent.copyOf(fluid.copyWithAmount(1000)));
				containers.add(pot);
			}
		}
		if (!containers.isEmpty()) {
			builder.addSlot(RecipeIngredientRole.CATALYST, x[0] - 8, LIQUID_ROW).setStandardSlotBackground().addItemStacks(containers);
		}
		dropped(slot(builder, RecipeIngredientRole.INPUT, x[1])).addItemStacks(inputs);
		boolean material = recipe.getTime() == 0 && !recipe.getTool().isEmpty();
		if (material) {
			dropped(slot(builder, RecipeIngredientRole.INPUT, x[2])).addItemStack(recipe.getTool());
		} else if (!recipe.getTool().isEmpty()) {
			tool(builder, recipe, x[3]);
		}
		slot(builder, RecipeIngredientRole.CATALYST, x[material ? 3 : 2]).addItemStack(FunctionalBlocks.WOODEN_TROUGH.asStack());
		outputs(builder, recipe, x[x.length - 1]);
		if (recipe.getLiquid() != Fluids.EMPTY) {
			builder.addSlot(RecipeIngredientRole.OUTPUT, FLUID_CENTER - 8, LIQUID_ROW).setStandardSlotBackground()
					.setFluidRenderer(1000, false, 16, 16).addFluidStack(recipe.getLiquid(), recipe.getAmount());
			if (recipe.getAmount() == 1000 && recipe.getLiquid().getBucket() != Items.AIR) {
				// 桶装液体仅用于反查配方
				builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
						.addItemStack(new ItemStack(recipe.getLiquid().getBucket()));
			}
		}
	}

	/**
	 * 调釉辅料或过滤工具单独占用一列
	 */
	static int[] columns(ProcessingRecipe recipe) {
		return recipe.getTool().isEmpty() ? FOUR_COLUMNS : FIVE_COLUMNS;
	}

	/**
     * 所有槽位按中心对齐并使用普通边框
     */
	private static IRecipeSlotBuilder slot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int center) {
		return builder.addSlot(role, center - 8, ROW).setStandardSlotBackground();
	}

	/**
	 * 同一槽位轮换展示流体条件提供的候选
	 */
	private static void bath(IRecipeLayoutBuilder builder, ProcessingRecipe recipe, List<FluidStack> fluids, int center) {
		IRecipeSlotBuilder input = slot(builder, RecipeIngredientRole.INPUT, center);
		input.setFluidRenderer(1000, false, 16, 16);
		for (FluidStack fluid : fluids) {
			input.addFluidStack(fluid.getFluid(), recipe.getAmount(), fluid.getComponentsPatch());
		}
	}

	/**
     * 液面按一桶容量显示, 悬停可查完整名称和用量
     */
	private static void liquid(IRecipeLayoutBuilder builder, Fluid fluid, int amount, int center, RecipeIngredientRole role) {
		slot(builder, role, center).setFluidRenderer(1000, false, 16, 16).addFluidStack(fluid, amount);
	}

	/**
     * 可损耗工具与一次性材料使用不同配方角色
     */
	private static void tool(IRecipeLayoutBuilder builder, ProcessingRecipe recipe, int center) {
		ItemStack tool = recipe.getTool();
		if (!tool.isEmpty()) {
			RecipeIngredientRole role = tool.isDamageableItem() ? RecipeIngredientRole.CATALYST : RecipeIngredientRole.INPUT;
			hand(slot(builder, role, center), true).addItemStack(tool);
		}
	}

	/**
	 * 标明需要丢入木槽的原料
	 */
	private static IRecipeSlotBuilder dropped(IRecipeSlotBuilder slot) {
		return slot.addRichTooltipCallback((view, tooltip) -> {
			tooltip.add(Component.translatable(StTranKeys.PROCESSING_DROP_TROUGH).withStyle(ChatFormatting.GOLD));
		});
	}

	/**
     * 悬停时明确当前材料应放入哪只手
     */
	private static IRecipeSlotBuilder hand(IRecipeSlotBuilder slot, boolean main) {
		String key = main ? StTranKeys.PROCESSING_HOLD_MAIN : StTranKeys.PROCESSING_HOLD_OFF;
		return slot.addRichTooltipCallback((view, tooltip) -> {
			tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GOLD));
		});
	}

	/**
	 * 双产物以组中心向两侧各偏移半个槽距, 箭头以首槽为准
	 */
	static int outputOffset(ProcessingRecipe recipe) {
		return recipe.getSecondary().isEmpty() ? 0 : 10;
	}

	/** 同时取得的主副产物并排显示 */
	private static void outputs(IRecipeLayoutBuilder builder, ProcessingRecipe recipe, int center) {
		int offset = outputOffset(recipe);
		slot(builder, RecipeIngredientRole.OUTPUT, center - offset).addItemStack(recipe.getResult());
		if (offset > 0) {
			slot(builder, RecipeIngredientRole.OUTPUT, center + offset).addItemStack(recipe.getSecondary());
		}
	}

	/**
	 * 用标签元素展示各槽位旁的操作说明
	 *
	 * @param holder 加工配方条目
	 * @return 配方页的 LDLib2 界面
	 */
	private static ModularUI createUI(RecipeHolder<ProcessingRecipe> holder) {
		UIElement root = new ProcessingInfoElement(holder.value(), displayFluids(holder.value()));
		root.layout((layout) -> {
			layout.width(WIDTH);
			layout.height(HEIGHT);
		});
		return ModularUI.of(UI.of(root));
	}
}