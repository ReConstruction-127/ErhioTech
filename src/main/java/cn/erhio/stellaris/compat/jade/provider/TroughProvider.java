package cn.erhio.stellaris.compat.jade.provider;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * 使用木槽同步的液量和倒计时
 */
public class TroughProvider implements IBlockComponentProvider {
	/**
	 * 与右击提示共用剩余时间和过滤状态
	 */
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (accessor.getBlockEntity() instanceof WoodenTroughBlockEntity trough) {
			Component status = trough.getStatus();
			if (!status.getString().isBlank()) {
				tooltip.add(status);
			}
		}
	}

	/**
	 * 木槽提示配置项
	 */
	@Override
	public ResourceLocation getUid() {
		return StApis.loadResource("wooden_trough");
	}
}