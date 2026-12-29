package cn.erhio.stellaris.common.block.stone_mill;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class StoneMillExtensions implements IClientItemExtensions {
	private StoneMillItemRenderer renderer;

	/**
	 * 延迟到客户端渲染环境就绪后再创建
	 */
	@Override
	public BlockEntityWithoutLevelRenderer getCustomRenderer() {
		if (renderer == null) {
			renderer = new StoneMillItemRenderer(Minecraft.getInstance());
		}
		return renderer;
	}
}