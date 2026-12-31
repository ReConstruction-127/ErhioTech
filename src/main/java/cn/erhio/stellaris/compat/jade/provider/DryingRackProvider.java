package cn.erhio.stellaris.compat.jade.provider;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.block.drying_rack.DryingRackBlockEntity;
import cn.erhio.stellaris.compat.jade.StJadePlugin;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;

/**
 * 晾晒架的 Jade 槽位进度提示
 */
public class DryingRackProvider implements IBlockComponentProvider {
	/**
	 * 按槽位显示晾晒架上的物品, 剩余秒数和完成状态
	 *
	 * @param tooltip  方块提示框
	 * @param accessor 当前方块访问器
	 * @param config   Jade 插件配置
	 */
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlockEntity() instanceof DryingRackBlockEntity rack)) {
			return;
		}
		tooltip.remove(JadeIds.UNIVERSAL_ITEM_STORAGE);
		if (rack.isWet(accessor.getLevel(), accessor.getPosition(), accessor.getBlockState())) {
			int remaining = Math.max(0, rack.moldTicks(accessor.getBlockState()) - rack.wetTicks());
			tooltip.add(Component.translatable(StTranKeys.TOOLTIP_DRYING_MOLDING, StJadePlugin.seconds(remaining)));
		}
		for (int slot = 0; slot < rack.slotCount(); slot++) {
			ItemStack stack = rack.getStack(slot);
			if (stack.isEmpty()) {
				continue;
			}
			Component detail = rack.isFinished(slot) ? Component.literal("✓").withStyle(ChatFormatting.GREEN)
					: StJadePlugin.seconds(rack.remaining(slot));
			StJadePlugin.addItem(tooltip, stack, detail);
		}
	}

	/**
	 * 安排在通用物品存储提示之后执行
	 *
	 * @return Jade 组件优先级
	 */
	@Override
	public int getDefaultPriority() {
		return 2000;
	}

	/**
	 * 提供晾晒架提示的标识
	 *
	 * @return Jade 组件 ID
	 */
	@Override
	public ResourceLocation getUid() {
		return StApis.loadResource("drying_rack");
	}
}