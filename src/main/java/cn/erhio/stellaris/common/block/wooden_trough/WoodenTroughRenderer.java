package cn.erhio.stellaris.common.block.wooden_trough;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.textures.FluidSpriteCache;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 按槽内浴液直接绘制液面
 */
public class WoodenTroughRenderer implements BlockEntityRenderer<WoodenTroughBlockEntity> {
	private static final float EDGE = 2.0F / 16.0F;
	private static final float FLOOR = 2.0F / 16.0F;
	private static final float DEPTH = 8.0F / 16.0F;

	/**
	 * 渲染器只读取槽内浴液, 不依赖额外上下文
	 */
	public WoodenTroughRenderer(BlockEntityRendererProvider.Context context) {
	}

	/**
	 * 液面高度随液量线性升高, 贴图与染色取自流体自身
	 */
	@Override
	public void render(WoodenTroughBlockEntity trough, float partialTick, PoseStack pose, MultiBufferSource source, int light, int overlay) {
		renderFluid(trough.getLevel(), trough.getBlockPos(), trough.bath(), pose, source, light);
	}

	/**
     * 复用木槽的液面绘制到其他木制液体容器
     */
	public static void renderFluid(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
			FluidStack bath, PoseStack pose, MultiBufferSource source, int light) {
		if (bath.isEmpty()) {
			return;
		}
		FluidState state = bath.getFluid().defaultFluidState();
		TextureAtlasSprite sprite = FluidSpriteCache.getFluidSprites(level, pos, state)[0];
		int tint = IClientFluidTypeExtensions.of(state).getTintColor(state, level, pos);
		float red = (tint >> 16 & 0xFF) / 255.0F;
		float green = (tint >> 8 & 0xFF) / 255.0F;
		float blue = (tint & 0xFF) / 255.0F;
		float alpha = (tint >>> 24) / 255.0F;
		float top = FLOOR + DEPTH * bath.getAmount() / WoodenTroughBlockEntity.CAPACITY;
		float from = EDGE;
		float to = 1.0F - EDGE;
		float u0 = sprite.getU(EDGE);
		float u1 = sprite.getU(1.0F - EDGE);
		float v0 = sprite.getV(EDGE);
		float v1 = sprite.getV(1.0F - EDGE);
		VertexConsumer consumer = source.getBuffer(RenderType.translucent());
		PoseStack.Pose last = pose.last();
		vertex(consumer, last, from, top, from, u0, v0, red, green, blue, alpha, light);
		vertex(consumer, last, from, top, to, u0, v1, red, green, blue, alpha, light);
		vertex(consumer, last, to, top, to, u1, v1, red, green, blue, alpha, light);
		vertex(consumer, last, to, top, from, u1, v0, red, green, blue, alpha, light);
	}

	/**
	 * 液面顶面逆时针写入四个顶点
	 */
	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, float red, float green, float blue, float alpha, int light) {
		consumer.addVertex(pose, x, y, z)
				.setColor(red, green, blue, alpha)
				.setUv(u, v)
				.setLight(light)
				.setNormal(pose, 0.0F, 1.0F, 0.0F);
	}
}