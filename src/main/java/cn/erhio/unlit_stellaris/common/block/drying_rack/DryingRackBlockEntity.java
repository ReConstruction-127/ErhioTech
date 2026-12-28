package cn.erhio.unlit_stellaris.common.block.drying_rack;

import cn.erhio.unlit_stellaris.api.block.entity.BasicBlockEntity;
import cn.erhio.unlit_stellaris.api.block.entity.ITickableBlockEntity;
import cn.erhio.unlit_stellaris.common.block.drying_rack.capability.DryingRackItemHandler;
import cn.erhio.unlit_stellaris.common.recipe.drying.DryingRecipe;
import cn.erhio.unlit_stellaris.common.register.item.StFoods;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.Tags;

/**
 * 保存各槽物品和晾晒进度的晾晒架方块实体
 */
public class DryingRackBlockEntity extends BasicBlockEntity implements ITickableBlockEntity<DryingRackBlockEntity> {
	/**
	 * 单层可晾晒的格数
	 */
	public static final int LAYER_SLOTS = 4;

	/**
	 * 双层摆满时的总格数
	 */
	public static final int SLOTS = LAYER_SLOTS * 2;

	/**
	 * 晾晒中同步进度的间隔刻数
	 */
	private static final int SYNC_INTERVAL = 20;

	/**
	 * 露天受潮达到发霉所需的游戏刻数
	 */
	private static final int RAIN_MOLD_TICKS = 1200;

	/**
	 * 泡水达到发霉所需的游戏刻数
	 */
	private static final int WATER_MOLD_TICKS = 600;

	/**
	 * 常规环境下的晾晒速度倍率
	 */
	private static final double NORMAL_SPEED = 1.0;

	/**
	 * 下界与干燥群系的晾晒速度倍率
	 */
	private static final double HOT_SPEED = 3.5;

	/**
	 * 每格的物品
	 */
	private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

	/**
	 * 每格的物品晾晒进度
	 */
	private final double[] progress = new double[SLOTS];

	/**
	 * 每格的物品晾晒时长
	 */
	private final int[] time = new int[SLOTS];

	/**
	 * 距上次同步给客户端的刻数
	 */
	private int syncTicks;

	/**
	 * 当前连续受潮的游戏刻数
	 */
	private int wetTicks;

	/**
	 * 供能力查询使用的物品处理器
	 */
	@Getter
	private final DryingRackItemHandler itemHandler = new DryingRackItemHandler(this);

	/**
	 * 创建晾晒架方块实体
	 *
	 * @param type  方块实体类型
	 * @param pos   方块坐标
	 * @param state 方块状态
	 */
	public DryingRackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	/**
	 * 按层数计算开放槽位
	 *
	 * @return 每层开放 4 个槽位
	 */
	public int slotCount() {
		return getBlockState().getValue(DryingRackBlock.LAYERS) * LAYER_SLOTS;
	}

	/**
	 * 读取指定槽位的物品堆叠
	 *
	 * @param slot 槽位下标
	 * @return 槽内物品, 空槽返回空堆叠
	 */
	public ItemStack getStack(int slot) {
		return items.get(slot);
	}

	/**
	 * 检查槽位开放且为空, 并确认物品有晾晒配方
	 *
	 * @param slot  槽位下标
	 * @param stack 待放入的物品堆叠
	 * @return 满足放入条件时返回 {@code true}
	 */
	public boolean valid(int slot, ItemStack stack) {
		if (slot < 0 || slot >= slotCount() || !items.get(slot).isEmpty() || level == null) {
			return false;
		}
		return DryingRecipe.find(level, stack) != null;
	}

	/**
	 * 检查非空槽是否达到配方所需晾晒时长
	 *
	 * @param slot 槽位下标
	 * @return 槽位有物品且已达到所需时长时返回 {@code true}
	 */
	public boolean isFinished(int slot) {
		return !items.get(slot).isEmpty() && time[slot] <= 0;
	}

