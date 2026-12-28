package cn.erhio.unlit_stellaris.event;

import cn.erhio.unlit_stellaris.common.gameplay.CampfireFuel;
import cn.erhio.unlit_stellaris.tags.StMaterialTags;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class FlintsMakeFire {
	/**
	 * 检查主副手是否各持燧石
	 */
	public static boolean hasFlints(Player player) {
		return player.getMainHandItem().is(StMaterialTags.FLINTS)
				&& player.getOffhandItem().is(StMaterialTags.FLINTS);
	}

	/**
	 * 服务端每次右击只判定一次, 消耗与点火彼此独立
	 */
	public static boolean strike(Player player) {
		if (player.getRandom().nextBoolean()) {
			player.getMainHandItem().consume(1, player);
		}
		return player.getRandom().nextInt(4) == 0;
	}

	/**
	 * 普通营火沿用燃料校验, 其他表面按打火石规则点火
	 */
	static void use(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		if (state.is(Blocks.CAMPFIRE)) {
			if (state.getValue(CampfireBlock.LIT) || state.getValue(CampfireBlock.WATERLOGGED)
					|| !(level.getBlockEntity(pos) instanceof CampfireBlockEntity fire)) {
				return;
			}
			if (CampfireFuel.remaining(fire) == 0) {
				CampfireFuel.ignite(fire, player);
				return;
			}
			if (strike(player)) {
				CampfireFuel.ignite(fire, player);
			}
		} else if (strike(player)) {
			ItemStack igniter = Items.FLINT_AND_STEEL.getDefaultInstance();
			igniter.useOn(new UseOnContext(level, player, event.getHand(), igniter, event.getHitVec()));
			return;
		}
		level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
	}
}