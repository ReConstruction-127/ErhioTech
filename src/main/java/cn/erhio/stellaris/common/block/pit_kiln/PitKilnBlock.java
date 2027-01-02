package cn.erhio.stellaris.common.block.pit_kiln;

import cn.erhio.stellaris.api.block.entity.BasicEntityBlock;
import cn.erhio.stellaris.common.register.StBlockEntities;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

/**
 * 占用土坑内的空气格, 土壁和坑底保留原方块
 */
public class PitKilnBlock extends BasicEntityBlock<PitKilnBlockEntity> {
	public static final int LAYERS = 4;
	static final int SMELTING_OFFSET = LAYERS * 2;
	public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, SMELTING_OFFSET + 5);
	private static final VoxelShape[] SHAPES = createShapes();

	/**
	 * 每束草增加 3 像素高度, 每根木头从北向南占据 4 像素宽度
	 */
	private static VoxelShape[] createShapes() {
		VoxelShape[] shapes = new VoxelShape[LAYERS * 2 + 1];
		shapes[0] = box(0, 0, 0, 16, 2, 16);
		for (int i = 1; i <= LAYERS; i++) {
			shapes[i] = box(0, 0, 0, 16, i * 3, 16);
		}
		for (int i = 1; i <= LAYERS; i++) {
			shapes[LAYERS + i] = Shapes.or(shapes[LAYERS], box(0, 12, 0, 16, 16, i * 4));
		}
		return shapes;
	}

	/**
	 * 空坑仅渲染坯体, 满窑使用完整模型, 点火不改变几何形状
	 */
	public static <T extends PitKilnBlock> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> genBlockState() {
		return (context, provider) -> {
			ModelFile empty = provider.models().getBuilder("pit_kiln").texture("particle", provider.mcLoc("block/dirt"));
			provider.getVariantBuilder(context.get()).forAllStatesExcept((state) -> {
				int stage = state.getValue(STAGE);
				ModelFile model = empty;
				if (stage > SMELTING_OFFSET) {
					String name = "block/pit_kiln/smelting/smelting_" + (stage - SMELTING_OFFSET);
					model = provider.models().getExistingFile(provider.modLoc(name));
				} else if (stage > 0) {
					String name = stage == LAYERS * 2 ? "pit_kiln" : "stage_" + stage;
					model = provider.models().getExistingFile(provider.modLoc("block/pit_kiln/" + name));
				}
				return ConfiguredModel.builder().modelFile(model).build();
			}, LIT);
		};
	}

	/**
	 * 禁止活塞搬运, 烧制时发光
	 */
	public PitKilnBlock(Properties properties) {
		super(properties.dynamicShape().noOcclusion().noLootTable().strength(0.5F)
				.pushReaction(PushReaction.BLOCK).lightLevel(litBlockEmission(13)));
	}

	/**
	 * 点火中的坑窑会灼伤站在上面的生物
	 */
	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (state.getValue(LIT) && entity instanceof LivingEntity living) {
			living.hurt(level.damageSources().hotFloor(), 1.0F);
		}
		super.stepOn(level, pos, state, entity);
	}

	/**
	 * 点火中的坑窑会持续灼伤接触到的生物
	 */
	@Override
	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (state.getValue(LIT) && entity instanceof LivingEntity living) {
			living.hurt(level.damageSources().hotFloor(), 1.0F);
		}
		super.entityInside(state, level, pos, entity);
	}

	/**
	 * 仅允许在空坑内用有烧制配方的原料开窑
	 */
	public static boolean canStart(Level level, BlockPos floor, ItemStack stack) {
		BlockPos pos = floor.above();
		return !stack.isEmpty() && level.getBlockState(floor).is(BlockTags.DIRT)
				&& level.isEmptyBlock(pos) && enclosed(level, pos)
				&& (PitKilnBlockEntity.find(level, stack, null) != null || PitSmelting.canStart(level, stack));
	}

	/**
	 * 校验坑底及四面土壁
	 */
	private static boolean enclosed(BlockGetter level, BlockPos pos) {
		for (Direction side : Direction.values()) {
			if (side != Direction.UP && !level.getBlockState(pos.relative(side)).is(BlockTags.DIRT)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 在服务端统一处理开窑和后续交互, 避免点火工具在坑顶放火
	 */
	public static void interact(Level level, BlockPos hit, Player player, InteractionHand hand, Vec3 hitPoint) {
		if (level.isClientSide()) {
			return;
		}
		boolean opening = !level.getBlockState(hit).is(FunctionalBlocks.PIT_KILN.get());
		BlockPos pos = opening ? hit.above() : hit;
		if (!level.mayInteract(player, pos) || !enclosed(level, pos)) {
			return;
		}
		if (opening && !level.setBlockAndUpdate(pos, FunctionalBlocks.PIT_KILN.get().defaultBlockState())) {
			return;
		}
		if (level.getBlockEntity(pos) instanceof PitKilnBlockEntity kiln) {
			kiln.use(player, hand, hitPoint);
		}
	}

	/**
	 * 坑底或任意土壁被拆时移除坑窑
	 */
	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos other) {
		if (direction != Direction.UP && !neighbor.is(BlockTags.DIRT)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, neighbor, level, pos, other);
	}

	/**
	 * 仅在方块被替换时返还物品, 切换燃烧状态不掉落
	 */
	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
		if (!level.isClientSide() && !next.is(this) && level.getBlockEntity(pos) instanceof PitKilnBlockEntity kiln) {
			kiln.dropContents();
		}
		super.onRemove(state, level, pos, next, moved);
	}

	/**
	 * 按装料阶段选取普通坑窑或冶炼坑轮廓
	 */
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		int stage = state.getValue(STAGE);
		if (stage > SMELTING_OFFSET) {
			if (level.getBlockEntity(pos) instanceof PitKilnBlockEntity kiln && kiln.getSmelting() != null) {
				return kiln.getSmelting().shape();
			}
			return PitSmelting.bedShape(stage - SMELTING_OFFSET);
		}
		return SHAPES[stage];
	}

	/**
	 * 注册装填阶段
	 */
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(STAGE);
	}

	/**
	 * 使用基础方块的点燃属性
	 */
	@Override
	protected boolean useLitState() {
		return true;
	}

	/**
	 * 获取坑窑方块实体类型
	 */
	@Override
	public BlockEntityType<PitKilnBlockEntity> getBlockEntityType() {
		return StBlockEntities.PIT_KILN.get();
	}

	/**
	 * 提供实体类供基础方块绑定计时器
	 */
	@Override
	public Class<PitKilnBlockEntity> getBlockEntityClass() {
		return PitKilnBlockEntity.class;
	}
}