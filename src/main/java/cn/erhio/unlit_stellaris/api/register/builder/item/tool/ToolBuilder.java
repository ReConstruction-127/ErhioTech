package cn.erhio.unlit_stellaris.api.register.builder.item.tool;

import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.api.register.StRegistrate;
import cn.erhio.unlit_stellaris.api.register.builder.item.StItemBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.item.TintedItemBuilder;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import net.minecraft.world.item.Item;

public class ToolBuilder<T extends Item> extends TintedItemBuilder<T, ToolBuilder<T>> {
	private int handleColor = 0xFFFFFFFF;

	// 成品使用柄和头两层, 仅成品加入工具标签
	public ToolBuilder(StItemBuilder<T, StRegistrate> item, ToolType type) {
		super(item, 1);
		item.model(ItemModelGen.layeredTool(type.getHandle(), type.getHead()))
				.tab(StCreativeTabs.TOOLS.getKey())
				.tag(type.getTag());
	}

	@Override
	protected ToolBuilder<T> self() {
		return this;
	}

	@Override
	protected int baseColor(int layer) {
		return layer == 0 ? handleColor : -1;
	}

	// 单独调整把柄颜色
	public ToolBuilder<T> handleColor(int color) {
		handleColor = color | 0xFF000000;
		return this;
	}
}