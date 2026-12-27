package cn.erhio.erhiotech.common.register;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.common.block.drying_rack.DryingRackBlockEntity;
import cn.erhio.erhiotech.common.block.drying_rack.DryingRackRenderer;
import cn.erhio.erhiotech.common.register.block.FunctionalBlocks;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

/**
 * 方块实体类型和客户端渲染器的注册入口
 */
public class EtBlockEntities {
	/**
	 * 与晾晒架方块绑定的方块实体注册项
	 */
	public static final BlockEntityEntry<DryingRackBlockEntity> DRYING_RACK;

	static {
		// 飒晒架
		DRYING_RACK = EtApis.REGISTRATE.blockEntity("drying_rack", DryingRackBlockEntity::new)
				.renderer(() -> {
					return DryingRackRenderer::new;
				})
				.validBlock(FunctionalBlocks.DRYING_RACK)
				.register();
	}

	/**
	 * 触发晾晒架方块实体及其客户端渲染器的注册
	 */
	public static void init() {
	}
}