package cn.erhio.stellaris.compat.jei.category.knapping;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.client.knapping.KnappingScreen;
import cn.erhio.stellaris.common.recipe.knapping.KnappingRecipe;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import lombok.AllArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

/**
 * JEI 石器打制配方图样旁的信息元素
 */
@AllArgsConstructor
public class KnappingInfoElement extends UIElement {
	private final KnappingRecipe recipe;

	/**
	 * 绘制指向产物的箭头和打制说明
	 *
	 * @param context LDLib2 界面绘制上下文
	 */
	@Override
	public void drawBackgroundTexture(GUIContext context) {
		GuiGraphics graphics = context.graphics;
		Font font = Minecraft.getInstance().font;

		graphics.drawString(font, "→", 114, 28, 0xFF38332B, false);
		graphics.drawString(font, KnappingScreen.text(StTranKeys.KNAPPING_JEI), 2, 82, 0xFF38332B, false);
		List<SizedIngredient> materials = recipe.getMaterials();
	}
}