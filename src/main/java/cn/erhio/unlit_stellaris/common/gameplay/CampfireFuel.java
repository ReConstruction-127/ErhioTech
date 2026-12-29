package cn.erhio.unlit_stellaris.common.gameplay;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.lang.StTranKeys;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.event.ProcessingEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

/**
 * 普通营火的燃料计时与点燃状态管理
 */
public class CampfireFuel {
	/**
	 * 营火计时的 NBT 键, 正值为熄灭时刻, 负值为待燃刻数
	 */
	public static final String TIMER = StApis.loadResource("campfire_ticks").toString();

	/**
	 * 最大燃烧时长为一个完整的游戏昼夜
	 */
	private static final int LIMIT = 24_000;
	public static final int ASH_LIMIT = 16;
	private static final int ASH_TICKS = 1_800;
	private static final String QUEUE = StApis.loadResource("campfire_queue").toString();
	public static final String ASH = StApis.loadResource("campfire_ash_ticks").toString();

	/**
	 * 计算一件燃料可提供的燃烧时间
	 *
	 * @param stack 待检查的物品堆叠
	 * @return 燃烧秒数, 物品不能用作燃料时为 0
	 */
	public static int seconds(ItemStack stack) {
		if (StItems.PLANT_FIBER.isIn(stack)) {
			return 15;
		}
		if (stack.is(Items.STICK)) {
			return 30;
		}
		if (stack.is(ItemTags.PLANKS)) {
			return 45;
		}
		if (stack.is(ItemTags.LOGS)) {
			return 90;
		}
		return stack.is(ItemTags.COALS) ? 180 : 0;
	}

	/**
	 * 读取营火的剩余燃料, 首次读取时按 30 秒计算
	 *
	 * @param fire 营火方块实体
	 * @return 剩余游戏刻数
	 */
	public static long remaining(CampfireBlockEntity fire) {
		CompoundTag data = fire.getPersistentData();
		if (!data.contains(TIMER)) {
			return 30 * 20;
		}
		long timer = data.getLong(TIMER);
		return timer > 0 ? Math.max(0, timer - fire.getLevel().getGameTime()) : -timer;
	}

	/**
	 * 将剩余燃料向上取整为秒并格式化为分秒
	 *
	 * @param fire 营火方块实体
	 * @return 形如 {@code 02:00} 的剩余时间
	 */
	public static String formatRemaining(CampfireBlockEntity fire) {
		long seconds = (remaining(fire) + 19) / 20;
		long minutes = seconds / 60;
		long remainder = seconds % 60;
		return (minutes < 10 ? "0" : "") + minutes + ":" + (remainder < 10 ? "0" : "") + remainder;
	}

	/**
	 * 正数为产灰燃料, 负数为只供热的燃料, 相邻同类合并
	 */
	public static boolean add(CampfireBlockEntity fire, ItemStack stack) {
		int ticks = (int) Math.min(LIMIT, remaining(fire));
		int accepted = Math.min(LIMIT - ticks, seconds(stack) * 20);
		if (accepted <= 0) {
			return false;
		}
		settle(fire, ticks);
		CompoundTag data = fire.getPersistentData();
		int[] queue = data.getIntArray(QUEUE);
		// 初始火种和旧存档中无法追溯来源的燃料只供热
		if (queue.length == 0 && ticks > 0) {
			queue = new int[]{-ticks};
		}
		boolean organic = StItems.PLANT_FIBER.isIn(stack) || stack.is(Items.STICK)
				|| stack.is(ItemTags.PLANKS) || stack.is(ItemTags.LOGS);
		if (queue.length == 0 || (queue[queue.length - 1] > 0) != organic) {
			queue = Arrays.copyOf(queue, queue.length + 1);
		}
		queue[queue.length - 1] += organic ? accepted : -accepted;
		data.putIntArray(QUEUE, queue);
		ticks += accepted;
		save(fire, fire.getBlockState().getValue(CampfireBlock.LIT) ? fire.getLevel().getGameTime() + ticks : -ticks);
		return true;
	}

	/**
	 * 按剩余时长从队首扣除已烧掉的部分, 满灰后仍消耗燃料
	 */
	private static void settle(CampfireBlockEntity fire, long remaining) {
		CompoundTag data = fire.getPersistentData();
		int[] queue = data.getIntArray(QUEUE);
		long spent = -remaining;
		for (int segment : queue) {
			spent += Math.abs(segment);
		}
		if (spent <= 0) {
			return;
		}
		int ash = data.getInt(ASH);
		int index = 0;
		while (spent > 0 && index < queue.length) {
			int segment = queue[index];
			int burned = (int) Math.min(spent, Math.abs(segment));
			if (segment > 0) {
				ash = Math.min(ASH_LIMIT * ASH_TICKS, ash + burned);
			}
			spent -= burned;
			queue[index] -= Integer.signum(segment) * burned;
			if (queue[index] == 0) {
				index++;
			}
		}
		if (index == queue.length) {
			data.remove(QUEUE);
		} else if (index > 0) {
			data.putIntArray(QUEUE, Arrays.copyOfRange(queue, index, queue.length));
		} else {
			data.putIntArray(QUEUE, queue);
		}
		data.putInt(ASH, ash);
		fire.setChanged();
	}

