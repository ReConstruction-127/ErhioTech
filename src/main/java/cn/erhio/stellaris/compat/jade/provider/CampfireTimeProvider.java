package cn.erhio.stellaris.compat.jade.provider;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.gameplay.CampfireFuel;
import cn.erhio.stellaris.common.register.StItems;
import cn.erhio.stellaris.compat.jade.StJadePlugin;
import cn.erhio.stellaris.event.ProcessingEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElement;
import snownee.jade.impl.ui.ItemStackElement;

import java.util.ArrayList;
import java.util.List;

/**
 * 营火烹饪和燃料提示
 */
public class CampfireTimeProvider implements IBlockComponentProvider {
	/**
	 * 逐行显示烹饪进度和普通营火的燃料状态
	 *
	 * @param tooltip  方块提示框
	 * @param accessor 当前方块访问器
	 * @param config   Jade 插件配置
	 */
	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		BlockState state = accessor.getBlockState();
		if (!(accessor.getBlockEntity() instanceof CampfireBlockEntity fire)) {
			return;
		}
		showCooking(tooltip);
		if (!state.is(Blocks.CAMPFIRE)) {
			return;
		}

		boolean lit = state.getValue(CampfireBlock.LIT);
		String key = lit ? StTranKeys.TOOLTIP_BURN_REMAINING : StTranKeys.TOOLTIP_BURN_AVAILABLE;
		MutableComponent time = Component.literal(CampfireFuel.formatRemaining(fire))
				.withStyle(lit ? ChatFormatting.GOLD : ChatFormatting.GRAY);
		tooltip.add(Component.translatable(key, time));
		int seconds = ProcessingEvent.seconds(fire);
		if (seconds > 0) {
			Component boil = Component.translatable(StTranKeys.TROUGH_BOIL, seconds);
			ItemStack pot = ProcessingEvent.boilingPot(fire);
			if (pot.isEmpty()) {
				tooltip.add(boil);
			} else {
				StJadePlugin.addItem(tooltip, pot, boil);
			}
		}
		int count = CampfireFuel.ashCount(fire);
		if (count > 0) {
			Component limit = Component.translatable(StTranKeys.CAMPFIRE_ASH, CampfireFuel.ASH_LIMIT);
			StJadePlugin.addItem(tooltip, StItems.WOOD_ASH.asStack(count), limit);
		}
		if (!lit && count > 0 && CampfireFuel.remaining(fire) == 0 && !state.getValue(CampfireBlock.WATERLOGGED)) {
			tooltip.add(Component.translatable(StTranKeys.CAMPFIRE_COLLECT).withStyle(ChatFormatting.GREEN));
		}
	}

	/**
	 * 读取 Jade 随食物同步的烹饪刻数, 按槽位重排
	 */
	private static void showCooking(ITooltip tooltip) {
		List<IElement> elements = tooltip.get(JadeIds.UNIVERSAL_ITEM_STORAGE);
		List<ItemStack> foods = new ArrayList<>();
		for (IElement element : elements) {
			if (element instanceof ItemStackElement icon) {
				ItemStack food = icon.getItem();
				CustomData data = food.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
				if (!data.contains("jade:cooking")) {
					return;
				}
				foods.add(food);
			}
		}
		if (foods.isEmpty()) {
			return;
		}
		tooltip.remove(JadeIds.UNIVERSAL_ITEM_STORAGE);
		for (ItemStack food : foods) {
			int ticks = food.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("jade:cooking");
			StJadePlugin.addItem(tooltip, food, StJadePlugin.seconds(ticks));
		}
	}

	/**
	 * 等待 Jade 生成营火物品列表
	 */
	@Override
	public int getDefaultPriority() {
		return 2000;
	}

	/**
	 * 提供营火燃料提示的标识
	 *
	 * @return Jade 组件 ID
	 */
	@Override
	public ResourceLocation getUid() {
		return StApis.loadResource("campfire_time");
	}
}