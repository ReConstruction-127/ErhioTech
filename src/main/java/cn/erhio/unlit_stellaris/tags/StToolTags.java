package cn.erhio.unlit_stellaris.tags;

import cn.erhio.unlit_stellaris.api.data.tags.TagsBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class StToolTags {
	public static final TagKey<Item>
			PLANK_AXES,
			TOOL_HEADS,
			HAMMER,
			KNIFES;

	static {
		TOOL_HEADS = TagsBuilder.item("tool_heads").unlitStellaris();
		PLANK_AXES = TagsBuilder.item("plank_axes").unlitStellaris();
		HAMMER = TagsBuilder.item("tools/hammer").common();
		KNIFES = TagsBuilder.item("tools/knifes").common();
	}
}