package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.api.client.texture.StFluidTextures;
import cn.erhio.unlit_stellaris.tags.StFluidTags;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.List;

public class StFluids {
	/**
	 * 杂酚油
	 */
	public static final FluidEntry<BaseFlowingFluid.Flowing> CREOSOTE;

	/**
     * 草木灰碱液
     */
	public static final FluidEntry<BaseFlowingFluid.Flowing> LYE = bath("lye", "Wood Ash Lye", 0xFFC3B361);

	/**
     * 树皮鞣液
     */
	public static final FluidEntry<BaseFlowingFluid.Flowing> TANNIN = bath("tannin", "Bark Tanning Liquor", 0xFFB56832);

	/**
     * 废碱水
     */
	public static final FluidEntry<BaseFlowingFluid.Flowing> SPENT_LYE = bath("spent_lye", "Spent Lye", 0xFF827843);

	/**
     * 污水
     */
	public static final FluidEntry<BaseFlowingFluid.Flowing> DIRTY_WATER = bath("dirty_water", "Dirty Water", 0xFF77705B);

	/**
     * 废鞣液
     */
	public static final FluidEntry<BaseFlowingFluid.Flowing> SPENT_TANNIN = bath("spent_tannin", "Spent Tanning Liquor", 0xFF684033);

	/**
     * 木槽和桶的能力注册共用同一组流体
     */
	public static final List<FluidEntry<?>> BATHS = List.of(LYE, TANNIN, SPENT_LYE, DIRTY_WATER, SPENT_TANNIN);

	/**
	 * 统一注册浴液及其动态着色桶, 不生成流体方块
     */
	private static FluidEntry<BaseFlowingFluid.Flowing> bath(String id, String name, int tint) {
		return StApis.REGISTRATE.fluid(id, StApis.loadVanilla("block/water_still"),
						StApis.loadVanilla("block/water_flow"), (properties, still, flowing) -> {
							return new FluidType(properties);
						}, BaseFlowingFluid.Flowing::new)
				.clientExtension(() -> {
					return () -> {
						return new FluidBuilder.DefaultFluidTypeExtension(StApis.loadVanilla("block/water_still"),
								StApis.loadVanilla("block/water_flow")) {
							/**
                             * 使用对应浴液的颜色区分原液与废液
                             */
							@Override
							public int getTintColor() {
								return tint;
							}
						};
					};
				})
				.lang(name)
				.source(BaseFlowingFluid.Source::new)
				.noBlock()
				.bucket((fluid, properties) -> {
					return new BucketItem(fluid, properties) {
						/**
                         * 槽液只能转移到容器或渗坑, 禁止向世界放置空气
                         */
						@Override
						public boolean emptyContents(Player player, Level level, BlockPos pos, BlockHitResult hit, ItemStack container) {
							return false;
						}
					};
				})
				.lang(name + " Bucket")
				.model(ItemModelGen.fluidBucket())
				.color(() -> {
					return DynamicFluidContainerModel.Colors::new;
				})
				.tab(StCreativeTabs.MAIN.getKey())
				.build()
				.register();
	}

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

	public static void init() {
	}
}