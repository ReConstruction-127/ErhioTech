package cn.erhio.stellaris.common.block.wooden_trough;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.textures.FluidSpriteCache;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 按槽内浴液绘制液面与浴中物品
 */
public class WoodenTroughRenderer implements BlockEntityRenderer<WoodenTroughBlockEntity> {
	/**
	 * 木槽内壁边距, 槽底高度与满槽液深
	 */
	private static final float EDGE = 2.0F / 16.0F;
	private static final float FLOOR = 2.0F / 16.0F;
	private static final float DEPTH = 8.0F / 16.0F;
	private static final float ITEM_SCALE = 0.28F;
	private static final float ITEM_TILT = 26.0F;
	private static final float ITEM_MARGIN = ITEM_SCALE * 0.65F;
	private static final float ITEM_THICKNESS = ITEM_SCALE / 32.0F;
	private static final int ITEM_LIMIT = 8;
	private final ItemRenderer items;

	/**
	 * 渲染器只读取槽内浴液与物品
	 */
	public WoodenTroughRenderer(BlockEntityRendererProvider.Context context) {
		items = context.getItemRenderer();
	}

	/**
	 * 先绘制槽中物品, 再叠加液面颜色
	 */
	@Override
	public void render(WoodenTroughBlockEntity trough, float partialTick, PoseStack pose, MultiBufferSource source, int light, int overlay) {
		Level level = trough.getLevel();
		BlockPos pos = trough.getBlockPos();
		FluidStack bath = trough.bath();
		float top = surface(bath, FLOOR, DEPTH, WoodenTroughBlockEntity.CAPACITY);
		boolean done = trough.getInput().isEmpty();
		ItemStack first = done ? trough.getResult() : trough.getInput();
		ItemStack second = done ? trough.getExtra() : trough.getFilter();
		renderItems(items, level, pos, EDGE, FLOOR, top, pose, source, light, overlay, first, second);
		renderFluid(level, pos, bath, EDGE, FLOOR, DEPTH, WoodenTroughBlockEntity.CAPACITY, !first.isEmpty() || !second.isEmpty(), pose, source, light);
	}

	/**
	 * 液面高度只随液量线性变化, 空槽时落到容器底
	 */
	public static float surface(FluidStack bath, float bottom, float depth, int capacity) {
		return bottom + depth * bath.getAmount() / capacity;
	}

	/**
	 * 液面贴图与染色取自流体自身, 可复用到其他木制容器
	 */
	public static void renderFluid(Level level, BlockPos pos, FluidStack bath, float edge, float bottom, float depth, int capacity, boolean hasItems, PoseStack pose, MultiBufferSource source, int light) {
		if (bath.isEmpty()) {
			return;
		}
		float top = surface(bath, bottom, depth, capacity);
		FluidState state = bath.getFluid().defaultFluidState();
		TextureAtlasSprite sprite = FluidSpriteCache.getFluidSprites(level, pos, state)[0];
		int tint = IClientFluidTypeExtensions.of(state).getTintColor(state, level, pos);
		float red = (tint >> 16 & 0xFF) / 255.0F;
		float green = (tint >> 8 & 0xFF) / 255.0F;
		float blue = (tint & 0xFF) / 255.0F;
		float alpha = (tint >>> 24) / 255.0F;
		if (hasItems) {
			alpha = Math.min(alpha, 0.55F);
		}
		float from = edge;
		float to = 1.0F - edge;
		float u0 = sprite.getU(edge);
		float u1 = sprite.getU(1.0F - edge);
		float v0 = sprite.getV(edge);
		float v1 = sprite.getV(1.0F - edge);
		// 与物品共用实体透明批次, 避免液面提前写入深度
		VertexConsumer consumer = source.getBuffer(Sheets.translucentCullBlockSheet());
		PoseStack.Pose last = pose.last();
		vertex(consumer, last, from, top, from, u0, v0, red, green, blue, alpha, light);
		vertex(consumer, last, from, top, to, u0, v1, red, green, blue, alpha, light);
		vertex(consumer, last, to, top, to, u1, v1, red, green, blue, alpha, light);
		vertex(consumer, last, to, top, from, u1, v0, red, green, blue, alpha, light);
	}

