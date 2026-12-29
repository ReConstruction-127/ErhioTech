package cn.erhio.stellaris.common.block.stone_mill;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.block.entity.BasicBlockEntity;
import cn.erhio.stellaris.api.block.entity.ITickableBlockEntity;
import cn.erhio.stellaris.common.recipe.milling.MillingRecipe;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 石磨方块实体
 */
@Getter
public class StoneMillBlockEntity extends BasicBlockEntity implements GeoBlockEntity, IItemHandler, ITickableBlockEntity<StoneMillBlockEntity> {
	/**
	 * 石磨方块容量
	 */
	private static final int CAPACITY = 64;

	/**
	 * 石磨方块成品物品标签
	 */
	private static final String PRODUCT = StApis.loadResource("mill_product").toString();

	/**
	 * 客户端每圈用时, 不限制服务端交互
	 */
	private static final double TICKS_PER_REVOLUTION = 40.0D;

	/**
	 * 石磨方块动画实例缓存
	 */
	private final AnimatableInstanceCache animatableInstanceCache = GeckoLibUtil.createInstanceCache(this);

	/**
	 * 石磨方块原料槽
	 */
	private ItemStack input = ItemStack.EMPTY;

	/**
	 * 石磨方块成品槽
	 */
	private ItemStack legacyOutput = ItemStack.EMPTY;

	/**
	 * 石磨方块当前圈数
	 */
	private int turns;

	/**
	 * 石磨方块旧版暂存成品数量
	 */
	private int legacyCount;

	/**
	 * 服务端累计圈数, 跨批次保留未播完的角度
	 */
	private double revolutions;
	private double startRotation;
	private long startTick;
	private double rotationSpeed = 1.0D / TICKS_PER_REVOLUTION;

	/**
	 * 创建石磨, 初始原料槽为空
	 */
	public StoneMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	/**
	 * 上盘角度由模型逐帧计算, 无需关键帧控制器
	 */
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	/**
	 * 按世界时间追赶目标圈数, 到达后保持当前角度
	 */
	public double rotationAt(float partialTick) {
		if (level == null) {
			return revolutions;
		}
		double elapsed = Math.max(0.0D, level.getGameTime() - startTick + (double) partialTick);
		return Math.min(revolutions, startRotation + elapsed * rotationSpeed);
	}

