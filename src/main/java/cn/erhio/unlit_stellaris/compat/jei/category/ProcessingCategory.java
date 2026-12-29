package cn.erhio.unlit_stellaris.compat.jei.category;

import cn.erhio.unlit_stellaris.common.block.wooden_trough.WoodenTroughBlockEntity;
import cn.erhio.unlit_stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.unlit_stellaris.common.register.StDataComponents;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.unlit_stellaris.common.register.item.StPotteryItems;
import cn.erhio.unlit_stellaris.compat.jei.api.JeiRecipeType;
import lombok.Getter;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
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
public class ProcessingCategory implements IRecipeCategory<RecipeHolder<ProcessingRecipe>> {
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
		return Component.translatable("processing.unlit_stellaris.title");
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
	private static final int ROW = 18;

    /**
     * 槽液槽位
     */
	private static final int[] BATH = {19, 51, 83, 121, 159};
    /**
     * 过滤槽位
     */
    private static final int[] FILTER = {19, 47, 75, 103, 131, 159};

	/**
     * 按实际操作次序放置可查询的原生槽位
     */
	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ProcessingRecipe> holder, IFocusGroup focuses) {
		ProcessingRecipe recipe = holder.value();
		List<ItemStack> inputs = inputs(recipe);
		switch (recipe.getAction()) {
			case "trough" -> trough(builder, recipe, inputs);
			case "boil" -> {
				liquid(builder, recipe.getBath(), recipe.getAmount(), 20, RecipeIngredientRole.INPUT);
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
     * 剥皮排除已去皮的木头, 煮灰展示装液后的罐
     */
	private static List<ItemStack> inputs(ProcessingRecipe recipe) {
		List<ItemStack> inputs = new ArrayList<>();
		for (ItemStack stack : recipe.getIngredient().getItems()) {
			if (recipe.getAction().equals("strip") && BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().startsWith("stripped_")) {
				continue;
			}
			ItemStack copy = stack.copyWithCount(recipe.getCount());
			if (recipe.getAction().equals("boil")) {
				copy.set(StDataComponents.FLUID, SimpleFluidContent.copyOf(new FluidStack(recipe.getBath(), recipe.getAmount())));
			}
			inputs.add(copy);
		}
		return inputs;
	}

	/**
     * 先注液再投料, 筛子在浸取结束后使用
     */
	private static void trough(IRecipeLayoutBuilder builder, ProcessingRecipe recipe, List<ItemStack> inputs) {
		int[] x = columns(recipe);
		liquid(builder, recipe.getBath(), recipe.getAmount(), x[0], RecipeIngredientRole.INPUT);
		List<ItemStack> containers = new ArrayList<>();
		if (recipe.getBath().getBucket() != Items.AIR) {
			containers.add(new ItemStack(recipe.getBath().getBucket()));
		}
		for (ItemStack pot : List.of(StPotteryItems.CERAMIC_POT.asStack(), StPotteryItems.GLAZED_POT.asStack())) {
			pot.set(StDataComponents.FLUID, SimpleFluidContent.copyOf(new FluidStack(recipe.getBath(), 1000)));
			containers.add(pot);
		}
		builder.addSlot(RecipeIngredientRole.CATALYST, x[0] - 8, 50).setStandardSlotBackground().addItemStacks(containers);
		IRecipeSlotBuilder ingredient = slot(builder, RecipeIngredientRole.INPUT, x[1]);
		ingredient.addItemStacks(inputs);
		if (recipe.getTime() == 0) {
			hand(ingredient, true);
			tool(builder, recipe, x[2]);
			slot(builder, RecipeIngredientRole.CATALYST, x[3]).addItemStack(FunctionalBlocks.WOODEN_TROUGH.asStack());
			outputs(builder, recipe, x[4]);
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
							tooltip.add(Component.translatable("processing.unlit_stellaris.scoop").withStyle(ChatFormatting.GOLD));
						});
			}
		}
	}

	/**
     * 过滤步骤额外占一列
     */
	private static int[] columns(ProcessingRecipe recipe) {
		return recipe.getTime() > 0 && !recipe.getTool().isEmpty() ? FILTER : BATH;
	}

	/**
     * 所有槽位按中心对齐并使用普通边框
     */
	private static IRecipeSlotBuilder slot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int center) {
		return builder.addSlot(role, center - 8, ROW).setStandardSlotBackground();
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
		String key = main ? "processing.unlit_stellaris.hold_main" : "processing.unlit_stellaris.hold_off";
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
     * 加号连接双手同时持有的物品, 箭头表示下一步
     */
	@Override
	public void draw(RecipeHolder<ProcessingRecipe> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
		ProcessingRecipe recipe = holder.value();
		switch (recipe.getAction()) {
			case "trough" -> drawBath(graphics, recipe);
			case "boil" -> {
				caption(graphics, "lye", 20);
				caption(graphics, "pot", 60);
				caption(graphics, "boil", 100);
				caption(graphics, "take", 147);
				arrow(graphics, 40);
				arrow(graphics, 80);
				arrow(graphics, 119);
				time(graphics, recipe, 100);
			}
			case "strip" -> {
				caption(graphics, "main", 31);
				caption(graphics, "strip", 89);
				caption(graphics, "take", 147);
				arrow(graphics, 60);
				arrow(graphics, 118);
			}
			default -> {
				if (recipe.getTool().isEmpty()) {
					caption(graphics, "main", 40);
				} else {
					caption(graphics, "main", 21);
					plus(graphics, 40);
					caption(graphics, "off", 59);
				}
				caption(graphics, "stone", 97);
				caption(graphics, "take", 146);
				arrow(graphics, 78);
				arrow(graphics, 117);
				if (recipe.getStrikes() > 1) {
					text(graphics, Component.literal("× " + recipe.getStrikes()), 97, 40);
				}
			}
		}
	}

	/**
     * 液体, 工具和成品均有自己的操作位置
     */
	private static void drawBath(GuiGraphics graphics, ProcessingRecipe recipe) {
		int[] x = columns(recipe);
		caption(graphics, liquidName(recipe.getBath()), x[0]);
		text(graphics, Component.literal(recipe.getAmount() + " mB"), x[0] + 2, 38);
		if (recipe.getTime() == 0) {
			caption(graphics, "main", x[1]);
			caption(graphics, "off", x[2]);
			caption(graphics, "mix", x[3]);
			caption(graphics, "take", x[4]);
		} else {
			caption(graphics, "add", x[1]);
			caption(graphics, "soak", x[2]);
			time(graphics, recipe, x[2]);
			if (!recipe.getTool().isEmpty()) {
				caption(graphics, "filter", x[3]);
			}
			caption(graphics, "collect", x[x.length - 2]);
			if (recipe.getLiquid() != Fluids.EMPTY) {
				int end = x[x.length - 1];
				caption(graphics, liquidName(recipe.getLiquid()), end);
				text(graphics, Component.translatable("processing.unlit_stellaris." +
						(WoodenTroughBlockEntity.waste(recipe.getLiquid()) ? "drain" : "keep")), end, 39);
			}
		}
		for (int i = 1; i < x.length; i++) {
			int mid = (x[i - 1] + x[i]) / 2;
			if (recipe.getTime() == 0 && i == 2) {
				plus(graphics, mid);
			} else {
				if (!recipe.getSecondary().isEmpty()) {
					mid += i == x.length - 2 ? -5 : i == x.length - 1 ? 5 : 0;
				}
				arrow(graphics, mid);
			}
		}
	}

	/**
     * 采用短液名, 完整流体信息留在原生槽位
     */
	private static String liquidName(Fluid fluid) {
		return BuiltInRegistries.FLUID.getKey(fluid).getPath();
	}

	/**
     * 用秒表示整批等待时间
     */
	private static void time(GuiGraphics graphics, ProcessingRecipe recipe, int x) {
		text(graphics, Component.literal((recipe.getTime() + 19L) / 20 + " s"), x, 39);
	}

	/**
     * 将操作名放在所属槽位正上方
     */
	private static void caption(GuiGraphics graphics, String key, int x) {
		text(graphics, Component.translatable("processing.unlit_stellaris." + key), x, 4);
	}

	/**
     * 居中绘制单行短标签
     */
	private static void text(GuiGraphics graphics, Component text, int x, int y) {
		Font font = Minecraft.getInstance().font;
		graphics.drawString(font, text, x - font.width(text) / 2, y, 0xFF403C36, false);
	}

	/**
     * 逐列画箭头, 不依赖资源包的箭头字形
     */
	private static void arrow(GuiGraphics graphics, int x) {
		int y = ROW + 8;
		graphics.fill(x - 4, y - 1, x + 1, y + 2, 0xFF554F45);
		for (int i = 0; i < 4; i++) {
			graphics.fill(x + i, y - 3 + i, x + i + 1, y + 4 - i, 0xFF554F45);
		}
	}

	/**
     * 标记需要同时持有的两件物品
     */
	private static void plus(GuiGraphics graphics, int x) {
		int y = ROW + 8;
		graphics.fill(x - 3, y, x + 4, y + 1, 0xFF554F45);
		graphics.fill(x, y - 3, x + 1, y + 4, 0xFF554F45);
	}
}