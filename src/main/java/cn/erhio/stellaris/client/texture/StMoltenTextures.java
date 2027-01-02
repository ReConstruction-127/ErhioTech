package cn.erhio.stellaris.client.texture;

import cn.erhio.stellaris.api.StApis;
import net.minecraft.resources.ResourceLocation;
import top.matcha.material_core.api.client.texture.FluidTexture;

public class StMoltenTextures {
	/**
	 * 铁
	 */
	public static final FluidTexture IRON;

	static {
		IRON = FluidTexture.of(molten("iron/flow"), molten("iron/still"));
	}

	static ResourceLocation molten(String path) {
		return StApis.loadResource("fluid/molten/" + path);
	}
}