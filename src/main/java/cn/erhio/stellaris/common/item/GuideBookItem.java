package cn.erhio.stellaris.common.item;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.item.BasicItem;
import cn.erhio.stellaris.compat.guideme.image.ImageTagCompiler;
import guideme.Guide;
import guideme.GuidesCommon;
import guideme.compiler.TagCompiler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 在游戏内打开 UnlitStellaris 指南的物品
 */
public class GuideBookItem extends BasicItem {
	public static final ResourceLocation GUIDE_ID = StApis.loadResource("guide");

	/**
	 * 创建指南书
	 *
	 * @param properties 物品属性
	 */
	public GuideBookItem(Properties properties) {
		super(properties.stacksTo(1));
	}

	/**
	 * 在客户端打开 GuideME 指南, 并报告使用成功
	 *
	 * @param level  当前世界
	 * @param player 使用指南书的玩家
	 * @param hand   拿着指南书的手
	 * @return 包含手中指南书的交互结果
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (level.isClientSide()) {
			GuidesCommon.openGuide(player, GUIDE_ID);
			return InteractionResultHolder.sidedSuccess(stack, true);
		}

		return InteractionResultHolder.success(stack);
	}

	public static Guide getBuilder() {
		return Guide.builder(GUIDE_ID)
				.extension(TagCompiler.EXTENSION_POINT, new ImageTagCompiler())
				.build();
	}
}