package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.api.client.texture.StFluidTextures;
import cn.erhio.unlit_stellaris.tags.StFluidTags;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;

public class StFluids {
	/**
	 * 杂酚油
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> CREOSOTE;

	static {
		CREOSOTE = StApis.REGISTRATE.fluid(
						"creosote",
						StFluidTextures.CREOSOTE.getStill(),
						StFluidTextures.CREOSOTE.getFlowing(),
						(properties, still, flowing) -> {
							return new FluidType(properties);
						},
						BaseFlowingFluid.Flowing::new
				)
				.clientExtension(() -> {
					return () -> {
						return new FluidBuilder.DefaultFluidTypeExtension(
								StFluidTextures.CREOSOTE.getStill(),
								StFluidTextures.CREOSOTE.getFlowing()
						);
					};
				})
				.lang("Creosote")
				.source(BaseFlowingFluid.Source::new)
				.bucket()
				.lang("Creosote Bucket")
				.model(ItemModelGen.fluidBucket())
				.tab(StCreativeTabs.MAIN.getKey())
				.build()
				.tag(StFluidTags.CREOSOTE)
				.register();
	}

	public static void init() {
	}
}