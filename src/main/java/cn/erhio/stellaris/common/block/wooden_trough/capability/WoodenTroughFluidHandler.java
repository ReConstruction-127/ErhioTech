package cn.erhio.stellaris.common.block.wooden_trough.capability;

import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlockEntity;
import lombok.AllArgsConstructor;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * 供自动化设备访问木槽浴液的流体处理器
 */
@AllArgsConstructor
public class WoodenTroughFluidHandler implements IFluidHandler {
	private final WoodenTroughBlockEntity entity;

	/**
	 * 木槽只有一格浴液
	 *
	 * @return 固定为 1
	 */
	@Override
	public int getTanks() {
		return 1;
	}

	/**
	 * 读取槽内浴液
	 *
	 * @param tank 槽位下标
	 * @return 槽内浴液, 空槽时返回空堆叠
	 */
	@Override
	public FluidStack getFluidInTank(int tank) {
		return entity.bath();
	}

	/**
	 * 获取单格浴液容量
	 *
	 * @param tank 槽位下标
	 * @return 整槽容量
	 */
	@Override
	public int getTankCapacity(int tank) {
		return WoodenTroughBlockEntity.CAPACITY;
	}

	/**
	 * 只放行清水和两种新鲜浴液
	 *
	 * @param tank  槽位下标
	 * @param stack 待灌入的流体
	 * @return 允许灌入时返回 {@code true}
	 */
	@Override
	public boolean isFluidValid(int tank, FluidStack stack) {
		return entity.accepts(stack);
	}

	/**
	 * 灌入浴液, 工艺进行中由方块实体拒绝
	 *
	 * @param resource 待灌入的流体
	 * @param action   为 SIMULATE 时仅试算灌入量
	 * @return 实际灌入的流体量
	 */
	@Override
	public int fill(FluidStack resource, FluidAction action) {
		return entity.insert(resource, action.execute());
	}

	/**
	 * 按指定流体放出浴液
	 *
	 * @param resource 请求放出的流体
	 * @param action   为 SIMULATE 时仅试算放出量
	 * @return 实际放出的流体
	 */
	@Override
	public FluidStack drain(FluidStack resource, FluidAction action) {
		return entity.extract(resource, action.execute());
	}

	/**
	 * 放出槽内任意浴液
	 *
	 * @param maxDrain 请求放出的上限
	 * @param action   为 SIMULATE 时仅试算放出量
	 * @return 实际放出的流体
	 */
	@Override
	public FluidStack drain(int maxDrain, FluidAction action) {
		return entity.extract(maxDrain, action.execute());
	}
}