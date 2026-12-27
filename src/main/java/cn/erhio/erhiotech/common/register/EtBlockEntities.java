package cn.erhio.erhiotech.common.register;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.common.block.drying_rack.DryingRackBlockEntity;
import cn.erhio.erhiotech.common.block.drying_rack.DryingRackRenderer;
import cn.erhio.erhiotech.common.block.pit_kiln.PitKilnBlockEntity;
import cn.erhio.erhiotech.common.block.pit_kiln.PitKilnRenderer;
import cn.erhio.erhiotech.common.register.block.FunctionalBlocks;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

/**
 * 方块实体类型和客户端渲染器的注册入口
 */
public class EtBlockEntities {
	/**
	 * 晾晒架
	 */
	public static final BlockEntityEntry<DryingRackBlockEntity> DRYING_RACK;

	/**
	 * 坑窑库存和烧制计时
	 */
	public static final BlockEntityEntry<PitKilnBlockEntity> PIT_KILN;

	static {
		// 坑窑
		PIT_KILN = EtApis.REGISTRATE.blockEntity("pit_kiln", PitKilnBlockEntity::new)
				.renderer(() -> {
					return PitKilnRenderer::new;
				})
				.validBlock(FunctionalBlocks.PIT_KILN)
				.register();

		// 晾晒架
		DRYING_RACK = EtApis.REGISTRATE.blockEntity("drying_rack", DryingRackBlockEntity::new)
				.renderer(() -> {
					return DryingRackRenderer::new;
				})
				.validBlock(FunctionalBlocks.DRYING_RACK)
				.register();
	}

	/**
	 * 触发方块实体及其客户端渲染器的注册
	 */
	public static void init() {
	}
}