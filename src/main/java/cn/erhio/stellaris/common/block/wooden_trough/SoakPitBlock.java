package cn.erhio.stellaris.common.block.wooden_trough;

import cn.erhio.stellaris.api.block.BasicBlock;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;

/**
 * 每格砂砾只能接纳四桶废液
 */
public class SoakPitBlock extends BasicBlock {
	/**
	 * 已处理桶数
	 */
	public static final IntegerProperty LOAD = IntegerProperty.create("load", 1, 4);

	/**
	 * 由首次排液替换砂砾
	 */
	public SoakPitBlock(Properties properties) {
		super(Properties.ofFullCopy(Blocks.GRAVEL)
				.noLootTable()
				.pushReaction(PushReaction.BLOCK));
		registerDefaultState(defaultBlockState()
				.setValue(LOAD, 1));
	}

	/**
	 * 已处理桶数随方块状态保存
	 */
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LOAD);
	}

	public static <T extends SoakPitBlock> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> genBlockState() {
		return (context, provider) -> {
			provider.simpleBlock(context.get(), provider.models().cubeAll("soak_pit", provider.modLoc("block/soak_pit")));
		};
	}
}