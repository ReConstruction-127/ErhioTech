package cn.erhio.unlit_stellaris.common.register.block;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.register.builder.block.ore.OreEntry;
import cn.erhio.unlit_stellaris.common.block.ore.OreBlock;
import top.matcha.material_core.common.material.MiningLevels;

/**
 * 按基底注册模组矿石方块
 */
public class OreBlocks {
	/**
	 * 锡矿石及其石头, 深板岩, 下界和末地变体
	 */
	public static final OreEntry TIN;

	static {
		// 锡矿石
		TIN = StApis.REGISTRATE.oreBlock("tin", OreBlock::new)
				.level(MiningLevels.STONE)
				.color(0xD8D8D8)
				.stone(1)
				.deepslate(2)
				.nether(3)
				.end(4)
				.lang("Tin")
				.register();
	}

	/**
	 * 触发四种基底的锡矿石方块注册
	 */
	public static void init() {
	}
}