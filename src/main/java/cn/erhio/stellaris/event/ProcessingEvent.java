package cn.erhio.stellaris.event;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.api.item.tool.ThermalContainerItem;
import cn.erhio.stellaris.common.block.fermentation_barrel.FermentationBarrelBlockEntity;
import cn.erhio.stellaris.common.block.wooden_trough.SoakPitBlock;
import cn.erhio.stellaris.common.block.wooden_trough.WoodenTroughBlockEntity;
import cn.erhio.stellaris.common.item.tool.CeramicPotItem;
import cn.erhio.stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.stellaris.common.register.StDataComponents;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.stellaris.tags.StBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 在原有右击分发中优先处理木槽, 排液, 营火煮灰和石面加工
 */
public class ProcessingEvent {
	private static final String BOIL = "unlit_stellaris:boil";
	private static final String CRUSH = "unlit_stellaris:crush";

	/**
	 * 返回是否需要拦截原版方块与物品操作
	 */
	public static boolean interact(PlayerInteractEvent.RightClickBlock event) {
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		Player player = event.getEntity();
		ItemStack stack = event.getItemStack();
		BlockState state = level.getBlockState(pos);
		if (!level.mayInteract(player, pos)) {
			return false;
		}
		if (level.getBlockEntity(pos) instanceof FermentationBarrelBlockEntity barrel && WoodenTroughBlockEntity.isContainer(stack)) {
			if (!level.isClientSide()) {
				barrel.exchange(player, event.getHand());
			}
			return true;
		}
		if (level.getBlockEntity(pos) instanceof WoodenTroughBlockEntity trough) {
			if (!level.isClientSide()) {
				trough.interact(player, event.getHand());
			}
			return true;
		}
		if (stack.isEmpty() && !player.isShiftKeyDown() && state.is(Blocks.CAMPFIRE)
				&& level.getBlockEntity(pos) instanceof CampfireBlockEntity fire && seconds(fire) > 0) {
			if (!level.isClientSide()) {
				player.displayClientMessage(Component.translatable(StTranKeys.TROUGH_BOIL, seconds(fire)), true);
			}
			return true;
		}
		if (stack.getItem() instanceof CeramicPotItem || WoodenTroughBlockEntity.isBathBucket(stack)) {
			FluidStack fluid = WoodenTroughBlockEntity.contents(stack);
			if ((state.is(Blocks.GRAVEL) || state.getBlock() instanceof SoakPitBlock)
					&& fluid.getAmount() == 1000 && WoodenTroughBlockEntity.waste(fluid.getFluid())) {
				if (!level.isClientSide()) {
					drain(event, state);
				}
				return true;
			}
			if (state.is(Blocks.CAMPFIRE) && state.getValue(CampfireBlock.LIT)
					&& level.getBlockEntity(pos) instanceof CampfireBlockEntity fire) {
				for (ProcessingRecipe recipe : ProcessingRecipe.forAction(level, "boil")) {
					if (!recipe.getIngredient().test(stack) || recipe.getAmount() != fluid.getAmount() || !recipe.getBath().test(fluid)) {
						continue;
					}
					if (!level.isClientSide()) {
						boil(player, stack, fire, recipe);
					}
					return true;
				}
			}
		}
		if (event.getHand() == InteractionHand.MAIN_HAND && !player.isShiftKeyDown()
				&& state.is(StBlockTags.KNAPPING_SURFACES) && !stack.isEmpty()) {
			return workStone(player, level, pos);
		}
		return false;
	}

	/**
	 * 每桶占用一个渗坑容量, 满坑不扣罐内废液
	 */
	private static void drain(PlayerInteractEvent.RightClickBlock event, BlockState state) {
		int load = state.is(Blocks.GRAVEL) ? 0 : state.getValue(SoakPitBlock.LOAD);
		Player player = event.getEntity();
		if (load < 4 && event.getLevel().setBlockAndUpdate(event.getPos(),
				FunctionalBlocks.SOAK_PIT.getDefaultState().setValue(SoakPitBlock.LOAD, load + 1))) {
			WoodenTroughBlockEntity.transfer(player, event.getHand(), Fluids.EMPTY);
			load++;
		}
		player.displayClientMessage(Component.translatable(StTranKeys.TROUGH_GRAVEL, load), true);
	}

