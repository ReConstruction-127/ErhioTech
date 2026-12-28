package cn.erhio.unlit_stellaris.event;

import cn.erhio.unlit_stellaris.UnlitStellaris;
import cn.erhio.unlit_stellaris.tags.StMaterialTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class FlintsMakeFire {
	@SubscribeEvent
	public static void onFinltsMakeFire(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		Direction face = event.getFace();
		BlockPos pos = event.getPos();
		Level level = event.getLevel();
		BlockState state = level.getBlockState(pos);
		InteractionHand hand = event.getHand();
		ItemStack stack = event.getItemStack();

		if (checkItem(player)) {
			BlockHitResult result = new BlockHitResult(
					player.position(),
					face,
					pos,
					false
			);

			UseOnContext context = new UseOnContext(
					level,
					player,
					hand,
					Items.FLINT_AND_STEEL.getDefaultInstance(),
					result
			);

			player.swing(hand);
			level.playSound(
					player,
					player.getX(),
					player.getY(),
					player.getZ(),
					SoundEvents.FLINTANDSTEEL_USE,
					SoundSource.BLOCKS,
					1.0F,
					1.0F
			);

			if (!player.isCreative()) {
				if (Math.random() < 0.5) {
					stack.shrink(1);
				}
			}

			if (Math.random() < 0.25) {
				stack.useOn(context);
			}
		}
	}

	private static boolean checkItem(Player player) {
		return player.getMainHandItem().is(StMaterialTags.FLINTS)
				&& player.getOffhandItem().is(StMaterialTags.FLINTS);
	}
}