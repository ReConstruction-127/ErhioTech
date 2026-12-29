package cn.erhio.unlit_stellaris.common.block.wooden_trough;

import cn.erhio.unlit_stellaris.api.block.entity.BasicBlockEntity;
import cn.erhio.unlit_stellaris.api.block.entity.ITickableBlockEntity;
import cn.erhio.unlit_stellaris.api.item.tool.ThermalContainerItem;
import cn.erhio.unlit_stellaris.common.item.tool.CeramicPotItem;
import cn.erhio.unlit_stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.unlit_stellaris.common.register.StDataComponents;
import cn.erhio.unlit_stellaris.common.register.StFluids;
import cn.erhio.unlit_stellaris.event.StoneAgeEvent;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/**
 * 原料入槽时锁定本批产物, 完工后先取固体再排液
 */
public class WoodenTroughBlockEntity extends BasicBlockEntity implements ITickableBlockEntity<WoodenTroughBlockEntity> {
	private Fluid bath = Fluids.EMPTY;
	private Fluid nextBath = Fluids.EMPTY;
	private int amount;
	private int remaining;
	private ItemStack input = ItemStack.EMPTY;
	private ItemStack filter = ItemStack.EMPTY;
	private ItemStack result = ItemStack.EMPTY;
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
		ItemStack held = player.getItemInHand(hand);
		if (held.getItem() instanceof BucketItem) {
			ItemStack bucket = new ItemStack(fluid == Fluids.EMPTY ? Items.BUCKET : fluid.getBucket());
			player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, bucket));
			return;
		}
		ItemStack pot = held.copyWithCount(1);
		if (fluid == Fluids.EMPTY) {
			pot.remove(StDataComponents.FLUID);
		} else {
			pot.set(StDataComponents.FLUID, SimpleFluidContent.copyOf(new FluidStack(fluid, 1000)));
		}
		player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, pot));
	}

	/**
	 * 服务端一次只执行取物, 过滤, 转液或开工中的一项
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
				exchange(player, hand, held);
			} else if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && isContainer(player.getOffhandItem())) {
				exchange(player, InteractionHand.OFF_HAND, player.getOffhandItem());
			} else if (!held.isEmpty()) {
				start(player, hand, held);
			}
			updateSurface();
			markDirtyAndUpdate();
		}
		player.displayClientMessage(status(), true);
	}

	/**
     * 只识别木槽可处理的桶和陶罐
     */
	private static boolean isContainer(ItemStack stack) {
		return stack.getItem() instanceof CeramicPotItem || stack.is(Items.WATER_BUCKET)
				|| stack.is(Items.BUCKET) || isBathBucket(stack);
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
     * 桶与陶罐均按整桶取液, 废液只能送入渗坑
     */
	private void exchange(Player player, InteractionHand hand, ItemStack held) {
		FluidStack fluid = contents(held);
		if (fluid.isEmpty() && amount == 1000 && (!held.is(Items.BUCKET) || bath.getBucket() != Items.AIR)) {
			transfer(player, hand, bath);
			amount = 0;
			bath = Fluids.EMPTY;
		} else if (amount == 0 && fluid.getAmount() == 1000 && (fluid.getFluid() == Fluids.WATER
				|| fluid.getFluid() == StFluids.LYE.getSource() || fluid.getFluid() == StFluids.TANNIN.getSource())) {
			bath = fluid.getFluid();
			amount = 1000;
			transfer(player, hand, Fluids.EMPTY);
		}
	}

	/**
	 * 即时调釉消耗副手细灰, 浸取只在结束时用筛
	 */
	private void start(Player player, InteractionHand hand, ItemStack held) {
		ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
		for (ProcessingRecipe recipe : ProcessingRecipe.forAction(level, "trough")) {
			if (recipe.getBath() != bath || recipe.getAmount() > amount || !recipe.getIngredient().test(held)
					|| held.getCount() < recipe.getCount()) {
				continue;
			}
			ItemStack tool = recipe.getTool();
			if (recipe.getTime() == 0 && !tool.isEmpty()) {
				if (!other.is(tool.getItem()) || other.getCount() < tool.getCount()) {
					continue;
				}
				other.consume(tool.getCount(), player);
			} else {
				filter = tool.copy();
			}
			input = held.copyWithCount(recipe.getCount());
			held.consume(recipe.getCount(), player);
			remaining = recipe.getTime();
			result = recipe.getResult().copy();
			extra = recipe.getSecondary().copy();
			nextBath = recipe.getLiquid();
			if (nextBath == Fluids.EMPTY) {
				amount -= recipe.getAmount();
				if (amount > 0) {
					nextBath = bath;
				}
			}
			if (remaining == 0 && filter.isEmpty()) {
				finish();
			}
			return;
		}
	}

	/**
	 * 结束后不再返还原料
	 */
	private void finish() {
		bath = nextBath;
		nextBath = Fluids.EMPTY;
		filter = ItemStack.EMPTY;
		input = ItemStack.EMPTY;
		updateSurface();
	}

	/**
	 * 仅在液面或浴液种类发生变化时切换模型
	 */
	private void updateSurface() {
		int surface = (amount + 249) / 250;
		if (waste(bath)) {
			surface = 7;
		} else if (bath == StFluids.LYE.getSource()) {
			surface = 5;
		} else if (bath == StFluids.TANNIN.getSource()) {
			surface = 6;
		}
		BlockState state = getBlockState();
		if (state.getValue(WoodenTroughBlock.SURFACE) != surface) {
			level.setBlockAndUpdate(worldPosition, state.setValue(WoodenTroughBlock.SURFACE, surface));
		}
	}

	/**
	 * 每秒向客户端同步一次, 到期等待过滤或取物
	 */
	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state, WoodenTroughBlockEntity entity) {
		if (remaining <= 0) {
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
	 * 右击与 Jade 共用的槽内状态
	 */
	public Component status() {
		if (amount == 0 && result.isEmpty()) {
			return Component.translatable("trough.unlit_stellaris.empty");
		}
		MutableComponent line = Component.empty();
		if (amount > 0) {
			line.append(new FluidStack(bath, amount).getHoverName()).append(" " + amount + " mB ");
		}
		if (remaining > 0) {
			line.append(input.getHoverName()).append(" " + (remaining + 19) / 20 + " s");
		} else if (!input.isEmpty()) {
			line.append(Component.translatable("trough.unlit_stellaris.filter", filter.getHoverName()));
		} else if (!result.isEmpty()) {
			line.append(Component.translatable("trough.unlit_stellaris.take", result.getHoverName()));
		}
		return line;
	}

	/**
	 * 未完成时只返还原料, 完成后只掉成品和副产物
	 */
	public void dropContents(Level level, BlockPos pos) {
		if (!input.isEmpty()) {
			Block.popResource(level, pos, input);
		} else {
			Block.popResource(level, pos, result);
			Block.popResource(level, pos, extra);
		}
	}

	/**
	 * 保存浴液和未完成的整批工艺
	 */
	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
		super.saveAdditional(tag, provider);
		tag.putString("bath", BuiltInRegistries.FLUID.getKey(bath).toString());
		tag.putString("next", BuiltInRegistries.FLUID.getKey(nextBath).toString());
		tag.putInt("amount", amount);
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
		bath = BuiltInRegistries.FLUID.get(ResourceLocation.parse(tag.getString("bath")));
		nextBath = BuiltInRegistries.FLUID.get(ResourceLocation.parse(tag.getString("next")));
		amount = tag.getInt("amount");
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
	public void onDataPacket(Connection connection,
							 ClientboundBlockEntityDataPacket packet, HolderLookup.Provider provider) {
		loadAdditional(packet.getTag(), provider);
	}
}