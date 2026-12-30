package cn.erhio.stellaris.common.block.fermentation_barrel;

import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * 复用木槽液面绘制的木桶渲染器
 */
public class FermentationBarrelRenderer implements BlockEntityRenderer<FermentationBarrelBlockEntity> {
	/**
	 * 创建木桶渲染器
	 */
	public FermentationBarrelRenderer(BlockEntityRendererProvider.Context context) {
	}

	/**
	 * 绘制木桶当前液面
	 */
	@Override
	public void render(FermentationBarrelBlockEntity barrel, float partialTick, PoseStack pose,
					   MultiBufferSource source, int light, int overlay) {
		WoodenTroughRenderer.renderFluid(barrel.getLevel(), barrel.getBlockPos(), barrel.bath(), pose, source, light);
	}
}