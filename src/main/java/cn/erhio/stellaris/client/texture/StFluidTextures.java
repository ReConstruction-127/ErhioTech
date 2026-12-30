package cn.erhio.stellaris.client.texture;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.texture.FluidTexture;
import net.minecraft.resources.ResourceLocation;
import top.matcha.material_core.MaterialCore;

public class StFluidTextures {
	/**
	 * 粘稠流体(熔岩)
	 */
	public static final FluidTexture THICK;

	/**
	 * 轻薄流体(水)
	 */
	public static final FluidTexture THIN;

	/**
	 * 熔融
	 */
	public static final FluidTexture MOLENT;

	/**
	 * 杂酚油
	 */
	public static final FluidTexture CREOSOTE;

	static {
		THICK = FluidTexture.of(
				loadFluid("thick/flow"),
				loadFluid("thick/still")
		);

		THIN = FluidTexture.of(
				loadFluid("thin/flow"),
				loadFluid("thin/still")
		);

		MOLENT = FluidTexture.of(
				MaterialCore.loadResource("fluid/molent/flow"),
				MaterialCore.loadResource("fluid/molent/still")
		);

		CREOSOTE = FluidTexture.of(
				loadFluid("creosote/flow"),
				loadFluid("creosote/still")
		);
	}

	public static ResourceLocation loadFluid(String path) {
		return StApis.loadResource("fluid/" + path);
	}
}