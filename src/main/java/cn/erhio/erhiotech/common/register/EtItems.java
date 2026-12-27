package cn.erhio.erhiotech.common.register;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.client.model.ItemModelGen;
import cn.erhio.erhiotech.api.item.BasicItem;
import cn.erhio.erhiotech.common.item.GuideBookItem;
import cn.erhio.erhiotech.common.register.item.EtFoods;
import cn.erhio.erhiotech.common.register.item.EtPieceItems;
import cn.erhio.erhiotech.common.register.item.EtPotteryItems;
import cn.erhio.erhiotech.common.register.item.EtToolHeads;
import cn.erhio.erhiotech.common.register.item.EtTools;
import com.tterrag.registrate.util.entry.ItemEntry;

/**
 * 指南书, 基础材料及其他物品的注册入口
 */
public class EtItems {
	/**
	 * 指南书
	 */
	public static final ItemEntry<GuideBookItem> GUIDE_BOOK;

	/**
	 * 植物纤维
	 */
	public static final ItemEntry<BasicItem> PLANT_FIBER;

	/**
	 * 草绳
	 */
	public static final ItemEntry<BasicItem> GRASS_ROPE;

	/**
	 * 燧石石片
	 */
	public static final ItemEntry<BasicItem> FLINT_FLAKE;

	/**
	 * 燧石碎屑
	 */
	public static final ItemEntry<BasicItem> FLINT_CHIPS;

	/**
	 * 黏土砖
	 */
	public static final ItemEntry<BasicItem> CLAY_BRICK;

	/**
	 * 焦炉砖
	 */
	public static final ItemEntry<BasicItem> COKE_OVEN_BRICK;

	/**
	 * 焦煤
	 */
	public static final ItemEntry<BasicItem> COKE_COAL;

	static {
		// 指南书
		GUIDE_BOOK = EtApis.REGISTRATE.item("guide_book", GuideBookItem::new)
				.model(ItemModelGen.generated(EtApis.loadVanilla("item/book")))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Guide Book")
				.register();

		// 植物纤维
		PLANT_FIBER = EtApis.REGISTRATE.item("plant_fiber", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Plant Fiber")
				.register();

		// 草绳
		GRASS_ROPE = EtApis.REGISTRATE.item("grass_rope", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Grass Rope")
				.register();

		// 燧石石片
		FLINT_FLAKE = EtApis.REGISTRATE.item("flint_flake", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Flint Flake")
				.register();

		// 燧石碎屑
		FLINT_CHIPS = EtApis.REGISTRATE.item("flint_chips", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Flint Chips")
				.register();

		// 黏土砖
		CLAY_BRICK = EtApis.REGISTRATE.item("clay_brick", BasicItem::new)
				.model(ItemModelGen.generated("item/material/clay_brick"))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Clay Brick")
				.register();

		// 焦炉砖
		COKE_OVEN_BRICK = EtApis.REGISTRATE.item("coke_oven_brick", BasicItem::new)
				.model(ItemModelGen.generated("item/material/coke_oven_brick"))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang("Coke Oven Brick")
				.register();

		// 焦煤
		COKE_COAL = EtApis.REGISTRATE.item("coke_coal", BasicItem::new)
				.model(ItemModelGen.generated("item/material/coke_coal"))
				.tab(EtCreativeTabs.MAIN.getKey())
				.burnTime(200 * 16)
				.lang("Coke Coal")
				.register();
	}

	/**
	 * 初始化食物, 石材碎块, 陶坯, 工具头和成品工具的注册
	 */
	public static void init() {
		EtFoods.init();
		EtPieceItems.init();
		EtPotteryItems.init();
		EtToolHeads.init();
		EtTools.init();
	}
}