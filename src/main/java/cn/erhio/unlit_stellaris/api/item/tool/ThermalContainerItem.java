package cn.erhio.unlit_stellaris.api.item.tool;

import cn.erhio.unlit_stellaris.api.client.lang.StTranKeys;
import cn.erhio.unlit_stellaris.api.client.tooltip.TooltipsContext;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.common.register.StDataComponents;
import cn.erhio.unlit_stellaris.common.register.StFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.*;

import java.util.Optional;

/**
 * 带最高可承受温度限制的流体容器
 *
 * <p>
 * 取放流体的流程与桶一致, 交互对象是温度超过上限的流体时直接拦截交互
 * </p>
 */
public abstract class ThermalContainerItem extends BasicItem {
	/**
	 * 容器容量, 与桶相同
	 */
	public static final int CAPACITY = FluidType.BUCKET_VOLUME;

	public ThermalContainerItem(Properties properties) {
		super(properties);
	}

	@Override
	public void addTooltips(TooltipsContext context) {
		context.add(Component.translatable(
				StTranKeys.TOOLTIP_MAX_TEMPERATURE,
				Component.literal(String.valueOf(getMaxTemperature(context.getStack())))
						.withStyle(ChatFormatting.GOLD)
		).withStyle(ChatFormatting.GRAY));
	}

	@Override
	public Component getName(ItemStack stack) {
		FluidStack fluid = getContainedFluid(stack);

		if (fluid.isEmpty()) {
			return super.getName(stack);
		}

		return super.getName(stack).copy()
				.append(" (")
				.append(fluid.getHoverName().copy().withStyle(ChatFormatting.GOLD))
				.append(")");
	}

	/**
	 * 容器最高可承受温度, 单位 K
	 * <p>
	 * 换算公式: <b>K = °C + 273.15</b>
	 *
	 * @param stack 容器物品
	 * @return 温度上限
	 */
	public abstract int getMaxTemperature(ItemStack stack);

	/**
	 * 判断流体温度是否超过容器上限
	 *
	 * @param stack 容器物品
	 * @param fluid 待判定的流体
	 * @return 超温时返回 {@code true}
	 */
	public boolean isOverTemperature(ItemStack stack, FluidStack fluid) {
		if (fluid.isEmpty()) {
			return false;
		}
		return fluid.getFluidType().getTemperature(fluid) > getMaxTemperature(stack);
	}

	/**
	 * 读取容器内的流体
	 *
	 * @param stack 容器物品
	 * @return 容器内流体, 空容器返回空流体
	 */
	public static FluidStack getContainedFluid(ItemStack stack) {
		return stack.getOrDefault(StDataComponents.FLUID, SimpleFluidContent.EMPTY).copy();
	}

