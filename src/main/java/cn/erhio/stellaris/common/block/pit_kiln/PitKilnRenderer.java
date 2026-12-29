package cn.erhio.stellaris.common.block.pit_kiln;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * 仅在未铺草或烧制完成时绘制坑底物品
 */
public class PitKilnRenderer implements BlockEntityRenderer<PitKilnBlockEntity> {
	private final ItemRenderer items;

	/**
	 * 复用游戏的物品渲染器
	 */
	public PitKilnRenderer(BlockEntityRendererProvider.Context context) {
		items = context.getItemRenderer();
	}

	/**
	 * 按实际槽位绘制, 揭开草层后再显示下方坯体
	 */
	@Override
	public void render(PitKilnBlockEntity kiln, float partialTick, PoseStack pose, MultiBufferSource source, int light, int overlay) {
		if (kiln.getBlockState().getValue(PitKilnBlock.STAGE) != 0) {
			return;
		}
		for (int i = 0; i < PitKilnBlockEntity.CAPACITY; i++) {
			if (kiln.stack(i).isEmpty()) {
				continue;
			}
			pose.pushPose();
			pose.translate(0.25F + (i % 2) * 0.5F, 0.045F, 0.25F + ((float) i / 2) * 0.5F);
			pose.mulPose(Axis.XP.rotationDegrees(90.0F));
			pose.scale(0.46F, 0.46F, 0.46F);
			items.renderStatic(kiln.stack(i), ItemDisplayContext.FIXED, light, overlay, pose, source, kiln.getLevel(), i);
			pose.popPose();
		}
	}
}