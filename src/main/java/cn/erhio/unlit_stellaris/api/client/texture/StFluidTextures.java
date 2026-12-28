package cn.erhio.unlit_stellaris.api.client.texture;

import cn.erhio.unlit_stellaris.api.StApis;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;

@Getter
@AllArgsConstructor
public class StFluidTextures {
	private final ResourceLocation flowing;
	private final ResourceLocation still;

	public static final StFluidTextures CREOSOTE;

	static {
		CREOSOTE = of(
				StApis.loadResource("fluid/creosote/flow"),
				StApis.loadResource("fluid/creosote/still")
		);
	}

	public static StFluidTextures of(ResourceLocation flowing, ResourceLocation still) {
		return new StFluidTextures(flowing, still);
	}
}