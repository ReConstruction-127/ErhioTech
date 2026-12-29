package cn.erhio.stellaris.common.block.stone_mill;

import cn.erhio.stellaris.common.register.StBlockEntities;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 物品使用独立的静止石磨, 与场景中的石磨共用渲染器
 */
public class StoneMillItemRenderer extends BlockEntityWithoutLevelRenderer {
	private final StoneMillBlockEntity entity;

	/**
	 * 首次绘制时创建预览实体, 无需绑定世界
	 */
	public StoneMillItemRenderer(Minecraft client) {
		super(client.getBlockEntityRenderDispatcher(), client.getEntityModels());
		entity = new StoneMillBlockEntity(
				StBlockEntities.STONE_MILL.get(),
				BlockPos.ZERO,
				FunctionalBlocks.STONE_MILL.getDefaultState()
		);
	}

	/**
	 * 让当前分发器绘制石磨, 资源重载后仍使用最新模型
	 */
	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
		Minecraft.getInstance().getBlockEntityRenderDispatcher()
				.renderItem(entity, poseStack, buffer, packedLight, packedOverlay);
	}
}