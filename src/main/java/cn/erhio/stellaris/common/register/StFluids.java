package cn.erhio.stellaris.common.register;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.model.ItemModelGen;
import cn.erhio.stellaris.client.texture.StFluidTextures;
import cn.erhio.stellaris.tags.StFluidTags;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import java.util.List;

public class StFluids {
	/**
	 * 杂酚油
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> CREOSOTE;

	/**
	 * 草木灰碱液
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> LYE;

	/**
	 * 树皮鞣液
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> TANNIN;

	/**
	 * 废碱水
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> SPENT_LYE;

	/**
	 * 污水
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> DIRTY_WATER;

	/**
	 * 废鞣液
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> SPENT_TANNIN;

	/**
     * 老面浸出的酵母液
     */
	public static final FluidEntry<BaseFlowingFluid.Flowing> YEAST_LIQUID;

	private static FluidEntry<BaseFlowingFluid.Flowing> bath(String id, String name, int tint, int index) {
		if (index == 1) {
			return StApis.REGISTRATE.fluid(id, StFluidTextures.THIN)
					.bath(name, tint)
					.register();
		} else if (index == 2) {
			return StApis.REGISTRATE.fluid(id, StFluidTextures.THICK)
					.bath(name, tint)
					.register();
		}
		return null;
	}

	static {
		CREOSOTE = StApis.REGISTRATE.fluid("creosote", StFluidTextures.CREOSOTE)
				.lang("Creosote")
				.source(BaseFlowingFluid.Source::new)
				.bucket()
				.lang("Creosote Bucket")
				.model(ItemModelGen.fluidBucket())
				.tab(StCreativeTabs.MAIN.getKey())
				.build()
				.tag(StFluidTags.CREOSOTE)
				.register();

		YEAST_LIQUID = bath("yeast_liquid", "Yeast Liquid", 0xFFDEB875, 2);

		LYE = bath("lye", "Wood Ash Lye", 0xFFC3B361, 1);

		TANNIN = bath("tannin", "Bark Tanning Liquor", 0xFFB56832, 1);

		SPENT_LYE = bath("spent_lye", "Spent Lye", 0xFF827843, 2);

		DIRTY_WATER = bath("dirty_water", "Dirty Water", 0xFF77705B, 2);

		SPENT_TANNIN = bath("spent_tannin", "Spent Tanning Liquor", 0xFF684033, 1);
	}

	/**
	 * 槽液没有世界中的流动方块
	 */
	public static boolean isBath(Fluid fluid) {
		for (FluidEntry<?> bath : BATHS) {
			if (fluid == bath.getSource()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 木槽和桶的能力注册共用同一组流体
	 */
	public static final List<FluidEntry<?>> BATHS = List.of(
			YEAST_LIQUID,
			LYE,
			TANNIN,
			SPENT_LYE,
			DIRTY_WATER,
			SPENT_TANNIN
	);

	public static void init() {
	}
}