package cn.erhio.unlit_stellaris.common.block.stone_mill;

import cn.erhio.unlit_stellaris.api.StApis;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * 方块和物品共用完整石磨, 仅上盘和摇柄转动
 */
public class StoneMillModel extends GeoModel<StoneMillBlockEntity> {
	private static final ResourceLocation MODEL = StApis.loadResource("geo/stone_mill.geo.json");
	private static final ResourceLocation TEXTURE = StApis.loadResource("textures/block/stone_mill.png");
	private static final ResourceLocation ANIMATION = StApis.loadResource("animations/stone_mill.animation.json");

	/**
	 * 加载含固定底座和旋转上盘的石磨
	 */
	@Override
	public ResourceLocation getModelResource(StoneMillBlockEntity mill) {
		return MODEL;
	}

	/**
	 * 读取全部部件共用的贴图
	 */
	@Override
	public ResourceLocation getTextureResource(StoneMillBlockEntity mill) {
		return TEXTURE;
	}

	/**
	 * 从石磨自身的累计圈数计算骨骼角度
	 */
	@Override
	public void setCustomAnimations(StoneMillBlockEntity mill, long instanceId, AnimationState<StoneMillBlockEntity> state) {
		double phase = mill.rotationAt(state.getPartialTick()) % 1.0D;
		getBone("runner").ifPresent((bone) -> {
			bone.setRotY((float) (-phase * Math.TAU));
		});
	}

	/**
	 * 保留模型动画资源入口, 上盘使用程序动画
	 */
	@Override
	public ResourceLocation getAnimationResource(StoneMillBlockEntity mill) {
		return ANIMATION;
	}
}