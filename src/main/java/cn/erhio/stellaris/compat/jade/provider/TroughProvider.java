package cn.erhio.stellaris.compat.jade.provider;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlockEntity;
import cn.erhio.stellaris.compat.jade.StJadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * 木槽的 Jade 加工提示
 */
public class TroughProvider implements IBlockComponentProvider {
	/**
	 * 加工和待过滤时显示原料, 完成后分行显示产物
	 */
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlockEntity() instanceof WoodenTroughBlockEntity trough)) {
			return;
		}
		if (!trough.getInput().isEmpty()) {
			Component time = trough.getRemaining() > 0 ? StJadePlugin.seconds(trough.getRemaining()) : null;
			StJadePlugin.addItem(tooltip, trough.getInput(), time);
			return;
		}
		StJadePlugin.addItem(tooltip, trough.getResult(), null);
		StJadePlugin.addItem(tooltip, trough.getExtra(), null);
	}

	/**
	 * 木槽提示配置项
	 */
	@Override
	public ResourceLocation getUid() {
		return StApis.loadResource("wooden_trough");
	}
}