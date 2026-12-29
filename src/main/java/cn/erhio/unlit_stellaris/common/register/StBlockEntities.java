package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.block.drying_rack.DryingRackBlockEntity;
import cn.erhio.unlit_stellaris.common.block.drying_rack.DryingRackRenderer;
import cn.erhio.unlit_stellaris.common.block.pit_kiln.PitKilnBlockEntity;
import cn.erhio.unlit_stellaris.common.block.pit_kiln.PitKilnRenderer;
import cn.erhio.unlit_stellaris.common.block.stone_mill.StoneMillBlockEntity;
import cn.erhio.unlit_stellaris.common.block.stone_mill.StoneMillRenderer;
import cn.erhio.unlit_stellaris.common.block.wooden_trough.WoodenTroughBlockEntity;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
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

	static {
		WOODEN_TROUGH = StApis.REGISTRATE.blockEntity("wooden_trough", WoodenTroughBlockEntity::new)
				.validBlock(FunctionalBlocks.WOODEN_TROUGH)
				.register();

		// 坑窑
		PIT_KILN = StApis.REGISTRATE.blockEntity("pit_kiln", PitKilnBlockEntity::new)
				.renderer(() -> {
					return PitKilnRenderer::new;
				})
				.validBlock(FunctionalBlocks.PIT_KILN)
				.register();

		// 晾晒架
		DRYING_RACK = StApis.REGISTRATE.blockEntity("drying_rack", DryingRackBlockEntity::new)
				.renderer(() -> {
					return DryingRackRenderer::new;
				})
				.validBlock(FunctionalBlocks.DRYING_RACK)
				.register();

		// 手推石磨
		STONE_MILL = StApis.REGISTRATE.blockEntity("stone_mill", StoneMillBlockEntity::new)
				.renderer(() -> {
					return StoneMillRenderer::new;
				})
				.validBlock(FunctionalBlocks.STONE_MILL)
				.register();
	}

	/**
	 * 触发方块实体及其客户端渲染器的注册
	 */
	public static void init() {
	}
}