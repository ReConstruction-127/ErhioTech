package cn.erhio.stellaris.compat.jade.provider;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.block.pit_kiln.PitKilnBlockEntity;
import cn.erhio.stellaris.common.block.pit_kiln.PitSmelting;
import cn.erhio.stellaris.compat.jade.StJadePlugin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * 显示坑窑物品, 温度和剩余时间
 */
public class PitKilnProvider implements IBlockComponentProvider {
	/**
     * 只读取服务端同步的坑窑状态
     */
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlockEntity() instanceof PitKilnBlockEntity kiln)) {
			return;
		}
		if (kiln.getSmelting() != null) {
			addSmelting(tooltip, kiln.getSmelting());
			return;
		}
		addGroup(tooltip, kiln, 0);
		if (kiln.getRemaining() > 0) {
			long seconds = (kiln.getRemaining() + 19L) / 20;
			tooltip.add(Component.literal(kiln.getTemperature() + " °C"));
			tooltip.add(Component.translatable(StTranKeys.TOOLTIP_BURN_REMAINING, String.format("%d:%02d", seconds / 60, seconds % 60)));
			return;
		}
		if (!kiln.isFinished()) {
			addGroup(tooltip, kiln, PitKilnBlockEntity.BEDDING);
			addGroup(tooltip, kiln, PitKilnBlockEntity.FUEL);
			if (kiln.getBatch() == null) {
				tooltip.add(Component.translatable(StTranKeys.PIT_KILN_MISSING));
			}
		}
	}

	/**
	 * 同组内合并相同物品, 保留混烧材料和不同原木的实际数量
	 */
	private static void addGroup(ITooltip tooltip, PitKilnBlockEntity kiln, int start) {
		List<ItemStack> contents = new ArrayList<>();
		for (int slot = start; slot < start + kiln.getCount(start); slot++) {
			contents.add(kiln.stack(slot));
		}
		addItems(tooltip, contents);
	}

	private static void addSmelting(ITooltip tooltip, PitSmelting pit) {
		if (pit.getTime() == 0) {
			addItems(tooltip, pit.getContents());
			tooltip.add(Component.translatable(pit.getPipe() == null ? StTranKeys.PIT_SMELTING_PREP : StTranKeys.PIT_SMELTING_READY));
			return;
		}
		if (pit.done()) {
			tooltip.add(Component.literal(pit.temperature() + " °C"));
			if (!pit.molten() && pit.getVolume() > 0) {
				String key = switch (pit.solidMetal()) {
					case "tin" -> StTranKeys.PIT_SMELTING_COLD_TIN;
					case "bronze" -> StTranKeys.PIT_SMELTING_COLD_BRONZE;
					case "copper" -> StTranKeys.PIT_SMELTING_COLD_COPPER;
					default -> StTranKeys.PIT_SMELTING_COLD_OTHER;
				};
				tooltip.add(Component.translatable(key, pit.getVolume(), pit.solidName()));
			}
			tooltip.add(Component.translatable(StTranKeys.PIT_SMELTING_LOSS));
			return;
		}
		addItems(tooltip, pit.ores());
		tooltip.add(Component.translatable(StTranKeys.PIT_SMELTING_HEAT, pit.temperature(), pit.getProgress() / 20,
				pit.getTime() / 20, pit.getTarget()));
		if (pit.getBurn() > 0) {
			int seconds = (pit.getBurn() + 19) / 20;
			tooltip.add(Component.translatable(StTranKeys.TOOLTIP_BURN_REMAINING, String.format("%d:%02d", seconds / 60, seconds % 60)));
			tooltip.add(Component.translatable(StTranKeys.PIT_SMELTING_BLOW));
		} else {
			tooltip.add(Component.translatable(StTranKeys.PIT_SMELTING_SPENT));
		}
	}

	private static void addItems(ITooltip tooltip, List<ItemStack> contents) {
		List<ItemStack> stacks = new ArrayList<>();
		for (ItemStack item : contents) {
			ItemStack match = ItemStack.EMPTY;
			for (ItemStack stack : stacks) {
				if (ItemStack.isSameItemSameComponents(stack, item)) {
					match = stack;
					break;
				}
			}
			if (match.isEmpty()) {
				stacks.add(item.copy());
			} else {
				match.grow(item.getCount());
			}
		}
		for (ItemStack stack : stacks) {
			StJadePlugin.addItem(tooltip, stack, null);
		}
	}

	/**
     * 坑窑提示配置项
     */
	@Override
	public ResourceLocation getUid() {
		return StApis.loadResource("pit_kiln");
	}
}