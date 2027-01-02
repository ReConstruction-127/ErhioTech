package cn.erhio.stellaris.common.block.crucible;

import cn.erhio.stellaris.api.block.BasicBlock;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 可独立放置的陶坩埚方块
 */
public class CeramicCrucibleBlock extends BasicBlock {
	/**
	 * 设置赤陶质感的方块属性
	 */
	public CeramicCrucibleBlock(Properties properties) {
		super(properties.mapColor(MapColor.COLOR_ORANGE)
				.strength(1.25F)
				.sound(SoundType.STONE)
				.noOcclusion());
	}

	/**
	 * 与模型对齐的坩埚底和四壁
	 */
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.or(
				box(2, 0, 2, 14, 1, 14),
				box(2, 1, 2, 3, 12, 14),
				box(13, 1, 2, 14, 12, 14),
				box(3, 1, 2, 13, 12, 3),
				box(3, 1, 13, 13, 12, 14)
		);
	}

	/**
	 * 复用已有陶坩埚方块模型
	 */
	public static <T extends CeramicCrucibleBlock> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> genBlockState() {
		return (context, provider) -> {
			provider.simpleBlock(context.get(), provider.models().getExistingFile(provider.modLoc("block/crucible/ceramic")));
		};
	}
}