	/**
	 * 按份数把各堆物品散放在内腔, 位置只由坐标与序号决定
	 */
	public static void renderItems(ItemRenderer items, Level level, BlockPos pos, float edge, float bottom, float top, PoseStack pose, MultiBufferSource source, int light, int overlay, ItemStack... stacks) {
		int total = 0;
		for (ItemStack stack : stacks) {
			total += Math.min(stack.getCount(), ITEM_LIMIT);
		}
		if (total == 0) {
			return;
		}
		RandomSource random = RandomSource.create(Mth.getSeed(pos));
		float[] positions = new float[total * 3];
		int index = 0;
		for (ItemStack stack : stacks) {
			int count = Math.min(stack.getCount(), ITEM_LIMIT);
			for (int i = 0; i < count; i++) {
				scatter(random, positions, index, edge, bottom, top);
				renderItem(items, stack, level, random, positions, index, bottom, top, pose, source, light, overlay);
				index++;
			}
		}
	}

	/**
	 * 在内壁和液面之间随机取点, 优先避开已有物品
	 */
	private static void scatter(RandomSource random, float[] positions, int index, float edge, float bottom, float top) {
		float low = edge + ITEM_MARGIN;
		float high = 1.0F - low;
		float depth = top - bottom;
		float margin = Math.min(depth * 0.5F, ITEM_THICKNESS + depth * 0.12F);
		int offset = index * 3;
		float best = -1.0F;
		for (int attempt = 0; attempt < 12; attempt++) {
			float x = Mth.lerp(random.nextFloat(), low, high);
			float y = depth > 0.0F ? Mth.lerp(random.nextFloat(), bottom + margin, top - margin) : bottom + ITEM_THICKNESS;
			float z = Mth.lerp(random.nextFloat(), low, high);
			float nearest = Float.MAX_VALUE;
			for (int i = 0; i < offset; i += 3) {
				float dx = x - positions[i];
				float dy = y - positions[i + 1];
				float dz = z - positions[i + 2];
				nearest = Math.min(nearest, dx * dx + dz * dz + dy * dy * 0.5F);
			}
			if (nearest > best) {
				positions[offset] = x;
				positions[offset + 1] = y;
				positions[offset + 2] = z;
				best = nearest;
			}
			if (best >= ITEM_SCALE * ITEM_SCALE * 0.5F) {
				break;
			}
		}
	}

	/**
	 * 根据上下净空限制倾角, 无液体时平放在底部
	 */
	private static void renderItem(ItemRenderer items, ItemStack stack, Level level, RandomSource random, float[] positions, int index, float bottom, float top, PoseStack pose, MultiBufferSource source, int light, int overlay) {
		int offset = index * 3;
		float y = positions[offset + 1];
		float clearance = Math.max(0.0F, Math.min(y - bottom, top - y) - ITEM_THICKNESS);
		float tilt = Math.min(ITEM_TILT, clearance / ITEM_MARGIN * Mth.RAD_TO_DEG);
		pose.pushPose();
		pose.translate(positions[offset], y, positions[offset + 2]);
		pose.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
		pose.mulPose(Axis.XP.rotationDegrees(90.0F + Mth.lerp(random.nextFloat(), -tilt, tilt)));
		pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(random.nextFloat(), -ITEM_TILT, ITEM_TILT)));
		pose.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
		items.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, source, level, index);
		pose.popPose();
	}

	/**
	 * 液面顶面逆时针写入四个顶点
	 */
	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, float red, float green, float blue, float alpha, int light) {
		consumer.addVertex(pose, x, y, z)
				.setColor(red, green, blue, alpha)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, 0.0F, 1.0F, 0.0F);
	}
}