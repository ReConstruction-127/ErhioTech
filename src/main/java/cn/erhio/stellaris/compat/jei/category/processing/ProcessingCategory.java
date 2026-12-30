package cn.erhio.stellaris.compat.jei.category.processing;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.stellaris.common.register.StDataComponents;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.stellaris.common.register.item.StPotteryItems;
import cn.erhio.stellaris.compat.jei.api.JeiRecipeType;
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
	private static final int HEIGHT = 68;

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
		return JeiRecipeType.PROCESSING;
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

    /**
     * 槽液槽位
     */
	static final int ROW = 18;

    /**
     * 槽液槽位
     */
	static final int[] MIX = {19, 65, 111, 159};
	static final int[] BATH = {19, 51, 83, 121, 159};
    /**
     * 过滤槽位
     */
    static final int[] FILTER = {19, 47, 75, 103, 131, 159};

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
			builder.addSlot(RecipeIngredientRole.CATALYST, x[0] - 8, 50).setStandardSlotBackground().addItemStacks(containers);
		}
		IRecipeSlotBuilder ingredient = slot(builder, RecipeIngredientRole.INPUT, x[1]);
		ingredient.addItemStacks(inputs);
		if (recipe.getTime() == 0) {
			if (!recipe.getTool().isEmpty()) {
				hand(ingredient, true);
				tool(builder, recipe, x[2]);
			}
			slot(builder, RecipeIngredientRole.CATALYST, x[x.length - 2]).addItemStack(FunctionalBlocks.WOODEN_TROUGH.asStack());
			outputs(builder, recipe, x[x.length - 1]);
			return;
		}
		slot(builder, RecipeIngredientRole.CATALYST, x[2]).addItemStack(FunctionalBlocks.WOODEN_TROUGH.asStack());
		if (!recipe.getTool().isEmpty()) {
			tool(builder, recipe, x[3]);
		}
		outputs(builder, recipe, x[x.length - 2]);
		if (recipe.getLiquid() != Fluids.EMPTY) {
			int end = x[x.length - 1];
			liquid(builder, recipe.getLiquid(), recipe.getAmount(), end, RecipeIngredientRole.OUTPUT);
			if (recipe.getAmount() == 1000 && recipe.getLiquid().getBucket() != Items.AIR) {
				builder.addSlot(RecipeIngredientRole.OUTPUT, end - 8, 50).setStandardSlotBackground()
						.addItemStack(new ItemStack(recipe.getLiquid().getBucket()))
						.addRichTooltipCallback((view, tooltip) -> {
							tooltip.add(Component.translatable(StTranKeys.PROCESSING_SCOOP).withStyle(ChatFormatting.GOLD));
						});
			}
		}
	}

	/**
     * 即时调制按需显示副手槽, 浸泡按需显示过滤槽
     */
	static int[] columns(ProcessingRecipe recipe) {
		if (recipe.getTime() == 0) {
			return recipe.getTool().isEmpty() ? MIX : BATH;
		}
		return recipe.getTool().isEmpty() ? BATH : FILTER;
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
			boolean offHand = recipe.getAction().equals("trough") && recipe.getTime() == 0;
			hand(slot(builder, role, center), !offHand).addItemStack(tool);
		}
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

	/** 同时取得的主副产物并排显示 */
	private static void outputs(IRecipeLayoutBuilder builder, ProcessingRecipe recipe, int center) {
		int offset = recipe.getSecondary().isEmpty() ? 0 : 10;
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