	/**
	 * 主手工具配副手原料, 无工具时直接手持原料
	 */
	private static boolean workStone(Player player, Level level, BlockPos pos) {
		ItemStack main = player.getMainHandItem();
		for (ProcessingRecipe recipe : ProcessingRecipe.forAction(level, "stone")) {
			ItemStack tool = recipe.getTool();
			ItemStack input = tool.isEmpty() ? main : player.getOffhandItem();
			if (!tool.isEmpty() && !main.is(tool.getItem())) {
				continue;
			}
			if (!recipe.getIngredient().test(input) || input.getCount() < recipe.getCount()
					|| !ThermalContainerItem.getContainedFluid(input).isEmpty()) {
				continue;
			}
			if (!level.isClientSide()) {
				level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7F, 1.0F);
				if (recipe.getStrikes() > 1 && !strike(player, input, recipe.getStrikes())) {
					return true;
				}
				input.consume(recipe.getCount(), player);
				if (main.isDamageableItem() && !tool.isEmpty()) {
					main.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
				} else if (!tool.isEmpty()) {
					main.consume(tool.getCount(), player);
				}
				StoneAgeEvent.give(player, recipe.getResult().copy());
				if (!recipe.getSecondary().isEmpty()) {
					StoneAgeEvent.give(player, recipe.getSecondary().copy());
				}
			}
			return true;
		}
		return false;
	}

	/**
	 * 换矿种重计, 最后一击统一消耗矿石与工具耐久
	 */
	private static boolean strike(Player player, ItemStack input, int total) {
		CompoundTag data = player.getPersistentData();
		CompoundTag progress = data.getCompound(CRUSH);
		String ore = BuiltInRegistries.ITEM.getKey(input.getItem()).toString();
		int hits = ore.equals(progress.getString("ore")) ? progress.getInt("hits") + 1 : 1;
		player.displayClientMessage(Component.literal(hits + "/" + total), true);
		if (hits >= total) {
			data.remove(CRUSH);
			return true;
		}
		progress.putString("ore", ore);
		progress.putInt("hits", hits);
		data.put(CRUSH, progress);
		return false;
	}

	/**
	 * 营火只暂存一只罐, 煮干前保留原液
	 */
	private static void boil(Player player, ItemStack stack, CampfireBlockEntity fire, ProcessingRecipe recipe) {
		CompoundTag data = fire.getPersistentData();
		if (!data.contains(BOIL)) {
			CompoundTag batch = new CompoundTag();
			batch.put("pot", stack.copyWithCount(1).save(player.registryAccess()));
			batch.put("result", recipe.getResult().save(player.registryAccess()));
			batch.putInt("time", recipe.getTime());
			batch.putInt("remaining", recipe.getTime());
			data.put(BOIL, batch);
			stack.consume(1, player);
			updateFire(fire);
			fire.setChanged();
		}
		player.displayClientMessage(Component.translatable(StTranKeys.TROUGH_BOIL, seconds(fire)), true);
	}

	/**
	 * 读取正在煮灰的剩余秒数
	 */
	public static int seconds(CampfireBlockEntity fire) {
		CompoundTag data = fire.getPersistentData();
		if (!data.contains(BOIL)) {
			return 0;
		}
		return (data.getCompound(BOIL).getInt("remaining") + 19) / 20;
	}

	/**
	 * 读取营火上正在煮灰的罐子
	 */
	public static ItemStack boilingPot(CampfireBlockEntity fire) {
		CompoundTag batch = fire.getPersistentData().getCompound(BOIL);
		return ItemStack.parseOptional(fire.getLevel().registryAccess(), batch.getCompound("pot"));
	}

	/**
	 * 同步倒计时与罐子, 不将产物库存发给客户端
	 */
	public static void syncBoil(CampfireBlockEntity fire, CompoundTag data) {
		if (seconds(fire) > 0) {
			CompoundTag time = new CompoundTag();
			time.putInt("remaining", seconds(fire) * 20);
			time.put("pot", fire.getPersistentData().getCompound(BOIL).getCompound("pot").copy());
			data.put(BOIL, time);
		} else {
			data.remove(BOIL);
		}
	}

	/**
	 * 秒数变化时发送营火更新
	 */
	private static void updateFire(CampfireBlockEntity fire) {
		BlockState state = fire.getBlockState();
		fire.getLevel().sendBlockUpdated(fire.getBlockPos(), state, state, 2);
	}

	/**
	 * 熄火后重新计时, 拆除退回原罐, 完成时掉落空罐和粗钾碱
	 */
	public static void heat(CampfireBlockEntity fire, boolean lit, boolean removed) {
		CompoundTag data = fire.getPersistentData();
		if (!data.contains(BOIL)) {
			return;
		}
		CompoundTag batch = data.getCompound(BOIL);
		int remaining = lit ? batch.getInt("remaining") - 1 : batch.getInt("time");
		batch.putInt("remaining", remaining);
		fire.setChanged();
		if (remaining > 0 && !removed) {
			if (remaining % 20 == 0 || !lit) {
				updateFire(fire);
			}
			return;
		}
		data.remove(BOIL);
		Level level = fire.getLevel();
		ItemStack pot = ItemStack.parseOptional(level.registryAccess(), batch.getCompound("pot"));
		if (!removed) {
			updateFire(fire);
			pot.remove(StDataComponents.FLUID);
			Block.popResource(level, fire.getBlockPos(), ItemStack.parseOptional(level.registryAccess(), batch.getCompound("result")));
		}
		Block.popResource(level, fire.getBlockPos(), pot);
	}
}