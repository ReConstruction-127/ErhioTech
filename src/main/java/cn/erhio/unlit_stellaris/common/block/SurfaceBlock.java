package cn.erhio.unlit_stellaris.common.block;

import cn.erhio.unlit_stellaris.api.block.BasicBlock;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

/**
 * 可直接拾取的地表资源方块
 */
public class SurfaceBlock extends BasicBlock {
	/**
	 * 拾取物品
	 */
	@Getter
	private final ItemLike resource;

	/**
	 * 创建地表资源方块
	 *
	 * @param properties 方块属性
	 * @param resource   拾取或破坏时得到的物品
	 */
	public SurfaceBlock(Properties properties, ItemLike resource) {
		super(properties);
		this.resource = resource;
	}

	/**
	 * 提供选取方块时获得的资源物品
	 *
	 * @param state  方块状态
	 * @param target 命中结果
	 * @param level  世界访问器
	 * @param pos    方块坐标
	 * @param player 选取方块的玩家
	 * @return 对应的资源物品
	 */
	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
		return new ItemStack(resource);
	}

	/**
	 * 获取地表资源的选取范围
	 *
	 * @param state   方块状态
	 * @param level   世界访问器
	 * @param pos     方块坐标
	 * @param context 碰撞上下文
	 * @return 贴近地面的方块轮廓
	 */
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return box(2, 0, 2, 14, 3, 14);
	}

	/**
	 * 检查下方方块是否能支撑地表资源
	 *
	 * @param state 方块状态
	 * @param level 世界访问器
	 * @param pos   方块坐标
	 * @return 下方方块具有坚固顶面时返回 {@code true}
	 */
	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below())
				.isFaceSturdy(level, pos.below(), Direction.UP);
	}

	/**
	 * 下方失去支撑时将资源方块替换为空气
	 *
	 * @param state       当前方块状态
	 * @param direction   相邻方块的更新方向
	 * @param neighbor    相邻方块状态
	 * @param level       世界访问器
	 * @param pos         当前方块坐标
	 * @param neighborPos 相邻方块坐标
	 * @return 更新后的方块状态
	 */
	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		return direction == Direction.DOWN
				&& !canSurvive(state, level, pos)
				? Blocks.AIR.defaultBlockState()
				: state;
	}

	/**
	 * 右键拾取资源, 背包满时将物品掉在地上
	 *
	 * @param state  方块状态
	 * @param level  世界
	 * @param pos    方块坐标
	 * @param player 交互玩家
	 * @param hit    方块命中结果
	 * @return 与当前逻辑端对应的交互结果
	 */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide && level.removeBlock(pos, false)) {
			ItemStack stack = new ItemStack(resource);
			if (!player.addItem(stack)) {
				player.drop(stack, false);
			}
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	/**
	 * 使用已有模型生成不同水平旋转的方块状态
	 *
	 * @param <T>   待生成方块的类型
	 * @param block 模型名称
	 * @return 方块状态生成回调
	 */
	public static <T extends Block> NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockstateProvider> genBlockState(String block) {
		return (context, provider) -> {
			ModelFile model = provider.models().getExistingFile(provider.modLoc("block/" + block));
			provider.getVariantBuilder(context.get())
					.forAllStates((state) -> {
						return ConfiguredModel.allYRotations(model, 0, false);
					});
		};
	}

	/**
	 * 生成破坏地表资源时掉落一件对应物品的战利品表
	 *
	 * @param <T> 地表资源方块类型
	 * @return 战利品表生成回调
	 */
	public static <T extends SurfaceBlock> NonNullBiConsumer<RegistrateBlockLootTables, T> genLoot() {
		return (provider, block) -> {
			SurfaceBlock surfaceBlock = block;
			provider.add(surfaceBlock, provider.createSingleItemTable(surfaceBlock.resource));
		};
	}
}