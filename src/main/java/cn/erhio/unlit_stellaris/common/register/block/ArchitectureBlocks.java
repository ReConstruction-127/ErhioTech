package cn.erhio.unlit_stellaris.common.register.block;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.block.architecture.ArchitectureBlock;
import cn.erhio.unlit_stellaris.api.register.builder.block.architecture.ArchitectureEntry;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import cn.erhio.unlit_stellaris.utils.block.MiningTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import top.matcha.material_core.common.material.MiningLevels;

/**
 * 模组建筑方块的注册入口
 */
public class ArchitectureBlocks {
	/**
	 * 焦炉砖及其建筑变体的注册项
	 */
	public static final ArchitectureEntry<ArchitectureBlock> COKE_OVEN_BRICKS;

	static {
		// 焦炉砖
		COKE_OVEN_BRICKS = StApis.REGISTRATE.architecture("coke_oven_bricks", ArchitectureBlock::new)
				.wall()
				.slab()
				.stairs()
				.texture(StApis.loadMachine("coke_oven/bricks"))
				.toolLevel(MiningLevels.WOOD)
				.toolType(MiningTypes.PICKAXE)
				.tab(StCreativeTabs.ARCHITECTURES.getKey())
				.lang("Coke Oven Bricks")
				.properties((properties) -> {
					return BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS)
							.sound(SoundType.DEEPSLATE_BRICKS);
				})
				.register();
	}

	/**
	 * 触发焦炉砖及其台阶, 楼梯和墙的注册
	 */
	public static void init() {
	}
}