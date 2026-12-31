package cn.erhio.stellaris.compat.jade;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.block.drying_rack.DryingRackBlock;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlock;
import cn.erhio.stellaris.common.block.pit_kiln.PitKilnBlock;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlock;
import cn.erhio.stellaris.compat.jade.provider.CampfireTimeProvider;
import cn.erhio.stellaris.compat.jade.provider.DryingRackProvider;
import cn.erhio.stellaris.compat.jade.provider.FermentationProvider;
import cn.erhio.stellaris.compat.jade.provider.PitKilnProvider;
import cn.erhio.stellaris.compat.jade.provider.TroughProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CampfireBlock;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.ui.IDisplayHelper;
import snownee.jade.api.ui.IElementHelper;

import java.util.List;

/**
 * Jade 兼容插件
 */
@WailaPlugin
public class StJadePlugin implements IWailaPlugin {
	/**
	 * 注册方块状态和库存提示
	 *
	 * @param registration Jade 客户端注册器
	 */
	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(new CampfireTimeProvider(), CampfireBlock.class);
		registration.registerBlockComponent(new DryingRackProvider(), DryingRackBlock.class);
		registration.registerBlockComponent(new FermentationProvider(), FermentationBarrelBlock.class);
		registration.registerBlockComponent(new PitKilnProvider(), PitKilnBlock.class);
		registration.registerBlockComponent(new TroughProvider(), WoodenTroughBlock.class);
	}

	/**
	 * 沿用 Jade 箱子的小图标, 数量和物品名称
	 */
	public static void addItem(ITooltip tooltip, ItemStack stack, @Nullable Component detail) {
		if (stack.isEmpty()) {
			return;
		}
		IElementHelper helper = IElementHelper.get();
		MutableComponent line = Component.literal(stack.getCount() + "× ")
				.append(IDisplayHelper.get().stripColor(stack.getHoverName()));
		if (detail != null) {
			line.append("  ").append(detail);
		}
		tooltip.add(List.of(helper.smallItem(stack).clearCachedMessage(), helper.text(line)));
	}

	/**
	 * 将各槽位的剩余刻数向上取整为秒
	 */
	public static Component seconds(int ticks) {
		return Component.translatable(StTranKeys.TOOLTIP_DRYING_SECONDS, (ticks + 19L) / 20);
	}
}