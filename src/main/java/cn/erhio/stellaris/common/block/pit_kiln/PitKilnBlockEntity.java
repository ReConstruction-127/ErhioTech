package cn.erhio.stellaris.common.block.pit_kiln;

import cn.erhio.stellaris.api.block.entity.BasicBlockEntity;
import cn.erhio.stellaris.api.block.entity.ITickableBlockEntity;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitKilnBatchRecipe;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.stellaris.common.register.StRecipeTypes;
import cn.erhio.stellaris.event.FlintsMakeFire;
import cn.erhio.stellaris.event.StoneAgeEvent;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * 坯位, 铺底材料, 燃料和预定成品分区保存
 */
public class PitKilnBlockEntity extends BasicBlockEntity implements ITickableBlockEntity<PitKilnBlockEntity>, IFluidHandler {
	public static final int CAPACITY = 4;
	public static final int BEDDING = CAPACITY;
	public static final int FUEL = BEDDING + PitKilnBatchRecipe.MAX_FUEL;
	private static final int RESULTS = FUEL + PitKilnBatchRecipe.MAX_FUEL;
	private final NonNullList<ItemStack> items = NonNullList.withSize(RESULTS + CAPACITY, ItemStack.EMPTY);
	@Getter
	private int remaining;
	@Getter
	private boolean finished;
	private ResourceLocation batchId;
	private int time;
	private int peakTemperature;
	private int beddingSize;
	private int fuelSize;
	@Getter
	private PitSmelting smelting;

	// 只让装有坩埚的冶炼坑提供只读流体槽
	@Nullable
	public IFluidHandler getFluidHandler() {
		return smelting != null && smelting.isCrucible() ? this : null;
	}

	@Override
	public int getTanks() {
		return getFluidHandler() == null ? 0 : 1;
	}

	@Override
	public FluidStack getFluidInTank(int tank) {
		return tank == 0 && getTanks() > 0 ? smelting.liquid() : FluidStack.EMPTY;
	}

	@Override
	public int getTankCapacity(int tank) {
		return tank == 0 && getTanks() > 0 ? PitSmelting.CAPACITY : 0;
	}

	@Override
	public boolean isFluidValid(int tank, FluidStack stack) {
		return false;
	}

	@Override
	public int fill(FluidStack resource, FluidAction action) {
		return 0;
	}

	@Override
	public FluidStack drain(FluidStack resource, FluidAction action) {
		return FluidStack.EMPTY;
	}

	@Override
	public FluidStack drain(int maxDrain, FluidAction action) {
		return FluidStack.EMPTY;
	}

	/**
	 * 将任意用量按装填比例分配至四片草层或四根柴的位置
	 */
	public ItemStack displayStack(int start, int index) {
		int size = start == BEDDING ? beddingSize : fuelSize;
		int offset = index * Math.max(1, size) / CAPACITY;
		return items.get(start + offset);
	}

	/**
	 * 初始化空窑
	 */
	public PitKilnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	/**
	 * 已装坯时只匹配同一方案, 重叠的配方按 ID 稳定选择
	 */
	@Nullable
	public static PitKilnRecipe find(Level level, ItemStack stack, @Nullable ResourceLocation batchId) {
		SingleRecipeInput input = new SingleRecipeInput(stack.copyWithCount(1));
		RecipeHolder<PitKilnRecipe> selected = null;
		for (RecipeHolder<PitKilnRecipe> holder : level.getRecipeManager()
				.getAllRecipesFor(StRecipeTypes.PIT_KILN.getRecipeType())) {
			PitKilnRecipe recipe = holder.value();
			if (recipe.isBatch() || (batchId != null && !batchId.equals(recipe.getBatchId()))) {
				continue;
			}
			if (recipe.matches(input, level) && PitKilnBatchRecipe.find(level, recipe.getBatchId()) != null
					&& (selected == null || holder.id().compareTo(selected.id()) < 0)) {
				selected = holder;
			}
		}
		return selected == null ? null : selected.value();
	}

	/**
	 * 未点火时读取当前数据包的整窑规则
	 */
	@Nullable
	public PitKilnBatchRecipe getBatch() {
		if (level == null || batchId == null) {
			return null;
		}
		return PitKilnBatchRecipe.find(level, batchId);
	}

	/**
	 * 按本次点火时保存的峰值和总时长计算升温进度
	 */
	public int getTemperature() {
		if (time <= 0) {
			return 0;
		}
		int heatTicks = Math.max(1, time - 20);
		return Math.round(peakTemperature * Math.min(1.0F, (float) (time - remaining) / heatTicks));
	}

