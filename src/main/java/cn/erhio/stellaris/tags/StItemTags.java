package cn.erhio.stellaris.tags;

import cn.erhio.stellaris.api.data.tags.TagsBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * 物品标签工具类
 */
public class StItemTags {
	public static final TagKey<Item>
			STONE_PIECES,
			PIT_SMELTING_FUELS,
			HIDDEN_FROM_RECIPE_VIEWERS;

	static {
		STONE_PIECES = TagsBuilder.item("stone_pieces").stellaris();
		PIT_SMELTING_FUELS = TagsBuilder.item("pit_smelting_fuels").stellaris();
		HIDDEN_FROM_RECIPE_VIEWERS = TagsBuilder.item("hidden_from_recipe_viewers").common();
	}
}