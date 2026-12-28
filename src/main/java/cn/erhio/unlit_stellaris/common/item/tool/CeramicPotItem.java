package cn.erhio.unlit_stellaris.common.item.tool;

import cn.erhio.unlit_stellaris.api.item.tool.ThermalContainerItem;
import net.minecraft.world.item.ItemStack;

/**
 * 陶罐, 装水等低温流体
 */
public class CeramicPotItem extends ThermalContainerItem {
	public CeramicPotItem(Properties properties) {
		super(properties);
	}

	/**
	 * 陶罐最高可承受 1000 K
	 *
	 * @param stack 陶罐物品
	 * @return 温度上限 1000 K
	 */
	@Override
	public int getMaxTemperature(ItemStack stack) {
		return 1000;
	}
}