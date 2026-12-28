package cn.erhio.unlit_stellaris.common.block.drying_rack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 将晾晒架的槽位物品平铺在对应层的台面上
 */
public class DryingRackRenderer implements BlockEntityRenderer<DryingRackBlockEntity> {
	/**
	 * 每层四格在台面上的偏移
	 */
	private static final float[][] OFFSETS = {
			{-0.2F, -0.2F},
			{0.2F, -0.2F},
			{-0.2F, 0.2F},
			{0.2F, 0.2F}
	};

	/**
	 * 创建晾晒架的方块实体渲染器
	 *
	 * @param context 方块实体渲染器的创建上下文
	 */
	public DryingRackRenderer(BlockEntityRendererProvider.Context context) {
	}

	/**
	 * 按层高和槽位偏移绘制物品, 跳过空槽
	 *
	 * @param entity        要渲染的晾晒架方块实体
	 * @param partialTick   当前帧的刻内插值
	 * @param pose          渲染变换栈
	 * @param source        渲染缓冲区来源
	 * @param packedLight   打包后的光照值
	 * @param packedOverlay 打包后的覆盖纹理值
	 */
	@Override
	public void render(DryingRackBlockEntity entity, float partialTick, PoseStack pose, MultiBufferSource source, int packedLight, int packedOverlay) {
		Level level = entity.getLevel();

		if (level == null) {
			return;
		}
		ItemRenderer renderer = Minecraft.getInstance().getItemRenderer();
		int layers = entity.slotCount() / DryingRackBlockEntity.LAYER_SLOTS;

		for (int layer = 0; layer < layers; layer++) {
			float height = layer == 0 ? 7.0F / 16.0F : 14.0F / 16.0F;

			for (int index = 0; index < DryingRackBlockEntity.LAYER_SLOTS; index++) {
				ItemStack stack = entity.getStack(layer * DryingRackBlockEntity.LAYER_SLOTS + index);

				if (stack.isEmpty()) {
					continue;
				}
				pose.pushPose();
				pose.translate(0.5F + OFFSETS[index][0], height + 0.015F, 0.5F + OFFSETS[index][1]);
				pose.mulPose(Axis.YP.rotationDegrees(90.0F * index));
				pose.mulPose(Axis.XP.rotationDegrees(90.0F));
				pose.scale(0.375F, 0.375F, 0.375F);
				renderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, pose, source, level, 0);
				pose.popPose();
			}
		}
	}
}