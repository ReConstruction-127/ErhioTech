package cn.erhio.unlit_stellaris.common.block.drying_rack;

import cn.erhio.unlit_stellaris.api.block.entity.BasicEntityBlock;
import cn.erhio.unlit_stellaris.api.data.context.UseContext;
import cn.erhio.unlit_stellaris.common.recipe.drying.DryingRecipe;
import cn.erhio.unlit_stellaris.common.register.StBlockEntities;
import cn.erhio.unlit_stellaris.event.StoneAgeEvent;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

/**
 * 可叠放两层的晾晒架方块
 */
public class DryingRackBlock extends BasicEntityBlock<DryingRackBlockEntity> {
	/**
	 * 晾晒架层数属性
	 */
	public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;

	/**
	 * 晾晒架最大层数
	 */
	public static final int MAX_LAYERS = 2;

	/**
	 * 晾晒架单层形状
	 */
	private static final VoxelShape SHAPE_SINGLE = box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);

	/**
	 * 晾晒架双层形状
	 */
	private static final VoxelShape SHAPE_DOUBLE = box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

	/**
	 * 以橡木木板为基础创建默认单层的晾晒架
	 *
	 * @param properties 注册器传入的方块属性, 本类使用固定属性
	 */
	public DryingRackBlock(Properties properties) {
		super(Properties.ofFullCopy(Blocks.OAK_PLANKS)
				.sound(SoundType.BAMBOO)
				.noOcclusion());
		registerDefaultState(defaultBlockState().setValue(LAYERS, 1));
	}

	/**
	 * 获取注册的晾晒架方块实体类型
	 *
	 * @return 晾晒架方块实体类型
	 */
	@Override
	public BlockEntityType<DryingRackBlockEntity> getBlockEntityType() {
		return StBlockEntities.DRYING_RACK.get();
	}

	/**
	 * 提供晾晒架的方块实体类
	 *
	 * @return 晾晒架方块实体的类对象
	 */
	@Override
	public Class<DryingRackBlockEntity> getBlockEntityClass() {
		return DryingRackBlockEntity.class;
	}

	/**
	 * 允许晾晒架含水, 含水时由方块实体暂停晾晒
	 *
	 * @return 返回 {@code true} 以启用含水属性
	 */
	@Override
	protected boolean useWaterlogged() {
		return true;
	}

	/**
	 * 在基础属性之外注册晾晒架层数
	 *
	 * @param builder 方块状态定义构建器
	 */
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(LAYERS);
	}

	/**
	 * 叠放时增加层数, 新放置时按当前位置设置含水状态
	 *
	 * @param context 方块放置上下文
	 * @return 放置后的晾晒架状态
	 */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = context.getLevel().getBlockState(context.getClickedPos());

		if (state.is(this) && state.getValue(LAYERS) < MAX_LAYERS) {
			return state.setValue(LAYERS, state.getValue(LAYERS) + 1);
		}
		FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
		return defaultBlockState().setValue(LAYERS, 1)
				.setValue(WATERLOGGED, fluid.is(FluidTags.WATER));
	}

	/**
	 * 未潜行且手持同类方块时允许叠到未满的晾晒架上
	 *
	 * @param state   现有晾晒架的方块状态
	 * @param context 方块放置上下文
	 * @return 当前位置可由本次放置替换时返回 {@code true}
	 */
	@Override
	protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
		if (!context.isSecondaryUseActive() && context.getItemInHand().is(asItem()) && state.getValue(LAYERS) < MAX_LAYERS) {
			return true;
		}
		if (state.getValue(LAYERS) >= MAX_LAYERS) {
			return false;
		}
		return super.canBeReplaced(state, context);
	}

	/**
	 * 按层数选择方块轮廓
	 *
	 * @param state   方块状态
	 * @param level   世界访问器
	 * @param pos     方块坐标
	 * @param context 碰撞上下文
	 * @return 单层高 8 像素, 双层占满一格
	 */
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(LAYERS) >= MAX_LAYERS ? SHAPE_DOUBLE : SHAPE_SINGLE;
	}

	/**
	 * 让晾晒架的碰撞形状与选取轮廓一致
	 *
	 * @param state   方块状态
	 * @param level   世界访问器
	 * @param pos     方块坐标
	 * @param context 碰撞上下文
	 * @return 当前层数对应的碰撞形状
	 */
	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return getShape(state, level, pos, context);
	}

	/**
	 * 为晾晒架使用完整的环境亮度
	 *
	 * @param state 方块状态
	 * @param level 世界访问器
	 * @param pos   方块坐标
	 * @return 环境亮度系数 1.0
	 */
	@Override
	protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
		return 1.0F;
	}

	/**
	 * 允许天空光透过晾晒架向下传播
	 *
	 * @param state 方块状态
	 * @param level 世界访问器
	 * @param pos   方块坐标
	 * @return 返回 {@code true} 以允许天空光通过
	 */
	@Override
	protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
		return true;
	}

	/**
	 * 让晾晒架不遮挡视线
	 *
	 * @param state   方块状态
	 * @param level   世界访问器
	 * @param pos     方块坐标
	 * @param context 碰撞上下文
	 * @return 空的视觉遮挡形状
	 */
	@Override
	protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	/**
	 * 优先取出物品, 取不到时尝试放入手持物品
	 *
	 * @param context 方块交互上下文
	 * @return 本次取放的交互结果
	 */
	@Override
	public InteractionResult useOn(UseContext context) {
		DryingRackBlockEntity rack = getBlockEntity(context.getLevel(), context.getPos());
		Player player = context.getPlayer();

		if (rack == null || player == null) {
			return InteractionResult.PASS;
		}
		int taken = takeSlot(rack, player);

		if (taken >= 0) {
			if (context.isClient()) {
				return InteractionResult.SUCCESS;
			}
			StoneAgeEvent.give(player, rack.take(taken));
			return InteractionResult.CONSUME;
		}
		int slot = insertSlot(context, rack);

		if (slot < 0) {
			return InteractionResult.PASS;
		}
		if (context.isClient()) {
			return InteractionResult.SUCCESS;
		}
		ItemStack stack = context.getStack();

		if (!rack.insert(slot, stack)) {
			return InteractionResult.PASS;
		}
		stack.shrink(1);
		player.getInventory().setChanged();
		return InteractionResult.CONSUME;
	}

	/**
	 * 潜行时找非空槽, 普通交互时只找晾晒完成的槽
	 *
	 * @param rack   晾晒架方块实体
	 * @param player 交互玩家
	 * @return 符合条件的最大槽位下标, 无匹配时为 -1
	 */
	private static int takeSlot(DryingRackBlockEntity rack, Player player) {
		if (player.isShiftKeyDown()) {
			return rack.lastSlot();
		}
		return rack.lastFinished();
	}

	/**
	 * 优先找瞄准层的空槽, 该层已满时尝试另一层
	 *
	 * @param context 方块交互上下文
	 * @param rack    晾晒架方块实体
	 * @return 可放入物品的槽位下标, 无匹配时为 -1
	 */
	private static int insertSlot(UseContext context, DryingRackBlockEntity rack) {
		ItemStack stack = context.getStack();

		if (stack.isEmpty() || DryingRecipe.find(context.getLevel(), stack) == null) {
			return -1;
		}
		int layers = rack.slotCount() / DryingRackBlockEntity.LAYER_SLOTS;
		int aimed = 0;

		if (layers > 1 && context.getResult().getLocation().y - context.getPos().getY() >= 0.5) {
			aimed = 1;
		}
		for (int step = 0; step < layers; step++) {
			int base = (aimed + step) % layers * DryingRackBlockEntity.LAYER_SLOTS;
			int slot = rack.emptySlot(base);

			if (slot >= 0) {
				return slot;
			}
		}
		return -1;
	}

	/**
	 * 方块被其他方块替换时掉出晾晒架内的物品
	 *
	 * @param state         原方块状态
	 * @param level         世界
	 * @param pos           方块坐标
	 * @param newState      替换后的方块状态
	 * @param movedByPiston 本次移除是否由活塞移动造成
	 */
	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock())) {
			DryingRackBlockEntity rack = getBlockEntity(level, pos);

			if (rack != null) {
				rack.dropItems(level, pos);
			}
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}

	/**
	 * 按层数分配单层或双层模型
	 *
	 * @param <T> 晾晒架方块类型
	 * @return 方块状态生成回调
	 */
	public static <T extends DryingRackBlock> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> genBlockState() {
		return (context, provider) -> {
			ModelFile single = provider.models().getExistingFile(provider.modLoc("block/drying_rack/simple"));
			ModelFile multi = provider.models().getExistingFile(provider.modLoc("block/drying_rack/multi_layer"));
			provider.getVariantBuilder(context.get())
					.forAllStatesExcept((state) -> {
						return ConfiguredModel.builder()
								.modelFile(state.getValue(LAYERS) >= MAX_LAYERS ? multi : single)
								.build();
					}, WATERLOGGED);
		};
	}

	/**
	 * 按原方块的层数生成晾晒架掉落数量
	 *
	 * @param <T> 晾晒架方块类型
	 * @return 战利品表生成回调
	 */
	public static <T extends DryingRackBlock> NonNullBiConsumer<RegistrateBlockLootTables, T> genLoot() {
		return (provider, block) -> {
			provider.add(block, LootTable.lootTable()
					.withPool(LootPool.lootPool()
							.setRolls(ConstantValue.exactly(1.0F))
							.add(LootItem.lootTableItem(block)
									.apply(SetItemCountFunction.setCount(ConstantValue.exactly(MAX_LAYERS)))
									.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
											.setProperties(StatePropertiesPredicate.Builder.properties()
													.hasProperty(LAYERS, MAX_LAYERS))))
							.add(LootItem.lootTableItem(block)
									.when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
											.setProperties(StatePropertiesPredicate.Builder.properties()
													.hasProperty(LAYERS, 1))))
					)
			);
		};
	}
}