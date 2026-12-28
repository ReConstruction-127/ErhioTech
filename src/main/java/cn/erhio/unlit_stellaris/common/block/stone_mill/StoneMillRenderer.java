package cn.erhio.unlit_stellaris.common.block.stone_mill;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/**
 * 绘制整台石磨, 旋转由模型中的磨轴骨骼控制
 */
public class StoneMillRenderer extends GeoBlockRenderer<StoneMillBlockEntity> {
	/**
	 * 由方块实体渲染器工厂在客户端创建
	 */
	public StoneMillRenderer(BlockEntityRendererProvider.Context context) {
		super(new StoneMillModel());
	}
}