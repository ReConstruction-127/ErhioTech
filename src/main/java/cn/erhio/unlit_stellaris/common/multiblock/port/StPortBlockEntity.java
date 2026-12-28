package cn.erhio.unlit_stellaris.common.multiblock.port;

import cn.howxu.mmcr.api.capability.CapabilitySnapshot;
import cn.howxu.mmcr.api.capability.facet.CapabilityFacet;
import cn.howxu.mmcr.api.capability.facet.PersistenceFacet;
import cn.howxu.mmcr.internal.block.IOPortBlock;
import cn.howxu.mmcr.internal.capability.FluidHatchCapability;
import cn.howxu.mmcr.internal.capability.ItemBusCapability;
import cn.howxu.mmcr.internal.port.IOPortKind;
import cn.howxu.mmcr.internal.storage.LongFluidStorage;
import cn.howxu.mmcr.internal.tile.ItemBusBlockEntity;
import cn.howxu.mmcr.util.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 内置物品输入输出和流体输出的总线方块实体
 */
public class StPortBlockEntity extends ItemBusBlockEntity {
	/**
	 * 流体缓存容量, 单位为 mB
	 */
	private static final long FLUID_CAPACITY = 8000L;

	/**
	 * 端口类型
	 */
	private final IOPortKind kind;

	/**
	 * 供机器输出的流体缓存
	 */
	private final LongFluidStorage fluidStorage;

	/**
	 * 对外只允许抽取的流体处理器
	 */
	private final IFluidHandler outputFluidHandler;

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
	public StPortBlockEntity(BlockPos pos, BlockState state) {
		this(pos, state, kindOf(state));
	}

	/**
	 * 按端口规格设置槽位数量和容量
	 *
	 * @param pos   方块坐标
	 * @param state 方块状态
	 * @param kind  端口类型
	 * @throws IllegalStateException 端口没有配置物品总线规格时抛出
	 */
	private StPortBlockEntity(BlockPos pos, BlockState state, IOPortKind kind) {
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
		this.fluidStorage = new LongFluidStorage(FLUID_CAPACITY, this::markFluidChanged);
		this.outputFluidHandler = new OutputOnlyFluidHandler(fluidStorage);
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
	 * 提供物品双向能力与只输出的流体能力
	 *
	 * @return 缓存的端口能力快照
	 */
	@Override
	public CapabilitySnapshot capabilitySnapshot() {
		if (capabilitySnapshot == null) {
			CapabilitySnapshot base = super.capabilitySnapshot();
			List<CapabilityFacet> facets = new ArrayList<>(base.additionalFacets());
			facets.add(new FluidPersistenceFacet());
			capabilitySnapshot = new CapabilitySnapshot(List.of(
					new ItemBusCapability(this, itemHandler(), IOType.INPUT),
					new ItemBusCapability(this, itemHandler(), IOType.OUTPUT),
					new FluidHatchCapability(this, fluidStorage, IOType.OUTPUT)
			), facets);
		}
		return capabilitySnapshot;
	}

	/**
	 * 向管道和其它模组暴露只允许抽取的流体处理器
	 *
	 * @return 只出不进的流体处理器
	 */
	@Override
	public IFluidHandler nativeFluidHandler() {
		return outputFluidHandler;
	}

	/**
	 * 通知存储变更以同步端口库存
	 */
	private void markFluidChanged() {
		notifyStorageChanged();
	}

	/**
	 * 流体缓存的存档读写
	 */
	private class FluidPersistenceFacet implements PersistenceFacet {
		/**
		 * 返回流体缓存使用的状态键
		 *
		 * @return 状态键
		 */
		@Override
		public String stateKey() {
			return "fluid";
		}

		/**
		 * 把流体缓存写入方块实体数据
		 *
		 * @param tag      方块实体数据
		 * @param provider 注册表提供器
		 */
		@Override
		public void save(CompoundTag tag, HolderLookup.Provider provider) {
			FluidStack fluid = fluidStorage.getFluidStack();
			if (fluid.isEmpty()) {
				return;
			}
			tag.put("Fluid", fluid.save(provider));
		}

		/**
		 * 从方块实体数据读回流体缓存
		 *
		 * @param tag      方块实体数据
		 * @param provider 注册表提供器
		 */
		@Override
		public void load(CompoundTag tag, HolderLookup.Provider provider) {
			fluidStorage.setFluid(FluidStack.parseOptional(provider, tag.getCompound("Fluid")));
		}
	}

	/**
	 * 拒绝外部注入流体的处理器包装
	 */
	private static class OutputOnlyFluidHandler implements IFluidHandler {
		/**
		 * 被包装的流体处理器
		 */
		private final IFluidHandler handler;

		/**
		 * 包装一个只允许抽取的流体处理器
		 *
		 * @param handler 被包装的流体处理器
		 */
		private OutputOnlyFluidHandler(IFluidHandler handler) {
			this.handler = handler;
		}

		/**
		 * 返回流体罐数量
		 *
		 * @return 流体罐数量
		 */
		@Override
		public int getTanks() {
			return handler.getTanks();
		}

		/**
		 * 读取指定流体罐中的流体
		 *
		 * @param tank 流体罐下标
		 * @return 流体罐中的流体
		 */
		@Override
		public FluidStack getFluidInTank(int tank) {
			return handler.getFluidInTank(tank);
		}

		/**
		 * 读取指定流体罐的容量
		 *
		 * @param tank 流体罐下标
		 * @return 流体罐容量
		 */
		@Override
		public int getTankCapacity(int tank) {
			return handler.getTankCapacity(tank);
		}

		/**
		 * 拒绝所有待注入的流体
		 *
		 * @param tank  流体罐下标
		 * @param stack 待注入流体
		 * @return 固定返回不可注入
		 */
		@Override
		public boolean isFluidValid(int tank, FluidStack stack) {
			return false;
		}

		/**
		 * 拒绝外部注入流体
		 *
		 * @param resource 待注入流体
		 * @param action   流体动作
		 * @return 固定返回零
		 */
		@Override
		public int fill(FluidStack resource, FluidAction action) {
			return 0;
		}

		/**
		 * 抽取指定类型的流体
		 *
		 * @param resource 待抽取流体
		 * @param action   流体动作
		 * @return 实际抽取到的流体
		 */
		@Override
		public FluidStack drain(FluidStack resource, FluidAction action) {
			return handler.drain(resource, action);
		}

		/**
		 * 按数量抽取流体
		 *
		 * @param maxDrain 最多抽取数量
		 * @param action   流体动作
		 * @return 实际抽取到的流体
		 */
		@Override
		public FluidStack drain(int maxDrain, FluidAction action) {
			return handler.drain(maxDrain, action);
		}
	}
}