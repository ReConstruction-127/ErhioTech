package cn.erhio.unlit_stellaris.tags;

import cn.erhio.unlit_stellaris.api.data.tags.TagsBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class StMaterialTags {
	public static final TagKey<Item>
			FLINTS;

	static {
		FLINTS = TagsBuilder.item("flints").common();
	}
}