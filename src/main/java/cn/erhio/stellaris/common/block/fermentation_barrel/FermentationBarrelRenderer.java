package cn.erhio.stellaris.common.block.fermentation_barrel;

import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughRenderer;
import cn.erhio.stellaris.common.recipe.barrel.BarrelRecipe;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 复用木槽液面与物品绘制的木桶渲染器
 */
public class FermentationBarrelRenderer implements BlockEntityRenderer<FermentationBarrelBlockEntity> {
	/**
	 * 木桶内腔比木槽窄一圈, 液深沿用木槽
	 */
	private static final float EDGE = 3.0F / 16.0F;
	private static final float FLOOR = 2.0F / 16.0F;
	private static final float DEPTH = 8.0F / 16.0F;
	private final ItemRenderer items;

	/**
	 * 渲染桶内原料与液面
	 */
	public FermentationBarrelRenderer(BlockEntityRendererProvider.Context context) {
		items = context.getItemRenderer();
	}

	/**
	 * 开盖时画出桶内原料, 合盖由桶盖遮住
	 */
	@Override
	public void render(FermentationBarrelBlockEntity barrel, float partialTick, PoseStack pose, MultiBufferSource source, int light, int overlay) {
		Level level = barrel.getLevel();
		BlockPos pos = barrel.getBlockPos();
		FluidStack bath = barrel.bath();
		boolean showItems = barrel.getBlockState().getValue(FermentationBarrelBlock.OPEN) && !barrel.getInput().isEmpty();
		if (showItems) {
			float top = WoodenTroughRenderer.surface(bath, FLOOR, DEPTH, BarrelRecipe.CAPACITY);
			WoodenTroughRenderer.renderItems(items, level, pos, EDGE, FLOOR, top, pose, source, light, overlay, barrel.getInput());
		}
		WoodenTroughRenderer.renderFluid(level, pos, bath, EDGE, FLOOR, DEPTH, BarrelRecipe.CAPACITY, showItems, pose, source, light);
	}
}