	/**
	 * 计算槽位剩余的晾晒游戏刻数
	 *
	 * @param slot 槽位下标
	 * @return 剩余游戏刻数, 空槽或已完成时为 0
	 */
	public int remaining(int slot) {
		if (items.get(slot).isEmpty()) {
			return 0;
		}
		return (int) Math.ceil(Math.max(0.0, time[slot] - progress[slot]));
	}

	/**
	 * 从最大槽位下标开始查找非空槽
	 *
	 * @return 找到的槽位下标, 无物品时为 -1
	 */
	public int lastSlot() {
		for (int slot = SLOTS - 1; slot >= 0; slot--) {
			if (!items.get(slot).isEmpty()) {
				return slot;
			}
		}
		return -1;
	}

	/**
	 * 从最大槽位下标开始查找已晾晒完成的槽
	 *
	 * @return 找到的槽位下标, 无匹配时为 -1
	 */
	public int lastFinished() {
		for (int slot = SLOTS - 1; slot >= 0; slot--) {
			if (isFinished(slot)) {
				return slot;
			}
		}
		return -1;
	}

	/**
	 * 从指定层的首槽开始查找空槽
	 *
	 * @param base 该层第一个槽位的下标
	 * @return 找到的空槽下标, 该层已满时为 -1
	 */
	public int emptySlot(int base) {
		for (int slot = base; slot < base + LAYER_SLOTS; slot++) {
			if (items.get(slot).isEmpty()) {
				return slot;
			}
		}
		return -1;
	}

	/**
	 * 放入一件物品并开始计时, 配方耗时为零时直接换成产物
	 *
	 * @param slot  槽位下标
	 * @param stack 待放入的物品堆叠
	 * @return 成功放入时返回 {@code true}
	 */
	public boolean insert(int slot, ItemStack stack) {
		if (level == null || slot < 0 || slot >= SLOTS || !items.get(slot).isEmpty()) {
			return false;
		}
		RecipeHolder<DryingRecipe> holder = DryingRecipe.find(level, stack);

		if (holder == null) {
			return false;
		}
		DryingRecipe recipe = holder.value();
		items.set(slot, stack.copyWithCount(1));
		progress[slot] = 0;
		time[slot] = recipe.getTime();

		if (time[slot] <= 0) {
			items.set(slot, recipe.getResult().copy());
		}
		markDirtyAndUpdate();
		return true;
	}

	/**
	 * 取出指定槽的物品并清零计时
	 *
	 * @param slot 槽位下标
	 * @return 取出的物品, 空槽返回空堆叠
	 */
	public ItemStack take(int slot) {
		ItemStack stack = items.get(slot);
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		items.set(slot, ItemStack.EMPTY);
		progress[slot] = 0;
		time[slot] = 0;
		markDirtyAndUpdate();
		return stack;
	}

	/**
	 * 在方块中心掉落全部库存并清空进度
	 *
	 * @param level 世界
	 * @param pos   方块坐标
	 */
	public void dropItems(Level level, BlockPos pos) {
		boolean changed = false;

		for (int slot = 0; slot < SLOTS; slot++) {
			ItemStack stack = items.get(slot);
			if (stack.isEmpty()) {
				continue;
			}
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
			items.set(slot, ItemStack.EMPTY);
			progress[slot] = 0;
			time[slot] = 0;
			changed = true;
		}

		if (changed) {
			markDirty();
		}
	}

	/**
	 * 将所有未完成物品替换为受潮发霉的食物
	 *
	 * @return 至少替换一件物品时返回 {@code true}
	 */
	private boolean spoilUnfinished() {
		boolean spoiled = false;

		for (int slot = 0; slot < SLOTS; slot++) {
			if (items.get(slot).isEmpty() || time[slot] <= 0) {
				continue;
			}
			items.set(slot, StFoods.MONSOON_DELIGHT.asStack());
			progress[slot] = 0;
			time[slot] = 0;
			spoiled = true;
		}
		return spoiled;
	}

