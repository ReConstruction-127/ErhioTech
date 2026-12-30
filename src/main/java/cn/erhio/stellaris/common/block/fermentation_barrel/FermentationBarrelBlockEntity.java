package cn.erhio.stellaris.common.block.fermentation_barrel;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.block.entity.BasicBlockEntity;
import cn.erhio.stellaris.api.block.entity.ITickableBlockEntity;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlockEntity;
import cn.erhio.stellaris.common.recipe.barrel.BarrelRecipe;
import cn.erhio.stellaris.common.register.StRecipeTypes;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.List;

/**
 * 发酵桶实体
 */
@Getter
public class FermentationBarrelBlockEntity extends BasicBlockEntity implements ITickableBlockEntity<FermentationBarrelBlockEntity> {
	private static final String EJECTED = StApis.loadResource("barrel_product").toString();
	private ItemStack legacyStarter = ItemStack.EMPTY;
	private ItemStack input = ItemStack.EMPTY;
	private ItemStack result = ItemStack.EMPTY;
	private ItemStack spoiled = ItemStack.EMPTY;
	private int remaining;
	private boolean active;
	private boolean sealed;
	private boolean started;
	@Getter(lombok.AccessLevel.NONE)
	private final FluidTank tank = new FluidTank(BarrelRecipe.CAPACITY, this::accepts) {
		/** 锁定批次期间禁止抽液 */
		@Override
		public FluidStack drain(int amount, FluidAction action) {
			if (busy()) {
				return FluidStack.EMPTY;
			}
			return super.drain(amount, action);
		}

		/** 自动化换液后同步液面 */
		@Override
		protected void onContentsChanged() {
			markDirtyAndUpdate();
		}
	};
	private FluidStack nextBath = FluidStack.EMPTY;

