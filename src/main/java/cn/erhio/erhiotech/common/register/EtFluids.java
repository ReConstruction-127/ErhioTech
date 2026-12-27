package cn.erhio.erhiotech.common.register;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.client.model.ItemModelGen;
import cn.erhio.erhiotech.api.client.texture.EtFluidTextures;
import cn.erhio.erhiotech.tags.EtFluidTags;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;

public class EtFluids {
	/**
	 * 杂酚油
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> CREOSOTE;

	static {
		CREOSOTE = EtApis.REGISTRATE.fluid(
						"creosote",
						EtFluidTextures.CREOSOTE.getStill(),
						EtFluidTextures.CREOSOTE.getFlowing(),
						(properties, still, flowing) -> {
							return new FluidType(properties);
						},
						BaseFlowingFluid.Flowing::new
				)
				.clientExtension(() -> {
					return () -> {
						return new FluidBuilder.DefaultFluidTypeExtension(
								EtFluidTextures.CREOSOTE.getStill(),
								EtFluidTextures.CREOSOTE.getFlowing()
						);
					};
				})
				.lang("Creosote")
				.source(BaseFlowingFluid.Source::new)
				.bucket()
				.lang("Creosote Bucket")
				.model(ItemModelGen.fluidBucket())
				.tab(EtCreativeTabs.MAIN.getKey())
				.build()
				.tag(EtFluidTags.CREOSOTE)
				.register();
	}

	public static void init() {
	}
}