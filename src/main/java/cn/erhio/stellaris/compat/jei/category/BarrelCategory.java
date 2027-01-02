package cn.erhio.stellaris.compat.jei.category;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.recipe.barrel.BarrelRecipe;
import cn.erhio.stellaris.common.register.StRecipeTypes;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.integration.xei.jei.ModularUIRecipeCategory;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Arrays;

/**
 * 木桶配方分类
 */
public class BarrelCategory extends ModularUIRecipeCategory<RecipeHolder<BarrelRecipe>> {
	private static final int WIDTH = 126;
	private static final int HEIGHT = 86;
	private static final int FOOTER_Y = 74;
	private static final ResourceLocation BACKGROUND = StApis.loadResource("textures/gui/jei/barrel_recipe.png");
	private final IDrawable icon;
	private final IDrawable panel;
	private final IDrawable scale;

	/**
	 * 截取木桶面板和刻度
	 */
	public BarrelCategory(IGuiHelper helper) {
		super(BarrelCategory::createUI);
		panel = helper.createDrawable(BACKGROUND, 0, 0, WIDTH, HEIGHT);
		scale = helper.createDrawable(BACKGROUND, WIDTH, 0, 16, 58);
		icon = helper.createDrawableItemStack(FunctionalBlocks.FERMENTATION_BARREL.asStack());
	}

	/**
	 * 绑定独立的木桶配方
	 */
	@Override
	public RecipeType<RecipeHolder<BarrelRecipe>> getRecipeType() {
		return StRecipeTypes.BARREL.getJeiType();
	}

	/**
	 * 使用方块名称
	 */
	@Override
	public Component getTitle() {
		return FunctionalBlocks.FERMENTATION_BARREL.get().getName();
	}

	/**
	 * 使用木桶图标
	 */
	@Override
	public IDrawable getIcon() {
		return icon;
	}

	/**
	 * 返回面板宽度
	 */
	@Override
	public int getWidth() {
		return WIDTH;
	}

	/**
	 * 返回面板高度
	 */
	@Override
	public int getHeight() {
		return HEIGHT;
	}

	/**
	 * 物品从上到下,液体从左到右
	 */
	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<BarrelRecipe> holder, IFocusGroup focuses) {
		BarrelRecipe recipe = holder.value();
		if (recipe.getIngredient().isPresent()) {
			builder.addSlot(RecipeIngredientRole.INPUT, 55, 17)
					.addItemStacks(Arrays.asList(recipe.getIngredient().get().getItems()));
		}
		if (!recipe.getResult().isEmpty()) {
			builder.addSlot(RecipeIngredientRole.OUTPUT, 55, 53).addItemStack(recipe.getResult());
		}
		if (recipe.getFluidInput().isPresent()) {
			IRecipeSlotBuilder slot = tank(builder, RecipeIngredientRole.INPUT, 19);
			for (FluidStack fluid : recipe.getFluidInput().get().ingredient().getStacks()) {
				if (!fluid.isEmpty() && fluid.getFluid().isSource(fluid.getFluid().defaultFluidState())) {
					slot.addFluidStack(fluid.getFluid(), recipe.getFluidInput().get().amount(), fluid.getComponentsPatch());
				}
			}
		}
		FluidStack output = recipe.getFluidOutput();
		if (!output.isEmpty()) {
			tank(builder, RecipeIngredientRole.OUTPUT, 91)
					.addFluidStack(output.getFluid(), output.getAmount(), output.getComponentsPatch());
			if (output.getAmount() == BarrelRecipe.CAPACITY && output.getFluid().getBucket() != Items.AIR) {
				builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(output.getFluid().getBucket().getDefaultInstance());
			}
		}
	}

	/**
	 * 在液面上叠加图集右侧的刻度
	 */
	private IRecipeSlotBuilder tank(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x) {
		return builder.addSlot(role, x, 14).setFluidRenderer(BarrelRecipe.CAPACITY, false, 16, 58)
				.setOverlay(scale, 0, 0);
	}

	/**
	 * 按原始尺寸绘制面板,只保留有产出的箭头
	 */
	@Override
	public void draw(RecipeHolder<BarrelRecipe> holder, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
		panel.draw(graphics, 0, 0);
		BarrelRecipe recipe = holder.value();
		if (recipe.getFluidOutput().isEmpty()) {
			graphics.fill(38, 38, 62, 47, 0xFFC6C6C6);
			graphics.fill(64, 38, 89, 47, 0xFFC6C6C6);
		}
		if (recipe.getResult().isEmpty()) {
			graphics.fill(58, 35, 68, 42, 0xFFC6C6C6);
			graphics.fill(58, 44, 68, 51, 0xFFC6C6C6);
		}
		Font font = Minecraft.getInstance().font;
		String key = recipe.isSealed() ? StTranKeys.FERMENT_SEALED : StTranKeys.BARREL_SOAK;
		Component time = Component.translatable(key, (recipe.getTime() + 19L) / 20);
		graphics.drawString(font, time, (WIDTH - font.width(time)) / 2, 4, 0xFF38332B, false);
		if (recipe.getMaxBatch() > 1) {
			Component batch = Component.translatable(StTranKeys.FERMENT_BATCH, recipe.getMaxBatch());
			drawFooter(graphics, font, batch, 0xFF38332B);
		} else if (!recipe.getSpoiled().isEmpty()) {
			Component risk = Component.translatable(StTranKeys.FERMENT_FAIL, recipe.getSpoiled().getHoverName());
			drawFooter(graphics, font, risk, 0xFF842A1B);
		}
		graphics.flush();
	}

	/**
	 * 仅在提示超过面板内宽时缩小文字
	 */
	private static void drawFooter(GuiGraphics graphics, Font font, Component text, int color) {
		int width = font.width(text);
		float factor = Math.min(1.0F, (WIDTH - 10.0F) / Math.max(1, width));
		graphics.pose().pushPose();
		graphics.pose().translate(WIDTH / 2.0F, FOOTER_Y, 0.0F);
		graphics.pose().scale(factor, factor, 1.0F);
		graphics.drawString(font, text, -width / 2, 0, color, false);
		graphics.pose().popPose();
	}

	/**
	 * 内容由原生槽位绘制
	 */
	private static ModularUI createUI(RecipeHolder<BarrelRecipe> holder) {
		UIElement root = new UIElement();
		root.layout((layout) -> {
			layout.width(WIDTH);
			layout.height(HEIGHT);
		});
		return ModularUI.of(UI.of(root));
	}
}