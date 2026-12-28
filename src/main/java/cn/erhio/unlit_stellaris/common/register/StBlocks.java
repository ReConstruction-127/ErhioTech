package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.common.register.block.ArchitectureBlocks;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.unlit_stellaris.common.register.block.OreBlocks;
import cn.erhio.unlit_stellaris.common.register.block.SurfaceBlocks;

/**
 * 模组方块的统一注册入口
 */
public class StBlocks {
	/**
	 * 初始化矿石, 建筑方块, 地表资源和功能方块的注册
	 */
	public static void init() {
		OreBlocks.init();
		ArchitectureBlocks.init();
		SurfaceBlocks.init();
		FunctionalBlocks.init();
	}
}