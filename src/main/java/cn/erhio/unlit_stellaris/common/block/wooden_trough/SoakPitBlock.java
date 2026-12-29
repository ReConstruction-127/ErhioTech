package cn.erhio.unlit_stellaris.common.block.wooden_trough;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;

/**
 * 每格砂砾只能接纳四桶废液
 */
public class SoakPitBlock extends Block {
    /**
     * 已处理桶数
     */
	public static final IntegerProperty LOAD = IntegerProperty.create("load", 1, 4);

	/**
	 * 由首次排液替换砂砾
	 */
	public SoakPitBlock(Properties properties) {
		super(Properties.ofFullCopy(Blocks.GRAVEL).noLootTable().pushReaction(PushReaction.BLOCK));
		registerDefaultState(defaultBlockState().setValue(LOAD, 1));
	}

	/**
	 * 已处理桶数随方块状态保存
	 */
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LOAD);
	}
}