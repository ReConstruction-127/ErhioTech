package cn.erhio.stellaris.common.register;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.common.block.drying_rack.DryingRackBlockEntity;
import cn.erhio.stellaris.common.block.drying_rack.DryingRackRenderer;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlockEntity;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelRenderer;
import cn.erhio.stellaris.common.block.pit_kiln.PitKilnBlockEntity;
import cn.erhio.stellaris.common.block.pit_kiln.PitKilnRenderer;
import cn.erhio.stellaris.common.block.stone_mill.StoneMillBlockEntity;
import cn.erhio.stellaris.common.block.stone_mill.StoneMillRenderer;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlockEntity;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughRenderer;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

/**
 * 方块实体类型和客户端渲染器的注册入口
 */
public class StBlockEntities {
	/**
	 * 晾晒架
	 */
	public static final BlockEntityEntry<DryingRackBlockEntity> DRYING_RACK;

	/**
	 * 坑窑库存和烧制计时
	 */
	public static final BlockEntityEntry<PitKilnBlockEntity> PIT_KILN;

	/**
	 * 手推石磨库存和研磨进度
	 */
	public static final BlockEntityEntry<StoneMillBlockEntity> STONE_MILL;

	/**
	 * 木槽库存与浴液
	 */
	public static final BlockEntityEntry<WoodenTroughBlockEntity> WOODEN_TROUGH;

	/**
	 * 木桶
     */
	public static final BlockEntityEntry<FermentationBarrelBlockEntity> FERMENTATION_BARREL;

	static {
		FERMENTATION_BARREL = StApis.REGISTRATE.blockEntity("fermentation_barrel", FermentationBarrelBlockEntity::new)
				.renderer(() -> FermentationBarrelRenderer::new)
				.validBlock(FunctionalBlocks.FERMENTATION_BARREL)
				.register();

		WOODEN_TROUGH = StApis.REGISTRATE.blockEntity("wooden_trough", WoodenTroughBlockEntity::new)
				.renderer(() -> WoodenTroughRenderer::new)
				.validBlock(FunctionalBlocks.WOODEN_TROUGH)
				.register();

		// 坑窑
		PIT_KILN = StApis.REGISTRATE.blockEntity("pit_kiln", PitKilnBlockEntity::new)
				.renderer(() -> PitKilnRenderer::new)
				.validBlock(FunctionalBlocks.PIT_KILN)
				.register();

		// 晾晒架
		DRYING_RACK = StApis.REGISTRATE.blockEntity("drying_rack", DryingRackBlockEntity::new)
				.renderer(() -> DryingRackRenderer::new)
				.validBlock(FunctionalBlocks.DRYING_RACK)
				.register();

		// 手推石磨
		STONE_MILL = StApis.REGISTRATE.blockEntity("stone_mill", StoneMillBlockEntity::new)
				.renderer(() -> StoneMillRenderer::new)
				.validBlock(FunctionalBlocks.STONE_MILL)
				.register();
	}

	/**
	 * 触发方块实体及其客户端渲染器的注册
	 */
	public static void init() {
	}
}