package cn.erhio.unlit_stellaris.common.register;

import cn.erhio.unlit_stellaris.tags.StBlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

/**
 * 模组工具等级定义
 */
public class StToolTiers {
	/**
	 * 燧石工具等级, 定义采掘限制和以燧石石片修复的规则
	 */
	public static final Tier FLINT;

	static {
		// 燧石工具
		FLINT = new SimpleTier(
				StBlockTags.INCORRECT_FOR_FLINT_TOOL,
				25,
				2.5F,
				0,
				5,
				() -> {
					return Ingredient.of(StItems.FLINT_FLAKE);
				}
		);
	}
}