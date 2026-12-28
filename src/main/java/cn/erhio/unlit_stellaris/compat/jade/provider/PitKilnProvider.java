package cn.erhio.unlit_stellaris.compat.jade.provider;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.lang.StTranKeys;
import cn.erhio.unlit_stellaris.common.block.pit_kiln.PitKilnBlockEntity;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnBatchRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** 显示坑窑装填数量, 点火条件和剩余时间 */
public class PitKilnProvider implements IBlockComponentProvider {
	/** 只读取服务端同步的坑窑状态 */
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlockEntity() instanceof PitKilnBlockEntity kiln)) {
			return;
		}
		if (kiln.isFinished()) {
			tooltip.add(Component.translatable(StTranKeys.langKey("pit_kiln", "finished"), kiln.getCount(0)));
		} else if (kiln.getRemaining() > 0) {
			long seconds = (kiln.getRemaining() + 19L) / 20;
			tooltip.add(Component.literal(kiln.getTemperature() + " °C"));
			tooltip.add(Component.translatable(StTranKeys.TOOLTIP_BURN_REMAINING, String.format("%d:%02d", seconds / 60, seconds % 60)));
		} else {
			PitKilnBatchRecipe batch = kiln.getBatch();
			if (batch == null) {
				tooltip.add(Component.translatable(StTranKeys.langKey("pit_kiln", "missing")));
				return;
			}
			int logs = kiln.getCount(PitKilnBlockEntity.FUEL);
			tooltip.add(Component.translatable(
					StTranKeys.langKey("pit_kiln", "contents"),
					kiln.getCount(0), PitKilnBlockEntity.CAPACITY,
					kiln.getCount(PitKilnBlockEntity.BEDDING),
					batch.getBedding().count(),
					logs,
					batch.getFuel().count()
			));
			if (kiln.canIgnite(batch)) {
				tooltip.add(Component.translatable(StTranKeys.langKey("pit_kiln", "ready")));
			}
		}
	}

	/** 坑窑提示配置项 */
	@Override
	public ResourceLocation getUid() {
		return StApis.loadResource("pit_kiln");
	}
}