package cn.erhio.erhiotech.tags;

import cn.erhio.erhiotech.api.data.tags.TagsBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

/**
 * 流体标签工具类
 */
public class EtFluidTags {
	public static final TagKey<Fluid>
			CREOSOTE;

	static {
		CREOSOTE = TagsBuilder.fluid("creosote").common();
	}
}