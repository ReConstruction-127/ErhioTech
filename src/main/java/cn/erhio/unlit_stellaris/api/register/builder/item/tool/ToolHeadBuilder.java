package cn.erhio.unlit_stellaris.api.register.builder.item.tool;

import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.api.register.StRegistrate;
import cn.erhio.unlit_stellaris.api.register.builder.item.StItemBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.item.TintedItemBuilder;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import cn.erhio.unlit_stellaris.tags.StItemTags;

public class ToolHeadBuilder extends TintedItemBuilder<BasicItem, ToolHeadBuilder> {
	@Override
	protected ToolHeadBuilder self() {
		return this;
	}

	// 零件放入主标签页, 不继承成品的工具标签
	public ToolHeadBuilder(StItemBuilder<BasicItem, StRegistrate> item, ToolType type) {
		super(item, 0);
		item.model(ItemModelGen.generated(type.getHead()))
				.tab(StCreativeTabs.MAIN.getKey())
				.tag(StItemTags.TOOL_HEADS, type.getHeadTag());
	}
}