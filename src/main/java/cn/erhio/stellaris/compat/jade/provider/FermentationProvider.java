package cn.erhio.stellaris.compat.jade.provider;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlock;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlockEntity;
import cn.erhio.stellaris.compat.jade.StJadePlugin;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class FermentationProvider implements IBlockComponentProvider {
	/**
	 * 显示木桶状态, 进度和开盖风险
	 */
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlockEntity() instanceof FermentationBarrelBlockEntity barrel)) {
			return;
		}
		boolean open = barrel.getBlockState().getValue(FermentationBarrelBlock.OPEN);
		if (barrel.getRemaining() > 0) {
			String key = !barrel.isSealed() ? StTranKeys.BARREL_SOAK_TIME
					: open ? StTranKeys.FERMENT_PAUSED : StTranKeys.FERMENT_TIME;
			Component time = Component.translatable(key, (barrel.getRemaining() + 19L) / 20);
			StJadePlugin.addItem(tooltip, barrel.getInput(), time);
			if (barrel.isStarted() && !barrel.getSpoiled().isEmpty()) {
				tooltip.add(Component.translatable(StTranKeys.FERMENT_WARNING).withStyle(ChatFormatting.RED));
			}
		} else if (!barrel.getResult().isEmpty()) {
			Component ready = Component.translatable(StTranKeys.FERMENT_READY).withStyle(ChatFormatting.GREEN);
			StJadePlugin.addItem(tooltip, barrel.getResult(), ready);
		} else {
			tooltip.add(Component.translatable(open ? StTranKeys.FERMENT_OPEN : StTranKeys.FERMENT_CLOSED));
			StJadePlugin.addItem(tooltip, barrel.getInput(), null);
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