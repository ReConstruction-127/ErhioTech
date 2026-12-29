package cn.erhio.stellaris.api.client.texture;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;

@Getter
@AllArgsConstructor
public class FluidTexture {
	private final ResourceLocation flowing;
	private final ResourceLocation still;

	public static FluidTexture of(ResourceLocation flowing, ResourceLocation still) {
		return new FluidTexture(flowing, still);
	}
}