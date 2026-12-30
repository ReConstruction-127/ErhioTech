package cn.erhio.stellaris.compat.jade.provider;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlock;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class FermentationProvider implements IBlockComponentProvider {
	/**
	 * 显示桶液,进度和开盖风险
	 */
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlockEntity() instanceof FermentationBarrelBlockEntity barrel)) {
			return;
		}
		boolean open = barrel.getBlockState().getValue(FermentationBarrelBlock.OPEN);
		if (!barrel.bath().isEmpty()) {
			tooltip.add(barrel.bath().getHoverName().copy().append(" · " + barrel.bath().getAmount() + " mB"));
		}
		if (barrel.getRemaining() > 0) {
			String key = !barrel.isSealed() ? StTranKeys.BARREL_SOAK_TIME
					: open ? StTranKeys.FERMENT_PAUSED : StTranKeys.FERMENT_TIME;
			tooltip.add(Component.translatable(key, (barrel.getRemaining() + 19L) / 20));
			if (barrel.isStarted() && !barrel.getSpoiled().isEmpty()) {
				tooltip.add(Component.translatable(StTranKeys.FERMENT_WARNING).withStyle(ChatFormatting.RED));
			}
		} else if (!barrel.getResult().isEmpty()) {
			tooltip.add(Component.translatable(StTranKeys.FERMENT_READY).withStyle(ChatFormatting.GREEN));
			showStack(tooltip, barrel.getResult());
			return;
		} else {
			tooltip.add(Component.translatable(open ? StTranKeys.FERMENT_OPEN : StTranKeys.FERMENT_CLOSED));
		}
		showStack(tooltip, barrel.getInput());
	}

	/**
	 * 显示物品名称和数量
	 */
	private static void showStack(ITooltip tooltip, ItemStack stack) {
		if (!stack.isEmpty()) {
			tooltip.add(stack.getHoverName().copy().append(" × " + stack.getCount()));
		}
	}

	/**
	 * 木桶提示配置项
	 */
	@Override
	public ResourceLocation getUid() {
		return StApis.loadResource("wooden_barrel");
	}
}