	/**
	 * 初始化木桶
	 */
	public FermentationBarrelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	/**
	 * 开盖收料,浸泡自动计时,发酵合盖计时
	 */
	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state, FermentationBarrelBlockEntity entity) {
		boolean open = state.getValue(FermentationBarrelBlock.OPEN);
		if (!legacyStarter.isEmpty()) {
			eject(legacyStarter);
			legacyStarter = ItemStack.EMPTY;
			markDirtyAndUpdate();
		}
		if (!active && (level.getGameTime() + pos.asLong()) % 4 == 0) {
			if (open) {
				collect(level, pos);
			}
			if (!active && input.isEmpty() && !tank.isEmpty()) {
				for (RecipeHolder<BarrelRecipe> holder : recipes()) {
					BarrelRecipe recipe = holder.value();
					if (recipe.getIngredient().isEmpty() && recipe.acceptsFluid(bath()) && (!open || !recipe.isSealed())) {
						start(recipe);
						break;
					}
				}
			}
		}
		if (!active || remaining <= 0 || sealed && open) {
			return;
		}
		remaining--;
		if (remaining == 0) {
			finish(open);
		} else if (remaining % 20 == 0) {
			markDirtyAndUpdate();
		} else {
			setChanged();
		}
	}

	/**
	 * 仅收取本批用量
	 */
	private void collect(Level level, BlockPos pos) {
		AABB mouth = new AABB(0.18D, 0.87D, 0.18D, 0.82D, 1.08D, 0.82D).move(pos);
		for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, mouth)) {
			if (!entity.isAlive() || entity.getPersistentData().getBoolean(EJECTED)) {
				continue;
			}
			ItemStack stack = entity.getItem();
			int taken = insert(stack);
			if (taken <= 0) {
				continue;
			}
			if (taken == stack.getCount()) {
				entity.discard();
			} else {
				entity.setItem(stack.copyWithCount(stack.getCount() - taken));
			}
			markDirtyAndUpdate();
			if (active) {
				return;
			}
		}
	}

	/**
	 * 查询木桶独立配方
	 */
	private List<RecipeHolder<BarrelRecipe>> recipes() {
		return level.getRecipeManager().getAllRecipesFor(StRecipeTypes.BARREL.getRecipeType());
	}

	/**
	 * 按桶内液体匹配同种原料
	 */
	private int insert(ItemStack stack) {
		if (!input.isEmpty() && !ItemStack.isSameItemSameComponents(input, stack)) {
			return 0;
		}
		for (RecipeHolder<BarrelRecipe> holder : recipes()) {
			BarrelRecipe recipe = holder.value();
			if (recipe.getIngredient().isEmpty() || !recipe.acceptsFluid(bath())) {
				continue;
			}
			SizedIngredient target = recipe.getIngredient().get();
			int limit = Math.min(recipe.inputLimit(bath()), stack.getMaxStackSize());
			if (!target.ingredient().test(stack) || target.count() > limit || input.getCount() >= limit) {
				continue;
			}
			int taken = Math.min(stack.getCount(), limit - input.getCount());
			input = input.isEmpty() ? stack.copyWithCount(taken) : input.copyWithCount(input.getCount() + taken);
			if (recipe.getMaxBatch() == 1 && input.getCount() >= target.count()) {
				start(recipe);
			}
			return taken;
		}
		return 0;
	}

	/**
	 * 首次合盖时按实际收料数量锁定整批
	 */
	private boolean startBatch() {
		for (RecipeHolder<BarrelRecipe> holder : recipes()) {
			BarrelRecipe recipe = holder.value();
			if (recipe.getMaxBatch() > 1 && recipe.acceptsFluid(bath())
					&& recipe.getIngredient().orElseThrow().test(input) && input.getCount() <= recipe.inputLimit(bath())) {
				start(recipe);
				return true;
			}
		}
		return false;
	}

	/**
	 * 锁定本批产物与余液
	 */
	private void start(BarrelRecipe recipe) {
		active = true;
		sealed = recipe.isSealed();
		started = sealed && !getBlockState().getValue(FermentationBarrelBlock.OPEN);
		remaining = recipe.getTime();
		int portions = recipe.getMaxBatch() > 1 ? input.getCount() : 1;
		result = recipe.getResult().copyWithCount(recipe.getResult().getCount() * portions);
		spoiled = recipe.getSpoiled().copy();
		nextBath = recipe.remainingFluid(bath(), portions);
		markDirtyAndUpdate();
	}

	/**
	 * 完工时一次结算液体与物品
	 */
	private void finish(boolean open) {
		tank.setFluid(nextBath);
		nextBath = FluidStack.EMPTY;
		input = ItemStack.EMPTY;
		remaining = 0;
		spoiled = ItemStack.EMPTY;
		if (open || result.isEmpty()) {
			eject(result);
			clearBatch();
		} else {
			markDirtyAndUpdate();
		}
	}

	/**
	 * 有原料或待取成品时锁定液体
	 */
	private boolean busy() {
		return active || !input.isEmpty();
	}

	/**
	 * 按木桶配方过滤注液
	 */
	private boolean accepts(FluidStack stack) {
		if (level == null || stack.isEmpty() || busy()) {
			return false;
		}
		for (RecipeHolder<BarrelRecipe> holder : recipes()) {
			if (holder.value().getFluidInput().isPresent()
					&& holder.value().getFluidInput().get().ingredient().test(stack)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 获取当前桶液
	 */
	public FluidStack bath() {
		return tank.getFluid();
	}

	/**
	 * 提供受批次保护的流体能力
	 */
	public IFluidHandler getFluidHandler() {
		return tank;
	}

	/**
	 * 开盖空闲时使用容器整桶换液
	 */
	public void exchange(Player player, InteractionHand hand) {
		if (!busy() && getBlockState().getValue(FermentationBarrelBlock.OPEN)) {
			WoodenTroughBlockEntity.exchange(player, hand, player.getItemInHand(hand), tank);
			markDirtyAndUpdate();
		}
	}

	/**
	 * 合盖开始发酵,开盖结算或暂停
	 */
	public boolean toggle(boolean open, Player player) {
		if (!open) {
			release(false);
			return true;
		}
		if (!active) {
			collect(level, worldPosition);
			if (!active && !input.isEmpty() && !startBatch()) {
				return false;
			}
		}
		if (active && sealed) {
			started = true;
			if (!spoiled.isEmpty()) {
				player.displayClientMessage(Component.translatable(StTranKeys.FERMENT_WARNING), true);
			}
			markDirtyAndUpdate();
		}
		return true;
	}

	/**
	 * 开盖撤料并保留未消耗的液体
	 */
	public void withdraw(Player player) {
		if (!input.isEmpty()) {
			player.getInventory().placeItemBackInInventory(input.copy());
			clearBatch();
		}
	}

	/**
	 * 拆桶和开盖共用变质判定
	 */
	public void release(boolean broken) {
		if (broken) {
			eject(legacyStarter);
		}
		if (active && remaining == 0) {
			eject(result);
		} else if (started && !spoiled.isEmpty()) {
			eject(spoiled);
		} else if (broken) {
			eject(input);
		} else {
			return;
		}
		clearBatch();
	}

	/**
	 * 标记出料以避免立即回收
	 */
	private void eject(ItemStack stack) {
		if (stack.isEmpty() || level == null) {
			return;
		}
		ItemEntity entity = new ItemEntity(level, worldPosition.getX() + 0.5D, worldPosition.getY() + 1.05D,
				worldPosition.getZ() + 0.5D, stack.copy(), 0.0D, 0.15D, 0.0D);
		entity.getPersistentData().putBoolean(EJECTED, true);
		entity.setDefaultPickUpDelay();
		level.addFreshEntity(entity);
	}

	/**
	 * 重置批次并保留桶液
	 */
	private void clearBatch() {
		input = ItemStack.EMPTY;
		result = ItemStack.EMPTY;
		spoiled = ItemStack.EMPTY;
		remaining = 0;
		active = false;
		sealed = false;
		started = false;
		nextBath = FluidStack.EMPTY;
		markDirtyAndUpdate();
	}

	/**
	 * 保存原料与结算快照
	 */
	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.saveAdditional(tag, provider);
		if (!legacyStarter.isEmpty()) {
			tag.put("starter", legacyStarter.saveOptional(provider));
		}
		tag.put("input", input.saveOptional(provider));
		tag.put("result", result.saveOptional(provider));
		tag.put("spoiled", spoiled.saveOptional(provider));
		tag.putInt("remaining", remaining);
		tag.put("bathStack", tank.getFluid().saveOptional(provider));
		tag.put("nextBath", nextBath.saveOptional(provider));
		tag.putBoolean("active", active);
		tag.putBoolean("sealed", sealed);
		tag.putBoolean("started", started);
	}

	/**
	 * 读回进度并兼容旧酵种
	 */
	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.loadAdditional(tag, provider);
		legacyStarter = ItemStack.parseOptional(provider, tag.getCompound("starter"));
		input = ItemStack.parseOptional(provider, tag.getCompound("input"));
		result = ItemStack.parseOptional(provider, tag.getCompound("result"));
		spoiled = ItemStack.parseOptional(provider, tag.getCompound("spoiled"));
		remaining = tag.getInt("remaining");
		tank.setFluid(FluidStack.parseOptional(provider, tag.getCompound("bathStack")));
		nextBath = FluidStack.parseOptional(provider, tag.getCompound("nextBath"));
		active = tag.contains("active") ? tag.getBoolean("active") : !result.isEmpty();
		sealed = tag.contains("active") ? tag.getBoolean("sealed") : active && !tag.getBoolean("soaking");
		started = tag.contains("started") ? tag.getBoolean("started") : sealed;
	}

	/**
	 * 同步区块初始数据
	 */
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
		return saveWithoutMetadata(provider);
	}

	/**
	 * 读取客户端快照
	 */
	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
		loadAdditional(tag, provider);
	}

	/**
	 * 同步剩余时间和液面
	 */
	@Override
	public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider provider) {
		handleUpdateTag(packet.getTag(), provider);
	}
}