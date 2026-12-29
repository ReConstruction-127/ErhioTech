package cn.erhio.unlit_stellaris.common.block.wooden_trough;

import cn.erhio.unlit_stellaris.api.block.entity.BasicEntityBlock;
import cn.erhio.unlit_stellaris.common.register.StBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 木槽交互由右击事件处理, 避免满罐在旁边放水
 */
public class WoodenTroughBlock extends BasicEntityBlock<WoodenTroughBlockEntity> {
    /**
     * 水槽表面状态
     */
	public static final IntegerProperty SURFACE = IntegerProperty.create("surface", 0, 7);

    /**
     * 与槽壁和槽底碰撞的形状
     */
	private static final VoxelShape SHAPE = Shapes.or(box(0, 0, 0, 16, 2, 16),
			box(0, 2, 0, 2, 12, 16), box(14, 2, 0, 16, 12, 16),
			box(2, 2, 0, 14, 12, 2), box(2, 2, 14, 14, 12, 16));

	/**
	 * 木质空心容器
	 */
	public WoodenTroughBlock(Properties properties) {
		super(Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().pushReaction(PushReaction.BLOCK));
	}

	/**
	 * 空槽, 四档清水和三种浴液外观
	 */
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SURFACE);
	}

	/**
	 * 与模型对齐的槽壁和槽底
	 */
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	/**
	 * 绑定槽内库存
	 */
	@Override
	public BlockEntityType<WoodenTroughBlockEntity> getBlockEntityType() {
		return StBlockEntities.WOODEN_TROUGH.get();
	}

	/**
	 * 提供服务端计时类型
	 */
	@Override
	public Class<WoodenTroughBlockEntity> getBlockEntityClass() {
		return WoodenTroughBlockEntity.class;
	}

	/**
	 * 拆除时仅掉落当前阶段的物品
	 */
	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
		if (!level.isClientSide() && !next.is(this) && level.getBlockEntity(pos) instanceof WoodenTroughBlockEntity trough) {
			trough.dropContents(level, pos);
		}
		super.onRemove(state, level, pos, next, moving);
	}
}