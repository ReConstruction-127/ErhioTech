package cn.erhio.unlit_stellaris.common.item.tool;

import cn.erhio.unlit_stellaris.api.item.BasicItem;
import net.minecraft.world.item.ItemStack;

public class BrickMoldItem extends BasicItem {
	public BrickMoldItem(Properties properties) {
		super(properties);
	}

	@Override
	public boolean craftAfterConsume(ItemStack stack) {
		return false;
	}
}