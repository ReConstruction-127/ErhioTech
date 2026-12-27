package cn.erhio.erhiotech.common.multiblock.port;

import cn.howxu.mmcr.api.capability.CapabilitySnapshot;
import cn.howxu.mmcr.internal.block.IOPortBlock;
import cn.howxu.mmcr.internal.capability.ItemBusCapability;
import cn.howxu.mmcr.internal.port.IOPortKind;
import cn.howxu.mmcr.internal.tile.ItemBusBlockEntity;
import cn.howxu.mmcr.util.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 共用同一库存的输入与输出物品总线方块实体
 */
public class EtPortBlockEntity extends ItemBusBlockEntity {
	/**
	 * 端口类型
	 */
	private final IOPortKind kind;

	/**
	 * 首次查询后缓存的能力快照
	 */
	@Nullable
	private CapabilitySnapshot capabilitySnapshot;

	/**
	 * 从方块状态识别端口类型后创建物品总线
	 *
	 * @param pos   方块坐标
	 * @param state 方块状态
	 */
	public EtPortBlockEntity(BlockPos pos, BlockState state) {
		this(pos, state, kindOf(state));
	}

	/**
	 * 按端口规格设置槽位数量, 每槽最多容纳 64 件物品
	 *
	 * @param pos   方块坐标
	 * @param state 方块状态
	 * @param kind  端口类型
	 * @throws IllegalStateException 端口没有配置物品总线规格时抛出
	 */
	private EtPortBlockEntity(BlockPos pos, BlockState state, IOPortKind kind) {
		super(
				typeForKind(kind),
				pos,
				state,
				kind.itemBusSize().orElseThrow(() -> {
					return new IllegalStateException("Port is missing item bus size: " + kind.id());
				}).slots(),
				64L
		);
		this.kind = kind;
	}

	/**
	 * 从方块状态获取端口类型
	 *
	 * @param state 方块状态
	 * @return 端口类型
	 * @throws IllegalStateException 方块不是输入输出端口时抛出
	 */
	private static IOPortKind kindOf(BlockState state) {
		if (state.getBlock() instanceof IOPortBlock port) {
			return port.kind();
		}
		throw new IllegalStateException("Block is not an IO port: " + state);
	}

	/**
	 * 读取端口类型声明的输入或输出方向
	 *
	 * @return 端口类型的输入输出方向
	 */
	@Override
	public IOType ioType() {
		return kind.ioType();
	}

	/**
	 * 提供创建方块实体时解析出的端口类型
	 *
	 * @return 当前端口类型
	 */
	@Override
	public IOPortKind kind() {
		return kind;
	}

	/**
	 * 为同一物品处理器提供输入和输出能力, 保留父类的附加能力
	 *
	 * @return 缓存的端口能力快照
	 */
	@Override
	public CapabilitySnapshot capabilitySnapshot() {
		if (capabilitySnapshot == null) {
			CapabilitySnapshot base = super.capabilitySnapshot();
			capabilitySnapshot = new CapabilitySnapshot(List.of(
					new ItemBusCapability(this, itemHandler(), IOType.INPUT),
					new ItemBusCapability(this, itemHandler(), IOType.OUTPUT)
			), base.additionalFacets());
		}
		return capabilitySnapshot;
	}
}