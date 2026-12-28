package cn.erhio.unlit_stellaris.tags;

import cn.erhio.unlit_stellaris.api.data.tags.TagsBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * 块标签工具类
 */
public class StBlockTags {
	public static final TagKey<Block>
			INCORRECT_FOR_FLINT_TOOL,
			KNAPPING_SURFACES;

	static {
		INCORRECT_FOR_FLINT_TOOL = TagsBuilder.block("incorrect_for_flint_tool").unlitStellaris();
		KNAPPING_SURFACES = TagsBuilder.block("knapping_surfaces").unlitStellaris();
	}
}