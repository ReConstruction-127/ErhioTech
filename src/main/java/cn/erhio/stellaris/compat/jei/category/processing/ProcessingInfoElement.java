package cn.erhio.stellaris.compat.jei.category.processing;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.recipe.processing.ProcessingRecipe;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import lombok.AllArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * JEI 加工配方页的操作标签与连接符号
 */
@AllArgsConstructor
public class ProcessingInfoElement extends UIElement {
	private final ProcessingRecipe recipe;
	private final List<FluidStack> fluids;

	/**
	 * 绘制操作名, 耗时以及槽位之间的箭头与加号
	 *
	 * @param context LDLib2 界面绘制上下文
	 */
	@Override
	public void drawBackgroundTexture(GUIContext context) {
		GuiGraphics graphics = context.graphics;
		switch (recipe.getAction()) {
			case "trough" -> drawBath(graphics, recipe);
			case "boil" -> {
				caption(graphics, bathName(), 20);
				caption(graphics, StTranKeys.PROCESSING_POT, 60);
				caption(graphics, StTranKeys.PROCESSING_BOIL, 100);
				caption(graphics, StTranKeys.PROCESSING_TAKE, 147);
				arrow(graphics, 40);
				arrow(graphics, 80);
				arrow(graphics, 119);
				time(graphics, recipe, 100);
			}
			case "strip" -> {
				caption(graphics, StTranKeys.PROCESSING_MAIN, 31);
				caption(graphics, StTranKeys.PROCESSING_STRIP, 89);
				caption(graphics, StTranKeys.PROCESSING_TAKE, 147);
				arrow(graphics, 60);
				arrow(graphics, 118);
			}
			default -> {
				if (recipe.getTool().isEmpty()) {
					caption(graphics, StTranKeys.PROCESSING_MAIN, 40);
				} else {
					caption(graphics, StTranKeys.PROCESSING_MAIN, 21);
					plus(graphics, 40);
					caption(graphics, StTranKeys.PROCESSING_OFF, 59);
				}
				caption(graphics, StTranKeys.PROCESSING_STONE, 97);
				caption(graphics, StTranKeys.PROCESSING_TAKE, 146);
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
	private void drawBath(GuiGraphics graphics, ProcessingRecipe recipe) {
		int[] x = ProcessingCategory.columns(recipe);
		caption(graphics, bathName(), x[0]);
		text(graphics, Component.literal(recipe.getAmount() + " mB"), x[0] + 2, 38);
		int result = x.length - 1;
		boolean timed = recipe.getTime() > 0;
		boolean offHand = !timed && !recipe.getTool().isEmpty();
		caption(graphics, offHand ? StTranKeys.PROCESSING_MAIN : StTranKeys.PROCESSING_ADD, x[1]);
		if (offHand) {
			caption(graphics, StTranKeys.PROCESSING_OFF, x[2]);
		}
		if (timed) {
			caption(graphics, StTranKeys.PROCESSING_SOAK, x[2]);
			time(graphics, recipe, x[2]);
			if (!recipe.getTool().isEmpty()) {
				caption(graphics, StTranKeys.PROCESSING_FILTER, x[3]);
			}
		} else {
			caption(graphics, StTranKeys.PROCESSING_MIX, x[offHand ? 3 : 2]);
		}
		caption(graphics, timed ? StTranKeys.PROCESSING_COLLECT : StTranKeys.PROCESSING_TAKE, x[result]);
		if (recipe.getLiquid() != Fluids.EMPTY) {
			drawLiquidBranch(graphics, recipe.getLiquid(), x[offHand ? 3 : 2]);
		}
		for (int i = 1; i <= result; i++) {
			int next = i == result ? x[i] - ProcessingCategory.outputOffset(recipe) : x[i];
			int mid = (x[i - 1] + next) / 2;
			if (offHand && i == 2) {
				plus(graphics, mid);
			} else {
				arrow(graphics, mid);
			}
		}
	}

	/**
	 * 多种候选或缺少短名称时使用通用标题
	 */
	private String bathName() {
		if (fluids.size() == 1) {
			String key = liquidName(fluids.getFirst().getFluid());
			if (I18n.exists(key)) {
				return key;
			}
		}
		return StTranKeys.PROCESSING_FLUID;
	}

	/**
	 * 从木槽下方引出剩余槽液, 与空手领取的固体分开
	 */
	private static void drawLiquidBranch(GuiGraphics graphics, Fluid liquid, int trough) {
		int y = ProcessingCategory.LIQUID_ROW + 8;
		int tip = ProcessingCategory.FLUID_CENTER - 12;
		int labelY = ProcessingCategory.LIQUID_ROW - 13;
		graphics.fill(trough, 49, trough + 1, y + 1, 0xFF554F45);
		graphics.fill(trough, y, tip, y + 1, 0xFF554F45);
		arrowHead(graphics, tip, y);
		text(graphics, Component.translatable(liquidName(liquid)), ProcessingCategory.FLUID_CENTER, labelY);
	}

	/**
	 * 采用短液名, 完整流体信息留在原生槽位
	 */
	private static String liquidName(Fluid fluid) {
		return StTranKeys.processing(BuiltInRegistries.FLUID.getKey(fluid).getPath());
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
		text(graphics, Component.translatable(key), x, 4);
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
		int y = ProcessingCategory.ROW + 8;
		graphics.fill(x - 5, y, x + 5, y + 1, 0xFF554F45);
		arrowHead(graphics, x + 4, y);
	}

	/**
	 * 主行和槽液分支共用像素箭头
	 */
	private static void arrowHead(GuiGraphics graphics, int tip, int y) {
		for (int i = 0; i < 4; i++) {
			graphics.fill(tip - i - 1, y - i, tip - i + 1, y - i + 1, 0xFF554F45);
			graphics.fill(tip - i - 1, y + i, tip - i + 1, y + i + 1, 0xFF554F45);
		}
	}

	/**
	 * 标记需要同时持有的两件物品
	 */
	private static void plus(GuiGraphics graphics, int x) {
		int y = ProcessingCategory.ROW + 8;
		graphics.fill(x - 3, y, x + 4, y + 1, 0xFF554F45);
		graphics.fill(x, y - 3, x + 1, y + 4, 0xFF554F45);
	}
}