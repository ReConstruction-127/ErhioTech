package cn.erhio.unlit_stellaris.event;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.common.block.pit_kiln.PitKilnBlock;
import cn.erhio.unlit_stellaris.common.block.stone_mill.StoneMillBlockEntity;
import cn.erhio.unlit_stellaris.common.gameplay.CampfireFuel;
import cn.erhio.unlit_stellaris.common.gameplay.KnappingSession;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.common.register.item.StTools;
import cn.erhio.unlit_stellaris.tags.StBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Set;

/**
 * 石器时代事件
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class StoneAgeEvent {
	private static final Set<Item> LEATHER_GOODS = Set.of(
			Items.LEATHER, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS,
			Items.LEATHER_BOOTS, Items.LEATHER_HORSE_ARMOR, Items.SADDLE
	);

	/**
	 * 打开交易前按出售物过滤新旧报价, 保留村民的皮革收购
	 */
	@SubscribeEvent
	public static void onMerchantInteract(PlayerInteractEvent.EntityInteract event) {
		if (event.getLevel().isClientSide() || !(event.getTarget() instanceof AbstractVillager merchant)
				|| merchant.isBaby() || merchant.isTrading() || event.getEntity().isSpectator()) {
			return;
		}
		merchant.getOffers().removeIf((offer) -> {
			return LEATHER_GOODS.contains(offer.getResult().getItem());
		});
	}

	/**
	 * 处理石磨取料, 坑窑, 燧石打制, 点火与营火续燃
	 *
	 * @param event 玩家右键方块事件
	 */
	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		if (player.isSpectator() || !player.mayBuild()) {
			return;
		}

		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		ItemStack stack = event.getItemStack();
		BlockState state = level.getBlockState(pos);
		if (ProcessingEvent.interact(event)) {
			event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
			event.setCanceled(true);
			return;
		}
		if (player.isShiftKeyDown() && level.getBlockEntity(pos) instanceof StoneMillBlockEntity mill) {
			if (!level.mayInteract(player, pos) || mill.getInput().isEmpty()) {
				return;
			}
			if (!level.isClientSide()) {
				give(player, mill.takeInput());
			}
		} else if (state.getBlock() instanceof PitKilnBlock
				|| (player.isShiftKeyDown() && event.getFace() == Direction.UP && PitKilnBlock.canStart(level, pos, stack))) {
			PitKilnBlock.interact(level, pos, player, event.getHand());
		} else if (FlintsMakeFire.hasFlints(player)) {
			if (event.getHand() == InteractionHand.MAIN_HAND && !level.isClientSide() && level.mayInteract(player, pos)) {
				FlintsMakeFire.use(event);
			}
		} else if (event.getHand() == InteractionHand.MAIN_HAND && player.isShiftKeyDown()
				&& event.getFace() == Direction.UP && canKnap(state)
				&& (StItems.FLINT_FLAKE.isIn(stack) || StTools.STONE_HAMMER.isIn(stack))) {
			if (player instanceof ServerPlayer serverPlayer) {
				KnappingSession.open(serverPlayer, pos);
			}
		} else if (stack.is(Items.FLINT) && canKnap(state)) {
			if (!level.isClientSide()) {
				stack.consume(1, player);
				int roll = level.random.nextInt(10);
				int flakes = roll < 7 ? 2 : roll < 9 ? 1 : 0;
				if (flakes > 0) {
					give(player, StItems.FLINT_FLAKE.asStack(flakes));
				}
				if (flakes < 2) {
					give(player, StItems.FLINT_CHIPS.asStack(2 - flakes));
				}
				level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 1, 1.3F);
			}
		} else if (state.is(Blocks.TNT) && StTools.FIRE_DRILL.isIn(stack)) {
			// 原版 TNT 按物品身份判断点火工具, 单独处理钻木取火器
			if (!level.isClientSide()) {
				Blocks.TNT.onCaughtFire(state, level, pos, event.getHitVec().getDirection(), player);
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
				stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
				player.awardStat(Stats.ITEM_USED.get(StTools.FIRE_DRILL.get()));
			}
		} else if (state.is(Blocks.CAMPFIRE) && !state.getValue(CampfireBlock.WATERLOGGED)
				&& level.getBlockEntity(pos) instanceof CampfireBlockEntity fire) {
			if (stack.isEmpty() && player.isShiftKeyDown() && !state.getValue(CampfireBlock.LIT)
					&& CampfireFuel.remaining(fire) == 0) {
				if (!level.isClientSide() && level.mayInteract(player, pos)) {
					int count = CampfireFuel.collect(fire);
					if (count > 0) {
						give(player, StItems.WOOD_ASH.asStack(count));
					}
				}
			} else if (CampfireFuel.seconds(stack) > 0) {
				if (!level.isClientSide() && CampfireFuel.add(fire, stack)) {
					stack.consume(1, player);
					level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.6F, 1);
				}
			} else if (!state.getValue(CampfireBlock.LIT) && (StTools.FIRE_DRILL.isIn(stack) || stack.is(Items.FLINT_AND_STEEL))) {
				if (!level.isClientSide() && CampfireFuel.ignite(fire, player)) {
					stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
					level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1, 1);
				}
			} else {
				return;
			}
		} else {
			return;
		}

		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
		event.setCanceled(true);
	}

	/**
	 * 只替换动物战利品中的皮革, 沿用原版掉落数和抢夺加成
	 */
	@SubscribeEvent
	public static void onAnimalDrops(LivingDropsEvent event) {
		LivingEntity animal = event.getEntity();
		if (!(animal instanceof Animal || animal instanceof Hoglin) || animal.level().isClientSide()) {
			return;
		}
		for (ItemEntity drop : event.getDrops()) {
			ItemStack stack = drop.getItem();
			if (stack.is(Items.LEATHER)) {
				drop.setItem(StItems.RAW_HIDE.asStack(stack.getCount()));
			}
		}
	}

	/**
	 * 判断方块能否用于敲燧石或打开石器打制界面
	 *
	 * @param state 方块状态
	 * @return 是否支持打制
	 */
	private static boolean canKnap(BlockState state) {
		return state.is(StBlockTags.KNAPPING_SURFACES);
	}

	/**
	 * 交付产物, 背包已满时落在玩家脚下
	 *
	 * @param player 玩家
	 * @param stack  产物
	 */
	public static void give(Player player, ItemStack stack) {
		player.addItem(stack);
		if (!stack.isEmpty()) {
			player.drop(stack, false);
		}
	}
}