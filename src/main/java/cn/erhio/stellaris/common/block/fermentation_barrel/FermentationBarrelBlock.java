package cn.erhio.stellaris.common.block.fermentation_barrel;

import cn.erhio.stellaris.api.block.entity.BasicEntityBlock;
import cn.erhio.stellaris.api.data.context.UseContext;
import cn.erhio.stellaris.common.register.StBlockEntities;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

/**
 * 投料和取料都在世界内完成
 */
public class FermentationBarrelBlock extends BasicEntityBlock<FermentationBarrelBlockEntity> {
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	private static final VoxelShape BODY = box(1, 0, 1, 15, 14, 15);
	private static final VoxelShape CLOSED = box(1, 0, 1, 15, 16, 15);

	/**
	 * 放下时默认开盖
	 */
	public FermentationBarrelBlock(Properties properties) {
		super(Properties.ofFullCopy(Blocks.OAK_PLANKS)
				.noOcclusion()
				.pushReaction(PushReaction.BLOCK));
		registerDefaultState(defaultBlockState()
				.setValue(OPEN, true));
	}

	/**
	 * 桶盖状态独立于发酵进度
	 */
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(OPEN);
	}

	/**
	 * 开盖后物品落到桶口
	 */
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(OPEN) ? BODY : CLOSED;
	}

	/**
	 * 绑定木桶实体
	 */
	@Override
	public BlockEntityType<FermentationBarrelBlockEntity> getBlockEntityType() {
		return StBlockEntities.FERMENTATION_BARREL.get();
	}

	/**
	 * 用于安全查询方块实体
	 */
	@Override
	public Class<FermentationBarrelBlockEntity> getBlockEntityClass() {
		return FermentationBarrelBlockEntity.class;
	}

	/**
	 * 主手空手切换盖子, 潜行取回开盖桶里的原料
	 */
	@Override
	public InteractionResult useOn(UseContext context) {
		if (context.getHand() != InteractionHand.MAIN_HAND || !context.getStack().isEmpty()) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		BlockPos pos = context.getPos();
		if (!context.isClient() && level.getBlockEntity(pos) instanceof FermentationBarrelBlockEntity barrel) {
			boolean open = context.getState().getValue(OPEN);
			if (open && context.getPlayer().isShiftKeyDown()) {
				barrel.withdraw(context.getPlayer());
			} else if (barrel.toggle(open, context.getPlayer())) {
				level.setBlock(pos, context.getState().setValue(OPEN, !open), 3);
				level.playSound(null, pos, open ? SoundEvents.BARREL_CLOSE : SoundEvents.BARREL_OPEN,
						SoundSource.BLOCKS, 0.6F, 1.0F);
			}
		}
		return InteractionResult.sidedSuccess(context.isClient());
	}

	/**
	 * 拆桶与开盖使用相同的变质判定
	 */
	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
		if (!level.isClientSide() && !state.is(next.getBlock())
				&& level.getBlockEntity(pos) instanceof FermentationBarrelBlockEntity barrel) {
			barrel.release(true);
		}
		super.onRemove(state, level, pos, next, moving);
	}

	/**
	 * 用桶盖模型区分两种状态
	 */
	public static <T extends FermentationBarrelBlock> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> genBlockState() {
		return (context, provider) -> {
			ModelFile open = provider.models().getExistingFile(provider.modLoc("block/fermentation_barrel/open"));
			ModelFile closed = provider.models().getExistingFile(provider.modLoc("block/fermentation_barrel/closed"));
			provider.getVariantBuilder(context.get()).forAllStates((state) -> {
				return ConfiguredModel.builder().modelFile(state.getValue(OPEN) ? open : closed).build();
			});
		};
	}
}