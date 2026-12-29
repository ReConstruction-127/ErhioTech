package cn.erhio.stellaris.api.fluid;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * 模组的流体类型
 */
public class StFluidType extends FluidType {
	public StFluidType(FluidType.Properties properties) {
		super(properties);
	}

	/**
	 * 作为流体构建器的类型工厂使用
	 */
	public static StFluidType create(FluidType.Properties properties, ResourceLocation stillTexture, ResourceLocation flowingTexture) {
		return new StFluidType(properties);
	}
}