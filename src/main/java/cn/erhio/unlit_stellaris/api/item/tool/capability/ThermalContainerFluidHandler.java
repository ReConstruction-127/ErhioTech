package cn.erhio.unlit_stellaris.api.item.tool.capability;

import cn.erhio.unlit_stellaris.api.item.tool.ThermalContainerItem;
import cn.erhio.unlit_stellaris.common.register.StDataComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStackSimple;

/**
 * 温度受限流体容器的物品流体处理器
 *
 * <p>
 * 容器只做整桶装卸, 并拒绝与温度超过上限的流体交互
 * </p>
 */
public class ThermalContainerFluidHandler extends FluidHandlerItemStackSimple {
	public ThermalContainerFluidHandler(ItemStack container) {
		super(StDataComponents.FLUID, container, ThermalContainerItem.CAPACITY);
	}

	/**
	 * 判断容器是否可盛装该流体
	 *
	 * @param tank  储罐下标
	 * @param stack 待盛装的流体
	 * @return 流体温度不超过容器上限时返回 {@code true}
	 */
	@Override
	public boolean isFluidValid(int tank, FluidStack stack) {
		return canFillFluidType(stack);
	}

	/**
	 * 判断容器是否可吸入该流体
	 *
	 * @param fluid 待吸入的流体
	 * @return 流体温度不超过容器上限时返回 {@code true}
	 */
	@Override
	public boolean canFillFluidType(FluidStack fluid) {
		return !isTooHot(fluid);
	}

	/**
	 * 判断容器是否可倒出该流体
	 *
	 * @param fluid 待倒出的流体
	 * @return 流体温度不超过容器上限时返回 {@code true}
	 */
	@Override
	public boolean canDrainFluidType(FluidStack fluid) {
		return !isTooHot(fluid);
	}

	/**
	 * 判断流体温度是否超过容器上限
	 *
	 * @param fluid 待判定的流体
	 * @return 超温或容器物品不匹配时返回 {@code true}
	 */
	private boolean isTooHot(FluidStack fluid) {
		if (!(container.getItem() instanceof ThermalContainerItem item)) {
			return true;
		}
		return item.isOverTemperature(container, fluid);
	}
}