	/**
	 * 获取当前连续受潮时长
	 *
	 * @return 已连续受潮的游戏刻数
	 */
	public int wetTicks() {
		return wetTicks;
	}

	/**
	 * 判断晾晒架当前是否处于会增加发霉计时的状态
	 *
	 * @param level 世界
	 * @param pos   晾晒架坐标
	 * @param state 晾晒架方块状态
	 * @return 泡水或直接淋到雨雪时返回 {@code true}
	 */
	public boolean isWet(Level level, BlockPos pos, BlockState state) {
		return state.getValue(DryingRackBlock.WATERLOGGED) || (!canDrying(level, pos, state) && isExposed(level, pos));
	}

	/**
	 * 获取当前天气下达到发霉所需的游戏刻数
	 *
	 * @param state 晾晒架方块状态
	 * @return 当前状态的发霉阈值
	 */
	public int moldTicks(BlockState state) {
		return state.getValue(DryingRackBlock.WATERLOGGED) ? WATER_MOLD_TICKS : RAIN_MOLD_TICKS;
	}

	/**
	 * 检查晾晒架能否推进晾晒进度
	 *
	 * @param level 世界
	 * @param pos   方块坐标
	 * @param state 晾晒架的方块状态
	 * @return 未含水且当地没有雨雪时返回 {@code true}
	 */
	public static boolean canDrying(Level level, BlockPos pos, BlockState state) {
		if (state.getValue(DryingRackBlock.WATERLOGGED)) {
			return false;
		}
		if (!level.isRaining()) {
			return true;
		}
		BlockPos above = pos.above();
		return level.getBiome(above)
				.value()
				.getPrecipitationAt(above) == Biome.Precipitation.NONE;
	}

	/**
	 * 计算当前环境的晾晒速度倍率
	 *
	 * @param level 世界
	 * @param pos   晾晒架坐标
	 * @return 下界或沙漠恶地群系时为 3.5, 其余为 1.0
	 */
	private static double dryingSpeed(Level level, BlockPos pos) {
		Holder<Biome> biome = level.getBiome(pos);

		if (level.dimension() == Level.NETHER) {
			return HOT_SPEED;
		}
		if (biome.is(Tags.Biomes.IS_DESERT) || biome.is(Tags.Biomes.IS_BADLANDS)) {
			return HOT_SPEED;
		}
		return NORMAL_SPEED;
	}

	/**
	 * 按原版降雨的遮挡条件检查架子上方, 同时适用于降雪
	 *
	 * @param level 世界
	 * @param pos   晾晒架坐标
	 * @return 雨雪能直接落到架子上时返回 {@code true}
	 */
	private static boolean isExposed(Level level, BlockPos pos) {
		BlockPos above = pos.above();
		return level.canSeeSky(above) && level.getHeight(Heightmap.Types.MOTION_BLOCKING, above.getX(), above.getZ()) <= above.getY();
	}

