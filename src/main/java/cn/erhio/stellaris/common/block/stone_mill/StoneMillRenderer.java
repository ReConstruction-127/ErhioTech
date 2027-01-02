package cn.erhio.stellaris.common.block.stone_mill;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/**
 * 绘制整台石磨, 旋转由模型中的磨轴骨骼控制
 */
public class StoneMillRenderer extends GeoBlockRenderer<StoneMillBlockEntity> implements IClientItemExtensions {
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

	/**
	 * 由方块实体渲染器工厂在客户端创建
	 */
	public StoneMillRenderer(BlockEntityRendererProvider.Context context) {
		super(new StoneMillModel());
	}

	public StoneMillRenderer() {
		super(new StoneMillModel());
	}
}