	/**
	 * 返回已结算的整份草木灰
	 */
	public static int ashCount(CampfireBlockEntity fire) {
		return fire.getPersistentData().getInt(ASH) / ASH_TICKS;
	}

	/**
	 * 先扣除整份再交付, 保留不足一份的进度
	 */
	public static int collect(CampfireBlockEntity fire) {
		if (fire.getBlockState().getValue(CampfireBlock.LIT) || remaining(fire) != 0) {
			return 0;
		}
		settle(fire, 0);
		int count = ashCount(fire);
		if (count > 0) {
			CompoundTag data = fire.getPersistentData();
			data.putInt(ASH, data.getInt(ASH) % ASH_TICKS);
			save(fire, 0);
		}
		return count;
	}

	/**
	 * 拆除时只掉落已烧成的整份灰
	 */
	public static void dropAsh(CampfireBlockEntity fire) {
		ProcessingEvent.heat(fire, false, true);
		settle(fire, remaining(fire));
		int count = ashCount(fire);
		CompoundTag data = fire.getPersistentData();
		data.remove(QUEUE);
		data.remove(ASH);
		data.remove(TIMER);
		if (count > 0) {
			Block.popResource(fire.getLevel(), fire.getBlockPos(), StItems.WOOD_ASH.asStack(count));
		}
	}

	/**
	 * 点燃有燃料的营火, 无燃料时提示玩家
	 *
	 * @param fire   营火方块实体
	 * @param player 执行点火的玩家
	 * @return 成功点燃时返回 {@code true}
	 */
	public static boolean ignite(CampfireBlockEntity fire, Player player) {
		long ticks = remaining(fire);
		if (ticks == 0) {
			player.displayClientMessage(Component.translatable(StTranKeys.MESSAGE_NEEDS_FUEL), true);
			return false;
		}
		Level level = fire.getLevel();
		save(fire, level.getGameTime() + ticks);
		level.setBlockAndUpdate(fire.getBlockPos(), fire.getBlockState().setValue(CampfireBlock.LIT, true));
		return true;
	}

	/**
	 * 处理燃尽熄火, 并为其他方式点燃的营火启动计时
	 *
	 * @param fire 营火方块实体
	 * @return 仍有燃料并可继续烹饪时返回 {@code true}
	 */
	public static boolean tick(CampfireBlockEntity fire) {
		ProcessingEvent.heat(fire, true, false);
		Level level = fire.getLevel();
		long ticks = remaining(fire);
		// 每秒更新灰量, 添料, 暂停和拆除时另行结算到当前刻
		if (ticks % 20 == 0) {
			int before = ashCount(fire);
			settle(fire, ticks);
			if (ticks > 0 && ashCount(fire) != before) {
				BlockState state = fire.getBlockState();
				level.sendBlockUpdated(fire.getBlockPos(), state, state, 2);
			}
		}
		if (ticks == 0) {
			BlockState state = fire.getBlockState();
			CampfireBlock.dowse(null, level, fire.getBlockPos(), state);
			save(fire, 0);
			level.setBlockAndUpdate(fire.getBlockPos(), state.setValue(CampfireBlock.LIT, false));
			return false;
		}
		if (fire.getPersistentData().getLong(TIMER) <= 0) {
			save(fire, level.getGameTime() + ticks);
		}
		return true;
	}

	/**
	 * 将熄灭时刻换算为剩余燃料, 供重新点燃时使用
	 *
	 * @param fire 营火方块实体
	 */
	public static void pause(CampfireBlockEntity fire) {
		ProcessingEvent.heat(fire, false, false);
		if (fire.getPersistentData().getLong(TIMER) > 0) {
			long ticks = remaining(fire);
			settle(fire, ticks);
			save(fire, -ticks);
		}
	}

	/**
	 * 保存营火计时值并向客户端发送方块更新
	 *
	 * @param fire  营火方块实体
	 * @param timer 计时值, 正数为熄灭时刻, 非正数的相反数为待燃刻数
	 */
	private static void save(CampfireBlockEntity fire, long timer) {
		fire.getPersistentData().putLong(TIMER, timer);
		fire.setChanged();
		BlockState state = fire.getBlockState();
		fire.getLevel().sendBlockUpdated(fire.getBlockPos(), state, state, 2);
	}
}