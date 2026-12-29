package cn.erhio.stellaris.api.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 禁止向世界倾倒的流体桶
 */
public class StFluidBucketItem extends BucketItem {
	public StFluidBucketItem(Fluid content, Properties properties) {
		super(content, properties);
	}

	/**
	 * 槽液只能转移到容器或渗坑, 禁止向世界放置
	 */
	@Override
	public boolean emptyContents(Player player, Level level, BlockPos pos, BlockHitResult hit, ItemStack container) {
		return false;
	}
}