	/**
	 * 读取渲染所需的实际物品
	 */
	public ItemStack stack(int slot) {
		return items.get(slot);
	}

	/**
	 * 各组槽位按顺序填充, 逆序撤回
	 */
	public int getCount(int start) {
		int size = 0;
		int limit = start == 0 ? CAPACITY : PitKilnBatchRecipe.MAX_FUEL;
		while (size < limit && !items.get(start + size).isEmpty()) {
			size++;
		}
		return size;
	}

	/**
	 * 普通坑窑和冶炼坑分别使用独立的模型阶段
	 */
	private int stage() {
		if (smelting != null) {
			return PitKilnBlock.SMELTING_OFFSET + smelting.modelStage();
		}
		int logs = Math.min(PitKilnBlock.LAYERS, getCount(FUEL));
		if (logs > 0) {
			return PitKilnBlock.LAYERS + logs;
		}
		return Math.min(PitKilnBlock.LAYERS, getCount(BEDDING));
	}

	/**
	 * 区块加载后恢复方块状态与库存阶段一致
	 */
	@Override
	protected void onLoaded() {
		super.onLoaded();
		if (isServer() && getBlockState().getValue(PitKilnBlock.STAGE) != stage()) {
			refresh();
		}
	}

	/**
	 * 点火后锁住整窑, 烧完只能逐件领取
	 */
	public void use(Player player, InteractionHand hand, Vec3 hit) {
		if (smelting == null && batchId == null && getCount(0) == 0
				&& PitSmelting.canStart(level, player.getItemInHand(hand))) {
			smelting = new PitSmelting();
		}
		if (smelting != null) {
			boolean burning = smelting.getBurn() > 0;
			boolean hadCrucible = smelting.isCrucible();
			smelting.use(this, player, hand, hit);
			if (hadCrucible != smelting.isCrucible()) {
				invalidateCaps();
			}
			if (burning) {
				return;
			}
			if (smelting.isEmpty()) {
				level.removeBlock(worldPosition, false);
			} else {
				refresh();
			}
			return;
		}
		if (remaining > 0) {
			return;
		}
		ItemStack held = player.getItemInHand(hand);
		int clay = getCount(0);
		int straw = getCount(BEDDING);
		int logs = getCount(FUEL);
		if (held.isEmpty()) {
			if (finished || player.isShiftKeyDown()) {
				int end = logs > 0 ? FUEL + logs : straw > 0 ? BEDDING + straw : clay;
				if (end > 0) {
					StoneAgeEvent.give(player, items.set(end - 1, ItemStack.EMPTY));
				}
				if (getCount(0) == 0) {
					level.removeBlock(worldPosition, false);
					return;
				}
				refresh();
			}
			return;
		}
		if (finished) {
			return;
		}
		PitKilnBatchRecipe batch = getBatch();
		int slot;
		if (batch != null && batch.getIgniter().test(held)) {
			if (FlintsMakeFire.hasFlints(player)) {
				if (hand == InteractionHand.MAIN_HAND && canIgnite(batch)) {
					sound(SoundEvents.FLINTANDSTEEL_USE);
					// 双手燧石只尝试当前窑, 不进入耐久工具的传火流程
					if (FlintsMakeFire.strike(player) && ignite(batch)) {
						refresh();
					}
				}
				return;
			}
			int ignited = igniteNearby(held, batch);
			if (ignited > 0) {
				held.hurtAndBreak(ignited, player, LivingEntity.getSlotForHand(hand));
				sound(SoundEvents.FLINTANDSTEEL_USE);
			}
			return;
		}
		if (!player.isShiftKeyDown()) {
			return;
		}
		if (batch != null && logs == 0 && straw < batch.getBedding().count()
				&& batch.getBedding().ingredient().test(held)) {
			slot = BEDDING + straw;
		} else if (batch != null && straw == batch.getBedding().count() && logs < batch.getFuel().count()
				&& batch.getFuel().ingredient().test(held)) {
			slot = FUEL + logs;
		} else if (straw == 0 && logs == 0 && clay < CAPACITY) {
			PitKilnRecipe recipe = find(level, held, batchId);
			if (recipe == null) {
				return;
			}
			batchId = recipe.getBatchId();
			slot = clay;
		} else {
			return;
		}
		if (batch != null) {
			beddingSize = batch.getBedding().count();
			fuelSize = batch.getFuel().count();
		}
		items.set(slot, held.copyWithCount(1));
		held.consume(1, player);
		sound(slot >= FUEL ? SoundEvents.WOOD_PLACE
				: slot >= BEDDING ? SoundEvents.GRASS_PLACE : SoundEvents.STONE_PLACE);
		refresh();
	}

