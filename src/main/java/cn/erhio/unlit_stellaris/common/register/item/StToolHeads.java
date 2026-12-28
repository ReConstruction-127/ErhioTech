package cn.erhio.unlit_stellaris.common.register.item;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.api.register.builder.item.tool.ToolType;
import com.tterrag.registrate.util.entry.ItemEntry;

/**
 * 石器打制产物和装配部件的注册入口
 */
public class StToolHeads {
	/**
	 * 石制工具头和成品工具共用的染色值
	 */
	public static final int STONE_COLOR = 0x989892;

	/**
	 * 石制锤子工具头
	 */
	public static final ItemEntry<BasicItem> STONE_HAMMER_HEAD;

	/**
	 * 石制斧工具头
	 */
	public static final ItemEntry<BasicItem> STONE_AXE_HEAD;

	/**
	 * 石制镐工具头
	 */
	public static final ItemEntry<BasicItem> STONE_PICKAXE_HEAD;

	/**
	 * 石制铲工具头
	 */
	public static final ItemEntry<BasicItem> STONE_SHOVEL_HEAD;

	/**
	 * 石制锄工具头
	 */
	public static final ItemEntry<BasicItem> STONE_HOE_HEAD;

	/**
	 * 石制剑工具头
	 */
	public static final ItemEntry<BasicItem> STONE_SWORD_HEAD;

	static {
		// 石制锤子工具头
		STONE_HAMMER_HEAD = StApis.REGISTRATE.toolHead("stone_hammer_head", ToolType.HAMMER)
				.color(STONE_COLOR)
				.lang("Stone Hammer Head")
				.register();

		// 石制斧工具头
		STONE_AXE_HEAD = StApis.REGISTRATE.toolHead("stone_axe_head", ToolType.AXE)
				.color(STONE_COLOR)
				.lang("Stone Axe Head")
				.register();

		// 石制镐工具头
		STONE_PICKAXE_HEAD = StApis.REGISTRATE.toolHead("stone_pickaxe_head", ToolType.PICKAXE)
				.color(STONE_COLOR)
				.lang("Stone Pickaxe Head")
				.register();

		// 石制铲工具头
		STONE_SHOVEL_HEAD = StApis.REGISTRATE.toolHead("stone_shovel_head", ToolType.SHOVEL)
				.color(STONE_COLOR)
				.lang("Stone Shovel Head")
				.register();

		// 石制锄工具头
		STONE_HOE_HEAD = StApis.REGISTRATE.toolHead("stone_hoe_head", ToolType.HOE)
				.color(STONE_COLOR)
				.lang("Stone Hoe Head")
				.register();

		// 石制剑工具头
		STONE_SWORD_HEAD = StApis.REGISTRATE.toolHead("stone_sword_head", ToolType.SWORD)
				.color(STONE_COLOR)
				.lang("Stone Sword Blade")
				.register();
	}

	/**
	 * 触发六种石制工具头的注册
	 */
	public static void init() {
	}
}