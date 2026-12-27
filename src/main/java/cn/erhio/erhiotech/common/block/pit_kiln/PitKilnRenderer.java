package cn.erhio.erhiotech.common.block.pit_kiln;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 坯体平铺在坑底, 草层分四片覆盖, 原木分两层交错堆放
 */
public class PitKilnRenderer implements BlockEntityRenderer<PitKilnBlockEntity> {
	private final ItemRenderer items;
	private final BlockRenderDispatcher blocks;

	/**
	 * 复用游戏的物品和方块渲染器
	 */
	public PitKilnRenderer(BlockEntityRendererProvider.Context context) {
		items = context.getItemRenderer();
		blocks = context.getBlockRenderDispatcher();
	}

	/**
	 * 按实际槽位绘制, 揭开草层后再显示下方坯体
	 */
	@Override
	public void render(PitKilnBlockEntity kiln, float partialTick, PoseStack pose, MultiBufferSource source, int light, int overlay) {
		for (int i = 0; i < PitKilnBlockEntity.CAPACITY; i++) {
			float x = (i % 2) * 0.5F;
			float z = (i / 2) * 0.5F;
			pose.pushPose();
			if (!kiln.displayStack(PitKilnBlockEntity.BEDDING, i).isEmpty()) {
				pose.translate(x + 0.005F, 0.08F, z + 0.005F);
				pose.scale(0.49F, 0.17F, 0.49F);
				blocks.renderSingleBlock(Blocks.HAY_BLOCK.defaultBlockState(), pose, source, light, overlay, ModelData.EMPTY, null);
			} else if (!kiln.stack(i).isEmpty()) {
				pose.translate(x + 0.25F, 0.045F, z + 0.25F);
				pose.mulPose(Axis.XP.rotationDegrees(90.0F));
				pose.scale(0.46F, 0.46F, 0.46F);
				items.renderStatic(kiln.stack(i), ItemDisplayContext.FIXED, light, overlay, pose, source, kiln.getLevel(), i);
			}
			pose.popPose();
			ItemStack log = kiln.displayStack(PitKilnBlockEntity.FUEL, i);
			if (!log.isEmpty()) {
				renderLog(log, i, pose, source, light, overlay);
			}
		}
	}

	/**
	 * 按放入的树种绘制横木, 非方块类原木使用橡木外观
	 */
	private void renderLog(ItemStack log, int index, PoseStack pose, MultiBufferSource source, int light, int overlay) {
		BlockState state = log.getItem() instanceof BlockItem item ? item.getBlock().defaultBlockState() : Blocks.OAK_LOG.defaultBlockState();
		if (state.hasProperty(RotatedPillarBlock.AXIS)) {
			state = state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
		}
		pose.pushPose();
		pose.translate(0.5F, index < 2 ? 0.25F : 0.5F, 0.5F);
		if (index >= 2) {
			pose.mulPose(Axis.YP.rotationDegrees(90.0F));
		}
		pose.translate(-0.48F, 0, index % 2 == 0 ? -0.4F : 0.1F);
		pose.scale(0.96F, 0.25F, 0.3F);
		blocks.renderSingleBlock(state, pose, source, light, overlay, ModelData.EMPTY, null);
		pose.popPose();
	}
}