	/**
	 * 点燃这个和附近的坑窑.
	 */
	private int igniteNearby(ItemStack igniter, PitKilnBatchRecipe batch) {
		int limit = Math.max(0, igniter.getMaxDamage() - igniter.getDamageValue());
		if (limit == 0 || !ignite(batch)) {
			return 0;
		}
		int ignited = 1;
		ArrayDeque<BlockPos> pending = new ArrayDeque<>();
		Set<BlockPos> checked = new HashSet<>();
		pending.add(worldPosition);
		while (!pending.isEmpty() && ignited < limit) {
			BlockPos source = pending.removeFirst();
			for (int x = -1; x <= 1 && ignited < limit; x++) {
				for (int z = -1; z <= 1 && ignited < limit; z++) {
					if (x == 0 && z == 0) {
						continue;
					}
					BlockPos targetPos = source.offset(x, 0, z);
					if (!checked.add(targetPos)
							|| !(level.getBlockEntity(targetPos) instanceof PitKilnBlockEntity kiln)
							|| kiln.remaining > 0 || kiln.finished) {
						continue;
					}
					PitKilnBatchRecipe nearbyBatch = kiln.getBatch();
					if (nearbyBatch != null && nearbyBatch.getIgniter().test(igniter) && kiln.ignite(nearbyBatch)) {
						kiln.refresh();
						pending.addLast(targetPos);
						ignited++;
					}
				}
			}
		}
		if (ignited > 0) {
			refresh();
		}
		return ignited;
	}

	/**
	 * Revalidates fuel and material against the batch.
	 */
	private boolean matchesFuel(int start, SizedIngredient material) {
		if (getCount(start) != material.count()) {
			return false;
		}
		for (int i = 0; i < material.count(); i++) {
			if (!material.ingredient().test(items.get(start + i))) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 解析全部坯位的产物, 点火与界面提示共用同一校验
	 */
	@Nullable
	private NonNullList<ItemStack> resolve(PitKilnBatchRecipe batch) {
		int clay = getCount(0);
		if (clay == 0 || !matchesFuel(BEDDING, batch.getBedding()) || !matchesFuel(FUEL, batch.getFuel())) {
			return null;
		}
		NonNullList<ItemStack> results = NonNullList.withSize(clay, ItemStack.EMPTY);
		for (int i = 0; i < clay; i++) {
			PitKilnRecipe recipe = find(level, items.get(i), batchId);
			if (recipe == null) {
				return null;
			}
			results.set(i, recipe.assemble(new SingleRecipeInput(items.get(i)), level.registryAccess()));
		}
		return results;
	}

	/**
	 * 配方失效时不再提示可以点火
	 */
	public boolean canIgnite(PitKilnBatchRecipe batch) {
		return resolve(batch) != null;
	}

	/**
	 * 点火时一次锁定整窑参数和成品
	 */
	private boolean ignite(PitKilnBatchRecipe batch) {
		NonNullList<ItemStack> results = resolve(batch);
		if (results == null) {
			return false;
		}
		for (int i = 0; i < results.size(); i++) {
			items.set(RESULTS + i, results.get(i));
		}
		beddingSize = batch.getBedding().count();
		fuelSize = batch.getFuel().count();
		time = batch.getTime();
		peakTemperature = batch.getPeakTemperature();
		remaining = time;
		return true;
	}

	/**
	 * 每秒同步一次倒计时, 到期后原位替换原料并清空燃料
	 */
	@Override
	public void serverTick(Level world, BlockPos pos, BlockState state, PitKilnBlockEntity entity) {
		if (smelting != null) {
			if (smelting.tick()) {
				refresh();
			} else if (smelting.isHot()) {
				markDirty();
			}
			return;
		}
		if (remaining <= 0) {
			return;
		}
		remaining--;
		if (remaining == 0) {
			int clay = getCount(0);
			for (int i = 0; i < clay; i++) {
				items.set(i, items.get(RESULTS + i));
			}
			for (int i = BEDDING; i < items.size(); i++) {
				items.set(i, ItemStack.EMPTY);
			}
			finished = true;
			sound(SoundEvents.FIRE_EXTINGUISH);
			refresh();
		} else if (remaining % 20 == 0) {
			markDirtyAndUpdate();
		} else {
			markDirty();
		}
	}

	/**
	 * 粒子只在客户端生成, 不放置会蔓延的火焰方块
	 */
	@Override
	public void clientTick(Level world, BlockPos pos, BlockState state, PitKilnBlockEntity entity) {
		if (!state.getValue(PitKilnBlock.LIT)) {
			return;
		}
		if (smelting != null) {
			boolean alongX = world.random.nextBoolean();
			double edge = world.random.nextBoolean() ? 0.0625 : 0.9375;
			double offset = world.random.nextDouble();
			double x = pos.getX() + (alongX ? offset : edge);
			double z = pos.getZ() + (alongX ? edge : offset);
			world.addParticle(ParticleTypes.SMALL_FLAME, x, pos.getY() + 0.9, z, 0, 0.012, 0);
			if (world.random.nextInt(5) == 0) {
				world.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 1.0, z, 0, 0.035, 0);
			}
			return;
		}
		double x = pos.getX() + 0.1 + world.random.nextDouble() * 0.8;
		double z = pos.getZ() + 0.1 + world.random.nextDouble() * 0.8;
		world.addParticle(ParticleTypes.FLAME, x, pos.getY() + 1.02, z, 0, 0.025, 0);
		if (world.random.nextInt(4) == 0) {
			world.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, pos.getY() + 1.05, z, 0, 0.07, 0);
		}
	}

