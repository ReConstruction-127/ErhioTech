package cn.erhio.unlit_stellaris.tags;

import cn.erhio.unlit_stellaris.api.data.tags.TagsBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

/**
 * 流体标签工具类
 */
public class StFluidTags {
	public static final TagKey<Fluid>
			CREOSOTE;

	static {
		CREOSOTE = TagsBuilder.fluid("creosote").common();
	}
}