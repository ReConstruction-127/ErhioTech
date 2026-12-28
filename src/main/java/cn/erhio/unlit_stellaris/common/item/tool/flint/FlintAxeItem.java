package cn.erhio.unlit_stellaris.common.item.tool.flint;

import cn.erhio.unlit_stellaris.api.item.ICraftingDamageItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;

/**
 * 支持在合成中消耗耐久的斧, 供燧石斧和石斧共用
 */
public class FlintAxeItem extends AxeItem implements ICraftingDamageItem {
	/**
	 * 创建可用于木板加工的斧
	 *
	 * @param tier       工具等级
	 * @param properties 物品属性
	 */
	public FlintAxeItem(Tier tier, Properties properties) {
		super(tier, properties);
	}

	/**
	 * 让合成系统在使用这把工具后处理剩余物品
	 *
	 * @param stack 参与合成的工具
	 * @return 始终为 {@code true}
	 */
	@Override
	public boolean hasCraftingRemainingItem(ItemStack stack) {
		return true;
	}

	/**
	 * 返回扣除 1 点耐久后的工具
	 *
	 * @param stack 参与合成的工具
	 * @return 扣除耐久后的工具副本, 工具损坏时返回空堆叠
	 */
	@Override
	public ItemStack getCraftingRemainingItem(ItemStack stack) {
		return ICraftingDamageItem.super.craftingDamage(stack);
	}
}