	/**
	 * 在服务端按天气调整晾晒进度, 完成后换成产物并同步客户端
	 *
	 * @param level  世界
	 * @param pos    方块坐标
	 * @param state  晾晒架的方块状态
	 * @param entity 参与刻更新的晾晒架方块实体
	 */
	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state, DryingRackBlockEntity entity) {
		boolean drying = canDrying(level, pos, state);
		double speed = dryingSpeed(level, pos);
		boolean wetting = !drying && !state.getValue(DryingRackBlock.WATERLOGGED) && isExposed(level, pos);
		boolean waterlogged = state.getValue(DryingRackBlock.WATERLOGGED);
		boolean changed = false;
		boolean finished = false;
		boolean hasUnfinished = false;

		for (int slot = 0; slot < SLOTS; slot++) {
			if (items.get(slot).isEmpty() || time[slot] <= 0) {
				continue;
			}
			hasUnfinished = true;
			if (progress[slot] >= time[slot]) {
				RecipeHolder<DryingRecipe> holder = DryingRecipe.find(level, items.get(slot));

				if (holder != null) {
					items.set(slot, holder.value().getResult().copy());
					progress[slot] = 0;
					time[slot] = 0;
					finished = true;
				}
				continue;
			}
			if (!drying) {
				if (waterlogged) {
					if (progress[slot] > 0) {
						progress[slot] = 0;
						changed = true;
					}
				} else if (wetting && progress[slot] > 0) {
					progress[slot]--;
					changed = true;
				}
				continue;
			}
			progress[slot] += speed;
			changed = true;

			if (progress[slot] < time[slot]) {
				continue;
			}
			RecipeHolder<DryingRecipe> holder = DryingRecipe.find(level, items.get(slot));

			if (holder == null) {
				continue;
			}
			items.set(slot, holder.value().getResult().copy());
			progress[slot] = 0;
			time[slot] = 0;
			finished = true;
		}

		if (!hasUnfinished || drying || (!waterlogged && !wetting)) {
			wetTicks = 0;
		} else {
			wetTicks++;
			changed = true;
			int moldTicks = waterlogged ? WATER_MOLD_TICKS : RAIN_MOLD_TICKS;

			if (wetTicks >= moldTicks) {
				changed = spoilUnfinished() || changed;
				wetTicks = 0;
			}
		}

		if (changed) {
			syncTicks++;
		}
		// 暂停或退回起点时同步最后一次进度变化
		if (finished || syncTicks >= SYNC_INTERVAL || (!changed && syncTicks > 0)) {
			syncTicks = 0;
			markDirtyAndUpdate();
		} else if (changed) {
			markDirty();
		}
	}

	/**
	 * 写入非空槽位的物品, 已晾晒刻数和所需时长
	 *
	 * @param tag 方块实体的 NBT 数据
	 */
	@Override
	protected void write(CompoundTag tag) {
		HolderLookup.Provider provider = provider();

		if (provider == null) {
			return;
		}
		ListTag list = new ListTag();

		for (int slot = 0; slot < SLOTS; slot++) {
			if (items.get(slot).isEmpty()) {
				continue;
			}
			CompoundTag data = new CompoundTag();
			data.putInt("slot", slot);
			data.put("item", items.get(slot).save(provider));
			data.putDouble("progress", progress[slot]);
			data.putInt("time", time[slot]);
			list.add(data);
		}
		tag.put("drying", list);
		tag.putInt("wet_ticks", wetTicks);
	}

	/**
	 * 清空旧槽位数据并从 NBT 还原物品和计时
	 *
	 * @param tag 方块实体的 NBT 数据
	 */
	@Override
	protected void read(CompoundTag tag) {
		for (int slot = 0; slot < SLOTS; slot++) {
			items.set(slot, ItemStack.EMPTY);
			progress[slot] = 0;
			time[slot] = 0;
		}
		HolderLookup.Provider provider = provider();

		if (provider == null) {
			return;
		}
		ListTag list = tag.getList("drying", Tag.TAG_COMPOUND);

		for (int index = 0; index < list.size(); index++) {
			CompoundTag data = list.getCompound(index);
			int slot = data.getInt("slot");

			if (slot < 0 || slot >= SLOTS) {
				continue;
			}
			items.set(slot, ItemStack.parseOptional(provider, data.getCompound("item")));
			progress[slot] = data.getDouble("progress");
			time[slot] = data.getInt("time");
		}
		wetTicks = tag.getInt("wet_ticks");
	}

	/**
	 * 查找物品堆叠序列化所需的注册表
	 *
	 * @return 当前世界的注册表访问器, 世界未关联时为 null
	 */
	private HolderLookup.Provider provider() {
		return level == null ? null : level.registryAccess();
	}
}
