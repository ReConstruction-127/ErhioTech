package cn.erhio.erhiotech.api.client.texture;

import cn.erhio.erhiotech.api.EtApis;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;

@Getter
@AllArgsConstructor
public class EtFluidTextures {
	private final ResourceLocation flowing;
	private final ResourceLocation still;

	public static final EtFluidTextures CREOSOTE;

	static {
		CREOSOTE = of(
				EtApis.loadResource("fluid/creosote/flow"),
				EtApis.loadResource("fluid/creosote/still")
		);
	}

	public static EtFluidTextures of(ResourceLocation flowing, ResourceLocation still) {
		return new EtFluidTextures(flowing, still);
	}
}