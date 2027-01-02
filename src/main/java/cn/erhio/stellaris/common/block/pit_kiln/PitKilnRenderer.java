package cn.erhio.stellaris.common.block.pit_kiln;

import cn.erhio.stellaris.api.fluid.FluidAmounts;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughRenderer;
import cn.erhio.stellaris.common.register.StMaterials;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 分别绘制普通坑窑物品和冶炼坑装料
 */
public class PitKilnRenderer implements BlockEntityRenderer<PitKilnBlockEntity> {
	private static final float ORE_SCALE = 0.22F;
	private static final float ORE_TILT = 16.0F;
	private static final double GAP = 0.001;
	private final ItemRenderer items;
	private final BlockRenderDispatcher blocks;

	/**
	 * 复用游戏的物品渲染器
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
		if (kiln.getSmelting() != null) {
			renderPit(kiln, kiln.getSmelting(), pose, source, light, overlay);
			return;
		}
		if (kiln.getBlockState().getValue(PitKilnBlock.STAGE) != 0) {
			return;
		}
		for (int i = 0; i < PitKilnBlockEntity.CAPACITY; i++) {
			if (kiln.stack(i).isEmpty()) {
				continue;
			}
			pose.pushPose();
			pose.translate(0.25F + (i % 2) * 0.5F, 0.045F, 0.25F + (i / 2) * 0.5F);
			pose.mulPose(Axis.XP.rotationDegrees(90.0F));
			pose.scale(0.46F, 0.46F, 0.46F);
			items.renderStatic(kiln.stack(i), ItemDisplayContext.FIXED, light, overlay, pose, source, kiln.getLevel(), i);
			pose.popPose();
		}
	}

	private void renderPit(PitKilnBlockEntity kiln, PitSmelting pit, PoseStack pose, MultiBufferSource source, int light, int overlay) {
		cuboid(Blocks.COAL_BLOCK, 0, 0, 0, 16, 4, 16, pose, source, light, overlay);
		if (!pit.isCrucible()) {
			return;
		}
		cuboid(FunctionalBlocks.CERAMIC_CRUCIBLE.get(), 0, 4, 0, 16, 16, 16, pose, source, light, overlay);
		if (pit.getFuel() > 0) {
			float height = 10.0F * pit.getFuel() / pit.getFuelSize();
			Block coals = pit.getBurn() > 0 && pit.temperature() >= 850 ? Blocks.MAGMA_BLOCK : Blocks.COAL_BLOCK;
			for (int i = 0; i < 4; i++) {
				pose.pushPose();
				rotate(pose, i);
				cuboid(coals, 0, 4, 0, 14, height, 2, pose, source, light, overlay);
				pose.popPose();
			}
		}
		if (pit.getPipe() != null) {
			pose.pushPose();
			rotate(pose, pit.getPipe().get2DDataValue());
			cuboid(Blocks.TERRACOTTA, 6, 14, 14, 1, 2, 2, pose, source, light, overlay);
			cuboid(Blocks.TERRACOTTA, 9, 14, 14, 1, 2, 2, pose, source, light, overlay);
			cuboid(Blocks.TERRACOTTA, 7, 14, 14, 2, 2, 0.5F, pose, source, light, overlay);
			cuboid(Blocks.TERRACOTTA, 7, 14, 15.5F, 2, 2, 0.5F, pose, source, light, overlay);
			cuboid(Blocks.BLACK_TERRACOTTA, 7, 14, 14.5F, 2, 1, 1, pose, source, light, overlay);
			pose.popPose();
		}
		if (pit.done()) {
			if (pit.molten()) {
				WoodenTroughRenderer.renderFluid(kiln.getLevel(), kiln.getBlockPos(), pit.liquid(), 0.19F, 0.3125F,
						0.625F, FluidAmounts.INGOT * 4, false, pose, source, LightTexture.FULL_BRIGHT);
			} else {
				Block solid = switch (pit.getMetal()) {
					case "tin" -> StMaterials.TIN.getBlock();
					case "bronze" -> StMaterials.BRONZE.getBlock();
					default -> Blocks.COPPER_BLOCK;
				};
				cuboid(solid, 3, 5, 3, 10, 2.5F * pit.getVolume() / FluidAmounts.INGOT, 10, pose, source, light, overlay);
			}
			return;
		}
		List<ItemStack> ores = pit.ores();
		if (ores.isEmpty()) {
			return;
		}
		RandomSource random = RandomSource.create(Mth.getSeed(kiln.getBlockPos()));
		AABB[] placed = new AABB[ores.size()];
		for (int i = 0; i < ores.size(); i++) {
			float yaw = random.nextFloat() * 360.0F;
			float tilt = Mth.lerp(random.nextFloat(), -ORE_TILT, ORE_TILT);
			placed[i] = settleOre(random, placed, i, yaw, tilt);
			Vec3 center = placed[i].getCenter();
			pose.pushPose();
			pose.translate(center.x, center.y, center.z);
			pose.mulPose(Axis.YP.rotationDegrees(yaw));
			pose.mulPose(Axis.XP.rotationDegrees(90.0F + tilt));
			pose.scale(ORE_SCALE, ORE_SCALE, ORE_SCALE);
			items.renderStatic(ores.get(i), ItemDisplayContext.FIXED, light, overlay, pose, source, kiln.getLevel(), i);
			pose.popPose();
		}
	}

	// 按物品模型的 16×16×1 尺寸计算旋转后的包围盒
	private static AABB settleOre(RandomSource random, AABB[] placed, int index, float yaw, float tilt) {
		double half = ORE_SCALE * 0.5;
		double angle = Math.toRadians(tilt);
		double slope = Math.abs(StrictMath.sin(angle));
		double flat = StrictMath.cos(angle);
		double depth = half * (flat + slope / 16.0);
		double height = ORE_SCALE * (slope + flat / 16.0);
		double sin = Math.abs(StrictMath.sin(Math.toRadians(yaw)));
		double cos = Math.abs(StrictMath.cos(Math.toRadians(yaw)));
		double dx = half * cos + depth * sin;
		double dz = half * sin + depth * cos;
		double floor = 5.0 / 16.0 + GAP;
		double space = 5.0 / 16.0 - GAP;
		double bestX = 0.0;
		double bestZ = 0.0;
		double lowest = Double.POSITIVE_INFINITY;
		for (int attempt = 0; attempt < 24; attempt++) {
			double x = 0.5 + (random.nextFloat() * 2.0 - 1.0) * (space - dx);
			double z = 0.5 + (random.nextFloat() * 2.0 - 1.0) * (space - dz);
			double y = floor;
			for (int i = 0; i < index; i++) {
				AABB other = placed[i];
				if (x + dx + GAP > other.minX && x - dx - GAP < other.maxX
						&& z + dz + GAP > other.minZ && z - dz - GAP < other.maxZ) {
					y = Math.max(y, other.maxY + GAP);
				}
			}
			if (y < lowest) {
				bestX = x;
				bestZ = z;
				lowest = y;
				if (y == floor) {
					break;
				}
			}
		}
		return new AABB(bestX - dx, lowest, bestZ - dz, bestX + dx, lowest + height, bestZ + dz);
	}

	private void rotate(PoseStack pose, int turns) {
		pose.translate(0.5F, 0.0F, 0.5F);
		pose.mulPose(Axis.YP.rotationDegrees(-90.0F * turns));
		pose.translate(-0.5F, 0.0F, -0.5F);
	}

	private void cuboid(
			Block block,
			float x,
			float y,
			float z,
			float width,
			float height,
			float depth,
			PoseStack pose,
			MultiBufferSource source,
			int light,
			int overlay
	) {
		pose.pushPose();
		pose.translate(x / 16.0F, y / 16.0F, z / 16.0F);
		pose.scale(width / 16.0F, height / 16.0F, depth / 16.0F);
		blocks.renderSingleBlock(block.defaultBlockState(), pose, source, light, overlay);
		pose.popPose();
	}
}