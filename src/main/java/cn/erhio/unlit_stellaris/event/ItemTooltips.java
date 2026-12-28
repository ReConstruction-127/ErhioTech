package cn.erhio.unlit_stellaris.event;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

@EventBusSubscriber(modid = UnlitStellaris.MODID, value = Dist.CLIENT)
public class ItemTooltips {
	@SubscribeEvent
	public static void onItemTooltip(ItemTooltipEvent event) {
		List<Component> tooltip = event.getToolTip();
		ItemStack stack = event.getItemStack();
	}

	@SubscribeEvent
	public static void onBlockItemTooltip(ItemTooltipEvent event) {
		List<Component> tooltip = event.getToolTip();
		ItemStack stack = event.getItemStack();

		if (!(stack.getItem() instanceof BlockItem item)) {
			return;
		}
	}
}