	/**
	 * 按桶的流程取放流体, 超温时拦截交互
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		FluidStack contained = getContainedFluid(stack);
		ClipContext.Fluid fluidMode = contained.isEmpty() ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE;
		BlockHitResult result = getPlayerPOVHitResult(level, player, fluidMode);
		if (result.getType() == HitResult.Type.MISS) {
			return InteractionResultHolder.pass(stack);
		}
		if (result.getType() != HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(stack);
		}
		BlockPos pos = result.getBlockPos();
		Direction direction = result.getDirection();
		BlockPos placePos = pos.relative(direction);
		if (!level.mayInteract(player, pos) || !player.mayUseItemAt(placePos, direction, stack)) {
			return InteractionResultHolder.fail(stack);
		}
		if (contained.isEmpty()) {
			return pickupFluid(level, player, stack, pos);
		}
		// 没有世界方块的浴液只能转入设备
		if (StFluids.isBath(contained.getFluid())) {
			return InteractionResultHolder.fail(stack);
		}
		if (isOverTemperature(stack, contained)) {
			return tooHot(level, player, stack);
		}
		return pourFluid(level, player, stack, contained, pos, result);
	}

	/**
	 * 从命中的方块吸取流体装入容器
	 *
	 * @param level  世界
	 * @param player 玩家
	 * @param stack  容器物品
	 * @param pos    命中方块的位置
	 * @return 交互结果
	 */
	private InteractionResultHolder<ItemStack> pickupFluid(Level level, Player player, ItemStack stack, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof BucketPickup pickup)) {
			return InteractionResultHolder.fail(stack);
		}
		if (isOverTemperature(stack, getPickupFluid(state))) {
			return tooHot(level, player, stack);
		}
		ItemStack picked = pickup.pickupBlock(player, level, pos, state);
		if (picked.isEmpty()) {
			return InteractionResultHolder.fail(stack);
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		pickup.getPickupSound(state).ifPresent((sound) -> {
			player.playSound(sound, 1.0F, 1.0F);
		});
		level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
		ItemStack filled = fillContainer(stack, picked);
		ItemStack resultStack = ItemUtils.createFilledResult(stack, player, filled);
		if (!level.isClientSide) {
			CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer) player, picked);
		}
		return InteractionResultHolder.sidedSuccess(resultStack, level.isClientSide());
	}

	/**
	 * 取方块可被桶吸取的流体
	 *
	 * @param state 方块状态
	 * @return 可吸取的流体, 无流体时返回空流体
	 */
	private FluidStack getPickupFluid(BlockState state) {
		FluidState fluidState = state.getFluidState();
		if (!fluidState.isEmpty()) {
			return new FluidStack(fluidState.getType(), CAPACITY);
		}
		CauldronFluidContent content = CauldronFluidContent.getForBlock(state.getBlock());
		if (content != null) {
			return new FluidStack(content.fluid, CAPACITY);
		}
		return FluidStack.EMPTY;
	}

	/**
	 * 用吸取到的流体生成装满的容器
	 *
	 * @param stack  容器物品
	 * @param picked 桶吸取得到的填充物
	 * @return 装有流体的容器物品, 读取不到流体时原样返回
	 */
	private ItemStack fillContainer(ItemStack stack, ItemStack picked) {
		Optional<FluidStack> fluid = FluidUtil.getFluidContained(picked);
		if (fluid.isEmpty()) {
			return stack;
		}
		ItemStack filled = stack.copyWithCount(1);
		filled.set(StDataComponents.FLUID, SimpleFluidContent.copyOf(fluid.get()));
		return filled;
	}

	/**
	 * 将容器内的流体倒入世界
	 *
	 * @param level     世界
	 * @param player    玩家
	 * @param stack     容器物品
	 * @param contained 容器内的流体
	 * @param hitPos    命中方块的位置
	 * @param result    命中结果
	 * @return 交互结果
	 */
	private InteractionResultHolder<ItemStack> pourFluid(Level level, Player player, ItemStack stack, FluidStack contained, BlockPos hitPos, BlockHitResult result) {
		BlockState state = level.getBlockState(hitPos);
		BlockPos placePos = canBlockContainFluid(player, level, hitPos, state, contained) ? hitPos : hitPos.relative(result.getDirection());
		if (!emptyContents(player, level, placePos, result, contained)) {
			return InteractionResultHolder.fail(stack);
		}
		if (player instanceof ServerPlayer serverPlayer) {
			CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, placePos, stack);
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		ItemStack emptied = getEmptySuccessItem(stack, player);
		ItemStack resultStack = ItemUtils.createFilledResult(stack, player, emptied);
		return InteractionResultHolder.sidedSuccess(resultStack, level.isClientSide());
	}

	/**
	 * 将流体倒入世界, 流程同桶
	 *
	 * @param player    玩家
	 * @param level     世界
	 * @param pos       目标位置
	 * @param result    命中结果, 可为空
	 * @param contained 倒入的流体
	 * @return 成功倒入时返回 {@code true}
	 */
	private boolean emptyContents(Player player, Level level, BlockPos pos, BlockHitResult result, FluidStack contained) {
		if (!(contained.getFluid() instanceof FlowingFluid flowingFluid)) {
			return false;
		}
		Fluid fluid = flowingFluid;
		BlockState state = level.getBlockState(pos);
		Block block = state.getBlock();
		boolean canReplace = state.canBeReplaced(fluid);
		boolean placeable = state.isAir() || canReplace || (block instanceof LiquidBlockContainer container && container.canPlaceLiquid(player, level, pos, state, fluid));
		if (!placeable) {
			return result != null && emptyContents(player, level, result.getBlockPos().relative(result.getDirection()), null, contained);
		}
		if (fluid.getFluidType().isVaporizedOnPlacement(level, pos, contained)) {
			fluid.getFluidType().onVaporize(player, level, pos, contained);
			return true;
		}
		if (level.dimensionType().ultraWarm() && fluid.is(FluidTags.WATER)) {
			level.playSound(player, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
			for (int i = 0; i < 8; i++) {
				level.addParticle(ParticleTypes.LARGE_SMOKE, pos.getX() + Math.random(), pos.getY() + Math.random(), pos.getZ() + Math.random(), 0.0, 0.0, 0.0);
			}
			return true;
		}
		if (block instanceof LiquidBlockContainer container && container.canPlaceLiquid(player, level, pos, state, fluid)) {
			container.placeLiquid(level, pos, state, flowingFluid.getSource(false));
			playEmptySound(player, level, pos, fluid);
			return true;
		}
		if (!level.isClientSide && canReplace && !state.liquid()) {
			level.destroyBlock(pos, true);
		}
		if (!level.setBlock(pos, fluid.defaultFluidState().createLegacyBlock(), 11) && !state.getFluidState().isSource()) {
			return false;
		}
		playEmptySound(player, level, pos, fluid);
		return true;
	}

	/**
	 * 播放倒出流体的音效
	 *
	 * @param player 玩家
	 * @param level  世界
	 * @param pos    倒出位置
	 * @param fluid  倒出的流体
	 */
	private void playEmptySound(Player player, LevelAccessor level, BlockPos pos, Fluid fluid) {
		SoundEvent sound = fluid.getFluidType().getSound(player, level, pos, SoundActions.BUCKET_EMPTY);
		if (sound == null) {
			sound = fluid.is(FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
		}
		level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
	}

	/**
	 * 判断命中的方块能否直接盛接流体
	 *
	 * @param player    玩家
	 * @param level     世界
	 * @param pos       命中方块的位置
	 * @param state     命中方块的状态
	 * @param contained 容器内的流体
	 * @return 方块可直接容纳该流体时返回 {@code true}
	 */
	private boolean canBlockContainFluid(Player player, Level level, BlockPos pos, BlockState state, FluidStack contained) {
		return state.getBlock() instanceof LiquidBlockContainer container && container.canPlaceLiquid(player, level, pos, state, contained.getFluid());
	}

	/**
	 * 取倒出流体后应返回的容器物品
	 *
	 * @param stack  容器物品
	 * @param player 玩家
	 * @return 创造模式下原样返回, 否则返回清空流体的容器
	 */
	private ItemStack getEmptySuccessItem(ItemStack stack, Player player) {
		if (player.hasInfiniteMaterials()) {
			return stack;
		}
		ItemStack emptied = stack.copyWithCount(1);
		emptied.remove(StDataComponents.FLUID);
		return emptied;
	}

	/**
	 * 提示流体温度过高并拦截交互
	 *
	 * @param level  世界
	 * @param player 玩家
	 * @param stack  容器物品
	 * @return 交互失败结果
	 */
	private InteractionResultHolder<ItemStack> tooHot(Level level, Player player, ItemStack stack) {
		if (!level.isClientSide) {
			player.displayClientMessage(Component.translatable(StTranKeys.MESSAGE_TOO_HOT), true);
		}
		return InteractionResultHolder.fail(stack);
	}
}