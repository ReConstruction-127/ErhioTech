package cn.erhio.stellaris.common.block.wooden_trough;

import cn.erhio.stellaris.api.block.entity.BasicBlockEntity;
import cn.erhio.stellaris.api.block.entity.ITickableBlockEntity;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.api.item.tool.ThermalContainerItem;
import cn.erhio.stellaris.common.block.wooden_trough.capability.WoodenTroughFluidHandler;
import cn.erhio.stellaris.common.item.tool.CeramicPotItem;
import cn.erhio.stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.stellaris.common.register.StDataComponents;
import cn.erhio.stellaris.common.register.StFluids;
import cn.erhio.stellaris.event.StoneAgeEvent;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 原料入槽时锁定本批产物, 完工后先取固体再排液
 */
public class WoodenTroughBlockEntity extends BasicBlockEntity implements ITickableBlockEntity<WoodenTroughBlockEntity> {
	/**
	 * 槽内浴液上限
	 */
	public static final int CAPACITY = 1000;

	private final FluidTank tank = new FluidTank(CAPACITY, (stack) -> {
		return accepts(stack);
	});

	@Getter
	private final IFluidHandler fluidHandler = new WoodenTroughFluidHandler(this);

	private Fluid nextBath = Fluids.EMPTY;
	@Getter
	private int remaining;
	@Getter
	private ItemStack input = ItemStack.EMPTY;
	@Getter
	private ItemStack filter = ItemStack.EMPTY;
	@Getter
	private ItemStack result = ItemStack.EMPTY;
	@Getter
	private ItemStack extra = ItemStack.EMPTY;

	/**
	 * 由注册的木槽方块创建
	 */
	public WoodenTroughBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	/**
	 * 仅允许三种制革废液排入砂砾
	 */
	public static boolean waste(Fluid fluid) {
		return fluid == StFluids.SPENT_LYE.getSource() || fluid == StFluids.SPENT_TANNIN.getSource()
				|| fluid == StFluids.DIRTY_WATER.getSource();
	}

	/**
	 * 整桶转移, 堆叠的其余容器保持原状
	 */
	public static void transfer(Player player, InteractionHand hand, Fluid fluid) {
		transfer(player, hand, fluid == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(fluid, CAPACITY));
	}

