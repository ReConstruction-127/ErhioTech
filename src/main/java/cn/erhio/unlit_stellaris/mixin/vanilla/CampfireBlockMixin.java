package cn.erhio.unlit_stellaris.mixin.vanilla;

import cn.erhio.unlit_stellaris.common.gameplay.CampfireFuel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 普通篝火放置时不自动点燃
 */
@Mixin(CampfireBlock.class)
public abstract class CampfireBlockMixin {
	/**
	 * 普通篝火放置时不自动点燃
	 *
	 * @param context  放置上下文
	 * @param callback 放置状态
	 */
	@Inject(method = "getStateForPlacement", at = @At("RETURN"), cancellable = true)
	private void unlit_stellaris$placeUnlit(BlockPlaceContext context, CallbackInfoReturnable<BlockState> callback) {
		BlockState state = callback.getReturnValue();
		if (state != null && state.is(Blocks.CAMPFIRE)) {
			callback.setReturnValue(state.setValue(CampfireBlock.LIT, false));
		}
	}

	/**
	 * 仅在普通营火被替换时结算灰床
	 */
	@Inject(method = "onRemove", at = @At("HEAD"))
	private void unlit_stellaris$dropAsh(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved, CallbackInfo callback) {
		if (!level.isClientSide() && state.is(Blocks.CAMPFIRE) && !next.is(Blocks.CAMPFIRE)
				&& level.getBlockEntity(pos) instanceof CampfireBlockEntity fire) {
			CampfireFuel.dropAsh(fire);
		}
	}
}