	/**
	 * 收取上盘的原料, 旧版暂存的成品先排到盘面
	 */
	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state, StoneMillBlockEntity entity) {
		if (!legacyOutput.isEmpty()) {
			releaseLegacyOutput(level, pos);
			setChanged();
		}
		if (input.getCount() >= CAPACITY || (level.getGameTime() + pos.asLong()) % 4 != 0) {
			return;
		}
		AABB surface = new AABB(0.125D, 0.75D, 0.125D, 0.875D, 1.01D, 0.875D).move(pos);
		boolean changed = false;
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, surface)) {
			if (!item.isAlive() || !item.onGround() || item.getY() < surface.minY || item.getPersistentData().getBoolean(PRODUCT)) {
				continue;
			}
			ItemStack stack = item.getItem();
			int count = insert(stack);
			if (count == 0) {
				continue;
			}
			changed = true;
			if (count == stack.getCount()) {
				item.discard();
			} else {
				item.setItem(stack.copyWithCount(stack.getCount() - count));
			}
			if (input.getCount() >= CAPACITY) {
				break;
			}
		}
		if (changed) {
			markDirtyAndUpdate();
		}
	}

	/**
	 * 只合并同种且组件一致的原料, 返回实际收取数
	 */
	private int insert(ItemStack stack) {
		if (!input.isEmpty() && !ItemStack.isSameItemSameComponents(input, stack)) {
			return 0;
		}
		int limit = Math.min(CAPACITY, stack.getMaxStackSize());
		int count = Math.min(stack.getCount(), limit - input.getCount());
		if (count <= 0 || level == null) {
			return 0;
		}
		if (input.isEmpty() && MillingRecipe.find(level, stack) == null) {
			return 0;
		}
		input = stack.copyWithCount(input.getCount() + count);
		return count;
	}

	/**
	 * 潜行取回剩余原料, 未完成的进度不转给下一件
	 */
	public ItemStack takeInput() {
		ItemStack result = input;
		input = ItemStack.EMPTY;
		turns = 0;
		markDirtyAndUpdate();
		return result;
	}

	/**
	 * 每圈只消耗一件原料, 其余原料留在磨内
	 */
	public boolean turn() {
		if (level == null || level.isClientSide() || input.isEmpty()) {
			return false;
		}
		MillingRecipe recipe = MillingRecipe.find(level, input);
		if (recipe == null) {
			return false;
		}
		int required = recipe.getTurns();
		if (turns + 1 >= required) {
			if (!dropProduct(level, worldPosition, recipe.getResult().copy())) {
				return false;
			}
			input.shrink(1);
			turns = 0;
		} else {
			turns++;
		}
		revolutions += 1.0D / required;
		markDirtyAndUpdate();
		return true;
	}

	/**
	 * 成品落在磨轴旁, 避免作为下一道原料自动吸回
	 */
	private boolean dropProduct(Level level, BlockPos pos, ItemStack stack) {
		ItemEntity product = new ItemEntity(level, pos.getX() + 0.3125D, pos.getY() + 0.8125D,
				pos.getZ() + 0.5D, stack, 0.0D, 0.0D, 0.0D);
		product.getPersistentData().putBoolean(PRODUCT, true);
		product.setDefaultPickUpDelay();
		return level.addFreshEntity(product);
	}

	/**
	 * 首次加载旧版石磨时分组返还未领取的成品
	 */
	private void releaseLegacyOutput(Level level, BlockPos pos) {
		while (legacyCount > 0) {
			int count = Math.min(legacyCount, legacyOutput.getMaxStackSize());
			if (!dropProduct(level, pos, legacyOutput.copyWithCount(count))) {
				return;
			}
			legacyCount -= count;
		}
		legacyOutput = ItemStack.EMPTY;
	}

	/**
	 * 拆除只掉落剩余原料及尚未迁移的旧成品
	 */
	public void dropContents(Level level, BlockPos pos) {
		if (!input.isEmpty()) {
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, input);
		}
		releaseLegacyOutput(level, pos);
	}

	/**
	 * 只读物品能力仅展示一个原料槽
	 */
	@Override
	public int getSlots() {
		return 1;
	}

	/**
	 * 返回当前库存快照
	 */
	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? input.copy() : ItemStack.EMPTY;
	}

	/**
	 * 外部设备不能替代盘面投料
	 */
	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		return stack;
	}

	/**
	 * 剩余原料仅由玩家潜行取回
	 */
	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		return ItemStack.EMPTY;
	}

	/**
	 * 原料槽的最大容量
	 */
	@Override
	public int getSlotLimit(int slot) {
		return CAPACITY;
	}

	/**
	 * 禁止通过物品能力写入
	 */
	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return false;
	}

	/**
	 * 空槽不写入物品数据, 避免编码空堆叠
	 */
	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.saveAdditional(tag, provider);
		if (!input.isEmpty()) {
			tag.put("input", input.save(provider));
		}
		if (!legacyOutput.isEmpty()) {
			tag.put("output", legacyOutput.save(provider));
			tag.putInt("output_count", legacyCount);
		}
		tag.putInt("turns", turns);
		tag.putDouble("revolutions", revolutions);
	}

	/**
	 * 载入时世界可能尚未绑定, 使用传入的注册表
	 */
	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.loadAdditional(tag, provider);
		input = ItemStack.parseOptional(provider, tag.getCompound("input"));
		legacyOutput = ItemStack.parseOptional(provider, tag.getCompound("output"));
		// 旧存档的自动研磨刻数不能作为手动次数
		turns = input.isEmpty() ? 0 : tag.getInt("turns");
		legacyCount = tag.contains("output_count") ? tag.getInt("output_count") : legacyOutput.getCount();
		revolutions = tag.getDouble("revolutions");
	}

	/**
	 * 区块首次同步与后续更新使用同一份库存格式
	 */
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
		return saveWithoutMetadata(provider);
	}

	/**
	 * 缺失的槽位会清空客户端对应物品
	 */
	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
		loadAdditional(tag, provider);
		startRotation = revolutions;
	}

	/**
	 * 接收投料, 进度和取料更新
	 */
	@Override
	public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
							 HolderLookup.Provider provider) {
		double current = rotationAt(0.0F);
		double previous = revolutions;
		loadAdditional(packet.getTag(), provider);
		if (previous != revolutions && level != null) {
			// 连续摇磨时及时追上目标角度, 不积压多圈动画
			rotationSpeed = Math.max(1.0D / TICKS_PER_REVOLUTION, (revolutions - current) / 10.0D);
			startRotation = current;
			startTick = level.getGameTime();
		}
	}
}