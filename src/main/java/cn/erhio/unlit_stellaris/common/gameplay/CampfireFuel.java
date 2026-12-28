package cn.erhio.unlit_stellaris.common.gameplay;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.lang.StTranKeys;
import cn.erhio.unlit_stellaris.common.register.StItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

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
	 * 添加燃料并按容量上限截断, 熄灭时保存待燃时长
	 *
	 * @param fire    营火方块实体
	 * @param seconds 单件燃料提供的燃烧秒数
	 * @return 燃料被接受时返回 {@code true}, 由调用方扣除物品
	 */
	public static boolean add(CampfireBlockEntity fire, int seconds) {
		long ticks = remaining(fire);
		if (ticks >= LIMIT || seconds <= 0) {
			return false;
		}
		ticks = Math.min(LIMIT, ticks + seconds * 20L);
		save(fire, fire.getBlockState().getValue(CampfireBlock.LIT) ? fire.getLevel().getGameTime() + ticks : -ticks);
		return true;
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
		Level level = fire.getLevel();
		long ticks = remaining(fire);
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
		if (fire.getPersistentData().getLong(TIMER) > 0) {
			save(fire, -remaining(fire));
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