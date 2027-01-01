package cn.erhio.stellaris.common.block.stone_mill;

import cn.erhio.stellaris.api.block.entity.BasicEntityBlock;
import cn.erhio.stellaris.api.data.context.UseContext;
import cn.erhio.stellaris.common.register.StBlockEntities;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.providers.RegistrateItemModelProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

/**
 * 石磨方块
 */
public class StoneMillBlock extends BasicEntityBlock<StoneMillBlockEntity> {
	/**
	 * 磨盘与摇柄共用一套选取和碰撞轮廓
	 */
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.or(
				box(0, 0, 0, 16, 4, 16),
				box(1, 4, 3, 15, 8, 13),
				box(3, 4, 1, 13, 8, 15),
				box(2, 8, 4, 14, 12, 12),
				box(4, 8, 2, 12, 12, 14),
				box(10, 12, 5, 12, 16, 7)
		);
	}

	/**
	 * 石磨未占满整格, 保留周围方块的可见面
	 */
	public StoneMillBlock(Properties properties) {
		super(Properties.ofFullCopy(Blocks.STONE)
				.noOcclusion());
	}

	/**
	 * 返回石磨方块实体类型
	 */
	@Override
	public BlockEntityType<StoneMillBlockEntity> getBlockEntityType() {
		return StBlockEntities.STONE_MILL.get();
	}

	/**
	 * 提供方块实体查询类型
	 */
	@Override
	public Class<StoneMillBlockEntity> getBlockEntityClass() {
		return StoneMillBlockEntity.class;
	}

	/**
	 * 普通右击推进研磨, 潜行取料交给交互事件
	 */
	@Override
	public InteractionResult useOn(UseContext context) {
		StoneMillBlockEntity mill = getBlockEntity(context.getLevel(), context.getPos());
		Player player = context.getPlayer();
		if (mill == null || player == null || player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		if (!mill.getInput().isEmpty()) {
			if (!context.isClient() && mill.turn()) {
				context.getLevel().playSound(null, context.getPos(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.5F, 0.8F);
			}
			return InteractionResult.sidedSuccess(context.isClient());
		}
		return InteractionResult.PASS;
	}

	/**
	 * 仅在服务端拆除时返还库存
	 */
	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!level.isClientSide() && !state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof StoneMillBlockEntity mill) {
			mill.dropContents(level, pos);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}

	/**
	 * 烘焙模型只提供破坏粒子, 整台石磨由 GeckoLib 绘制
	 */
	public static <T extends StoneMillBlock> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> genBlockState() {
		return (context, provider) -> {
			ModelFile model = provider.models().getBuilder(context.getName())
					.texture("particle", provider.mcLoc("block/andesite"));

			provider.getVariantBuilder(context.get()).forAllStates((state) -> {
				return ConfiguredModel.builder()
						.modelFile(model)
						.build();
			});
		};
	}

	/**
	 * 沿用原版箱子的物品显示变换, 实际几何由石磨渲染器提供
	 *
	 * @param <T>
	 * @return
	 */
	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> genModel() {
		return (context, provider) -> {
			provider.withExistingParent(context.getName(), provider.mcLoc("item/chest"))
					.texture("particle", provider.mcLoc("block/andesite"));
		};
	}
}