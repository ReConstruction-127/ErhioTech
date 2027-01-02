package cn.erhio.stellaris.client.texture;

import cn.erhio.stellaris.api.StApis;
import net.minecraft.resources.ResourceLocation;
import top.matcha.material_core.api.client.texture.FluidTexture;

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
	 * 杂酚油
	 */
	public static final FluidTexture CREOSOTE;

	static {
		THICK = FluidTexture.of(
				fluid("thick/flow"),
				fluid("thick/still")
		);

		THIN = FluidTexture.of(
				fluid("thin/flow"),
				fluid("thin/still")
		);

		CREOSOTE = FluidTexture.of(
				fluid("creosote/flow"),
				fluid("creosote/still")
		);
	}

	static ResourceLocation fluid(String path) {
		return StApis.loadResource("fluid/" + path);
	}
}