	/**
	 * 陶罐转移时保留流体组件
	 */
	private static void transfer(Player player, InteractionHand hand, FluidStack fluid) {
		ItemStack held = player.getItemInHand(hand);
		if (held.getItem() instanceof BucketItem) {
			ItemStack bucket = new ItemStack(fluid.isEmpty() ? Items.BUCKET : fluid.getFluid().getBucket());
			player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, bucket));
			return;
		}
		ItemStack pot = held.copyWithCount(1);
		if (fluid.isEmpty()) {
			pot.remove(StDataComponents.FLUID);
		} else {
			pot.set(StDataComponents.FLUID, SimpleFluidContent.copyOf(fluid));
		}
		player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, pot));
	}

	/**
	 * 服务端一次只执行取物, 过滤或转液中的一项
	 */
	public void interact(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (remaining == 0) {
			if (!input.isEmpty()) {
				if (held.is(filter.getItem())) {
					held.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
					finish();
				}
			} else if (!result.isEmpty()) {
				if (held.isEmpty()) {
					StoneAgeEvent.give(player, result.copy());
					if (!extra.isEmpty()) {
						StoneAgeEvent.give(player, extra.copy());
					}
					result = ItemStack.EMPTY;
					extra = ItemStack.EMPTY;
				}
			} else if (isContainer(held)) {
				exchange(player, hand, held, tank);
			} else if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && isContainer(player.getOffhandItem())) {
				exchange(player, InteractionHand.OFF_HAND, player.getOffhandItem(), tank);
			}
			markDirtyAndUpdate();
		}
		player.displayClientMessage(getStatus(), true);
	}

	/**
	 * 只识别木槽可处理的桶和陶罐
	 */
	public static boolean isContainer(ItemStack stack) {
		return stack.getItem() instanceof CeramicPotItem || stack.is(Items.BUCKET)
				|| (stack.getItem() instanceof BucketItem bucket && stack.is(bucket.content.getBucket()));
	}

	/**
	 * 排除鱼桶等含有其他内容的原版容器
	 */
	public static boolean isBathBucket(ItemStack stack) {
		return stack.getItem() instanceof BucketItem bucket && StFluids.isBath(bucket.content)
				&& stack.is(bucket.content.getBucket());
	}

	/**
	 * 桶由物品绑定流体, 陶罐从数据组件读取
	 */
	public static FluidStack contents(ItemStack stack) {
		if (stack.getItem() instanceof BucketItem bucket) {
			return stack.is(Items.BUCKET) ? FluidStack.EMPTY : new FluidStack(bucket.content, 1000);
		}
		return ThermalContainerItem.getContainedFluid(stack);
	}

	/**
	 * 按当前木槽配方判断能否注液
	 */
	public boolean accepts(FluidStack stack) {
		if (level == null || stack.isEmpty()) {
			return false;
		}
		for (ProcessingRecipe recipe : ProcessingRecipe.forAction(level, "trough")) {
			if (recipe.getBath().test(stack)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 工艺进行中不允许外部改动浴液
	 */
	private boolean busy() {
		return remaining > 0 || !input.isEmpty() || !result.isEmpty() || !extra.isEmpty();
	}

	/**
	 * 槽内浴液, 渲染与状态提示共用
	 */
	public FluidStack bath() {
		return tank.getFluid();
	}

	/**
	 * 灌入浴液, 工艺进行中拒绝改动
	 *
	 * @param resource 待灌入的流体
	 * @param execute  为 false 时仅试算灌入量
	 * @return 实际灌入的流体量
	 */
	public int insert(FluidStack resource, boolean execute) {
		if (busy()) {
			return 0;
		}
		int filled = tank.fill(resource, execute ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE);
		if (execute && filled > 0) {
			markDirtyAndUpdate();
		}
		return filled;
	}

	/**
	 * 按指定流体放出浴液
	 *
	 * @param resource 请求放出的流体
	 * @param execute  为 false 时仅试算放出量
	 * @return 实际放出的流体
	 */
	public FluidStack extract(FluidStack resource, boolean execute) {
		if (busy()) {
			return FluidStack.EMPTY;
		}
		FluidStack drained = tank.drain(resource, execute ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE);
		if (execute && !drained.isEmpty()) {
			clearEmpty();
			markDirtyAndUpdate();
		}
		return drained;
	}

	/**
	 * 放出槽内任意浴液
	 *
	 * @param maxDrain 请求放出的上限
	 * @param execute  为 false 时仅试算放出量
	 * @return 实际放出的流体
	 */
	public FluidStack extract(int maxDrain, boolean execute) {
		if (busy()) {
			return FluidStack.EMPTY;
		}
		FluidStack drained = tank.drain(maxDrain, execute ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE);
		if (execute && !drained.isEmpty()) {
			clearEmpty();
			markDirtyAndUpdate();
		}
		return drained;
	}

	/**
	 * 放空后不留空堆叠
	 */
	private void clearEmpty() {
		if (tank.getFluidAmount() <= 0) {
			tank.setFluid(FluidStack.EMPTY);
		}
	}

	/**
	 * 桶与陶罐均按整桶取液, 废液只能送入渗坑
	 */
	public static void exchange(Player player, InteractionHand hand, ItemStack held, FluidTank tank) {
		FluidStack fluid = contents(held);
		FluidStack bath = tank.getFluid();
		if (fluid.isEmpty() && bath.getAmount() == CAPACITY) {
			if (held.is(Items.BUCKET) && (bath.getFluid().getBucket() == Items.AIR || !bath.getComponentsPatch().isEmpty())) {
				return;
			}
			transfer(player, hand, bath);
			tank.setFluid(FluidStack.EMPTY);
		} else if (bath.isEmpty() && fluid.getAmount() == CAPACITY && tank.isFluidValid(fluid)) {
			tank.setFluid(fluid.copy());
			transfer(player, hand, FluidStack.EMPTY);
		}
	}

	/**
	 * 只检查槽壁内的掉落物, 优先匹配材料齐全的双料配方
	 */
	private void collect(Level level, BlockPos pos) {
		AABB inside = new AABB(0.125D, 0.125D, 0.125D, 0.875D, 0.75D, 0.875D).move(pos);
		List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, inside, (item) -> {
			return item.isAlive() && inside.contains(item.position());
		});
		if (drops.isEmpty()) {
			return;
		}
		List<ProcessingRecipe> recipes = ProcessingRecipe.forAction(level, "trough");
		recipes.sort((first, second) -> {
			return Boolean.compare(needsMaterial(second), needsMaterial(first));
		});
		for (ProcessingRecipe recipe : recipes) {
			if (recipe.getAmount() > tank.getFluidAmount() || !recipe.getBath().test(tank.getFluid())) {
				continue;
			}
			for (ItemEntity drop : drops) {
				ItemStack stack = drop.getItem();
				if (recipe.getIngredient().test(stack) && start(recipe, drops, stack)) {
					markDirtyAndUpdate();
					return;
				}
			}
		}
	}

	/**
	 * 即时配方消耗辅料, 计时配方完成后才使用过滤工具
	 */
	private static boolean needsMaterial(ProcessingRecipe recipe) {
		return recipe.getTime() == 0 && !recipe.getTool().isEmpty();
	}

	/**
	 * 合计多份掉落物, 材料不足时不扣除任何物品
	 */
	private static boolean reserve(List<ItemEntity> drops, Map<ItemEntity, Integer> taken, ItemStack sample, int count) {
		for (ItemEntity drop : drops) {
			ItemStack stack = drop.getItem();
			if (!ItemStack.isSameItemSameComponents(stack, sample)) {
				continue;
			}
			int used = taken.getOrDefault(drop, 0);
			int amount = Math.min(count, stack.getCount() - used);
			taken.put(drop, used + amount);
			count -= amount;
			if (count == 0) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 扣除一批原料并锁定配方产物
	 */
	private boolean start(ProcessingRecipe recipe, List<ItemEntity> drops, ItemStack stack) {
		Map<ItemEntity, Integer> taken = new LinkedHashMap<>();
		if (!reserve(drops, taken, stack, recipe.getCount())) {
			return false;
		}
		ItemStack tool = recipe.getTool();
		if (needsMaterial(recipe) && !reserve(drops, taken, tool, tool.getCount())) {
			return false;
		}
		input = stack.copyWithCount(recipe.getCount());
		filter = needsMaterial(recipe) ? ItemStack.EMPTY : tool.copy();
		for (Map.Entry<ItemEntity, Integer> entry : taken.entrySet()) {
			ItemEntity drop = entry.getKey();
			ItemStack original = drop.getItem();
			int left = original.getCount() - entry.getValue();
			if (left == 0) {
				drop.discard();
			} else {
				drop.setItem(original.copyWithCount(left));
			}
		}
		remaining = recipe.getTime();
		result = recipe.getResult().copy();
		extra = recipe.getSecondary().copy();
		nextBath = recipe.getLiquid();
		if (nextBath == Fluids.EMPTY) {
			tank.drain(recipe.getAmount(), IFluidHandler.FluidAction.EXECUTE);
			clearEmpty();
			if (!tank.isEmpty()) {
				nextBath = tank.getFluid().getFluid();
			}
		}
		if (remaining == 0 && filter.isEmpty()) {
			finish();
		}
		return true;
	}

	/**
	 * 结束后不再返还原料
	 */
	private void finish() {
		if (nextBath == Fluids.EMPTY) {
			tank.setFluid(FluidStack.EMPTY);
		} else if (nextBath != tank.getFluid().getFluid()) {
			tank.setFluid(new FluidStack(nextBath, tank.getFluidAmount()));
		}
		nextBath = Fluids.EMPTY;
		filter = ItemStack.EMPTY;
		input = ItemStack.EMPTY;
	}

	/**
	 * 每秒向客户端同步一次, 到期等待过滤或取物
	 */
	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state, WoodenTroughBlockEntity entity) {
		if (remaining <= 0) {
			if (!busy() && !tank.isEmpty() && level.getGameTime() % 4 == 0) {
				collect(level, pos);
			}
			return;
		}
		remaining--;
		if (remaining == 0 && filter.isEmpty()) {
			finish();
		}
		if (remaining % 20 == 0) {
			markDirtyAndUpdate();
		} else {
			setChanged();
		}
	}

	/**
	 * 右击时显示槽内状态
	 */
	public Component getStatus() {
		FluidStack fluid = tank.getFluid();
		if (fluid.isEmpty() && result.isEmpty()) {
			return Component.translatable(StTranKeys.TROUGH_EMPTY);
		}
		MutableComponent line = Component.empty();
		if (remaining > 0) {
			line.append(input.getHoverName()).append(" " + (remaining + 19) / 20 + " s");
		} else if (!input.isEmpty()) {
			line.append(Component.translatable(StTranKeys.TROUGH_FILTER, filter.getHoverName()));
		} else if (!result.isEmpty()) {
			line.append(Component.translatable(StTranKeys.TROUGH_TAKE, result.getHoverName()));
		}
		return line;
	}

	/**
	 * 未完成时只返还原料, 完成后只掉成品和副产物
	 */
	public void dropContents(Level level, BlockPos pos) {
		if (input.isEmpty()) {
			Block.popResource(level, pos, result);
			Block.popResource(level, pos, extra);
		} else {
			Block.popResource(level, pos, input);
		}
	}

	/**
	 * 保存浴液和未完成的整批工艺
	 */
	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.saveAdditional(tag, provider);
		tag.put("bathStack", tank.getFluid().saveOptional(provider));
		tag.putString("next", BuiltInRegistries.FLUID.getKey(nextBath).toString());
		tag.putInt("remaining", remaining);
		tag.put("input", input.saveOptional(provider));
		tag.put("filter", filter.saveOptional(provider));
		tag.put("result", result.saveOptional(provider));
		tag.put("extra", extra.saveOptional(provider));
	}

	/**
	 * 读回已扣料的批次, 不重新匹配配方
	 */
	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.loadAdditional(tag, provider);
		if (tag.contains("bathStack")) {
			tank.setFluid(FluidStack.parseOptional(provider, tag.getCompound("bathStack")));
		} else {
			Fluid fluid = BuiltInRegistries.FLUID.get(ResourceLocation.parse(tag.getString("bath")));
			int amount = tag.getInt("amount");
			tank.setFluid(amount <= 0 || fluid == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(fluid, Math.min(amount, CAPACITY)));
		}
		nextBath = BuiltInRegistries.FLUID.get(ResourceLocation.parse(tag.getString("next")));
		remaining = tag.getInt("remaining");
		input = ItemStack.parseOptional(provider, tag.getCompound("input"));
		filter = ItemStack.parseOptional(provider, tag.getCompound("filter"));
		result = ItemStack.parseOptional(provider, tag.getCompound("result"));
		extra = ItemStack.parseOptional(provider, tag.getCompound("extra"));
	}

	/**
	 * 区块同步共用存档格式
	 */
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
		return saveWithoutMetadata(provider);
	}

	/**
	 * 客户端只读取状态
	 */
	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
		loadAdditional(tag, provider);
	}

	/**
	 * 接收剩余时间与液量变化
	 */
	@Override
	public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider provider) {
		loadAdditional(packet.getTag(), provider);
	}
}