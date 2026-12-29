package cn.erhio.unlit_stellaris.common.register.item;

import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.api.item.ICraftingDamageItem;
import net.minecraft.world.item.ItemStack;

/**
 * 合成时返还扣除耐久后的工具
 */
class ProcessingTool extends BasicItem implements ICraftingDamageItem {
	/**
	 * 耐久由物品注册指定
	 */
	ProcessingTool(Properties properties) {
		super(properties);
	}

	/**
	 * 每次合成保留工具槽位
	 */
	@Override
	public boolean hasCraftingRemainingItem(ItemStack stack) {
		return true;
	}

	/**
	 * 最后一次加工后不返还
	 */
	@Override
	public ItemStack getCraftingRemainingItem(ItemStack stack) {
		return craftingDamage(stack);
	}
}