	/**
	 * 点火后燃料只用于渲染, 拆除时不返还预定成品
	 */
	public void dropContents() {
		if (smelting != null) {
			smelting.drop(level, worldPosition);
			return;
		}
		int limit = remaining > 0 ? BEDDING : RESULTS;
		for (int i = 0; i < limit; i++) {
			if (!items.get(i).isEmpty()) {
				Block.popResource(level, worldPosition, items.set(i, ItemStack.EMPTY));
			}
		}
	}

	/**
	 * 更新轮廓, 光照和客户端库存
	 */
	private void refresh() {
		BlockState state = getBlockState().setValue(PitKilnBlock.STAGE, stage())
				.setValue(PitKilnBlock.LIT, smelting == null ? remaining > 0 : smelting.getBurn() > 0);
		if (state != getBlockState()) {
			level.setBlockAndUpdate(worldPosition, state);
		}
		markDirtyAndUpdate();
	}

	/**
	 * 向附近玩家播放操作音效
	 */
	void sound(SoundEvent event) {
		level.playSound(null, worldPosition, event, SoundSource.BLOCKS, 0.8F, 1.0F);
	}

	/**
	 * 区块读写使用传入的注册表, 此时实体可能尚未关联世界
	 */
	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.saveAdditional(tag, provider);
		if (smelting != null) {
			tag.put("smelting", smelting.save(provider));
			return;
		}
		ContainerHelper.saveAllItems(tag, items, provider);
		if (batchId != null) {
			tag.putString("batch", batchId.toString());
		}
		tag.putInt("bedding_size", beddingSize);
		tag.putInt("fuel_size", fuelSize);
		tag.putInt("duration", time);
		tag.putInt("peak_temperature", peakTemperature);
		tag.putInt("remaining", remaining);
		tag.putBoolean("finished", finished);
	}

	/**
	 * 加载前清空旧槽位, 避免取走的物品继续显示
	 */
	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.loadAdditional(tag, provider);
		IFluidHandler previous = getFluidHandler();
		smelting = tag.contains("smelting") ? PitSmelting.load(tag.getCompound("smelting"), provider) : null;
		if (previous != getFluidHandler() && level != null) {
			invalidateCaps();
		}
		items.clear();
		ContainerHelper.loadAllItems(tag, items, provider);
		batchId = tag.contains("batch") ? ResourceLocation.tryParse(tag.getString("batch")) : null;
		beddingSize = Math.clamp(tag.getInt("bedding_size"), 1, PitKilnBatchRecipe.MAX_FUEL);
		fuelSize = Math.clamp(tag.getInt("fuel_size"), 1, PitKilnBatchRecipe.MAX_FUEL);
		time = tag.getInt("duration");
		peakTemperature = tag.getInt("peak_temperature");
		remaining = tag.getInt("remaining");
		finished = tag.getBoolean("finished");
	}

	/**
	 * 首次跟踪区块和后续更新共用存档格式
	 */
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
		return saveWithoutMetadata(provider);
	}

	/**
	 * 同步区块初始数据
	 */
	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
		loadAdditional(tag, provider);
	}

	/**
	 * 同步单次操作和烧制倒计时
	 */
	@Override
	public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
							 HolderLookup.Provider provider) {
		handleUpdateTag(packet.getTag(), provider);
	}
}