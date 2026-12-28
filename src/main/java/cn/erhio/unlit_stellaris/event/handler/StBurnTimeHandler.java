package cn.erhio.unlit_stellaris.event.handler;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 物品燃烧时间处理
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class StBurnTimeHandler {
	/**
	 * 物品燃烧时间
	 */
	private static final Map<Item, Integer> BURN_TIMES = new HashMap<>();

	/**
	 * 设置物品燃烧时间
	 *
	 * @param item  物品
	 * @param ticks 燃烧时长, 单位为刻
	 */
	public static void addBurnTime(Item item, int ticks) {
		BURN_TIMES.put(item, ticks);
	}

	/**
	 * 燃料燃烧时间事件
	 *
	 * @param event 事件
	 */
	@SubscribeEvent
	public static void onFurnaceFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
		Integer burnTime = BURN_TIMES.get(event.getItemStack().getItem());
		if (burnTime == null) {
			return;
		}

		event.setBurnTime(burnTime);
	}
}