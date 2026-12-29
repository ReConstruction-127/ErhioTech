package cn.erhio.stellaris.api.client.fluid;

import com.tterrag.registrate.builders.FluidBuilder;
import net.minecraft.resources.ResourceLocation;

/**
 * 模组流体的客户端扩展, 在 Registrate 默认贴图基础上补充着色
 */
public class StFluidTypeExtension extends FluidBuilder.DefaultFluidTypeExtension {
	/**
	 * 不染色的默认着色值
	 */
	public static final int DEFAULT_TINT = 0xFFFFFFFF;

	/**
	 * 流体着色
	 */
	private final int tint;

	public StFluidTypeExtension(ResourceLocation stillTexture, ResourceLocation flowingTexture) {
		this(stillTexture, flowingTexture, DEFAULT_TINT);
	}

	public StFluidTypeExtension(ResourceLocation stillTexture, ResourceLocation flowingTexture, int tint) {
		super(stillTexture, flowingTexture);
		this.tint = tint;
	}

	/**
	 * 返回流体着色
	 */
	@Override
	public int getTintColor() {
		return tint;
	}
}