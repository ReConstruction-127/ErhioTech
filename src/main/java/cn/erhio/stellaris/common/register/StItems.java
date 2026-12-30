package cn.erhio.stellaris.common.register;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.model.ItemModelGen;
import cn.erhio.stellaris.api.item.BasicItem;
import cn.erhio.stellaris.common.item.GuideBookItem;
import cn.erhio.stellaris.common.register.item.StFoods;
import cn.erhio.stellaris.common.register.item.StPieceItems;
import cn.erhio.stellaris.common.register.item.StPotteryItems;
import cn.erhio.stellaris.common.register.item.StProcessingItems;
import cn.erhio.stellaris.common.register.item.StToolHeads;
import cn.erhio.stellaris.common.register.item.StTools;
import com.tterrag.registrate.util.entry.ItemEntry;

/**
 * 指南书, 基础材料及其他物品的注册入口
 */
public class StItems {
	/**
	 * 指南书
	 */
	public static final ItemEntry<GuideBookItem> GUIDE_BOOK;

	/**
	 * 植物纤维
	 */
	public static final ItemEntry<BasicItem> PLANT_FIBER;

	/**
	 * 草木灰
	 */
	public static final ItemEntry<BasicItem> WOOD_ASH;

	/**
	 * 生兽皮
	 */
	public static final ItemEntry<BasicItem> RAW_HIDE;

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

	/**
	 * 小麦磨成的面粉
	 */
	public static final ItemEntry<BasicItem> WHEAT_FLOUR;

	/**
	 * 小麦粉加水揉成的面团
	 */
	public static final ItemEntry<BasicItem> DOUGH;

	/**
     * 老面
     */
	public static final ItemEntry<BasicItem> SOURDOUGH_STARTER;

	/**
     * 发酵面团
     */
	public static final ItemEntry<BasicItem> FERMENTED_DOUGH;

	static {
		// 指南书
		GUIDE_BOOK = StApis.REGISTRATE.item("guide_book", GuideBookItem::new)
				.model(ItemModelGen.generated(StApis.loadVanilla("item/book")))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Guide Book")
				.register();

		// 植物纤维
		PLANT_FIBER = StApis.REGISTRATE.item("plant_fiber", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Plant Fiber")
				.register();

		// 草木灰
		WOOD_ASH = StApis.REGISTRATE.item("wood_ash", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Wood Ash")
				.register();

		// 生兽皮
		RAW_HIDE = StApis.REGISTRATE.item("raw_hide", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Raw Hide")
				.register();

		// 草绳
		GRASS_ROPE = StApis.REGISTRATE.item("grass_rope", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Grass Rope")
				.register();

		// 燧石石片
		FLINT_FLAKE = StApis.REGISTRATE.item("flint_flake", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Flint Flake")
				.register();

		// 燧石碎屑
		FLINT_CHIPS = StApis.REGISTRATE.item("flint_chips", BasicItem::new)
				.model(ItemModelGen.materialModel())
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Flint Chips")
				.register();

		// 黏土砖
		CLAY_BRICK = StApis.REGISTRATE.item("clay_brick", BasicItem::new)
				.model(ItemModelGen.generated("item/material/clay_brick"))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Clay Brick")
				.register();

		// 焦炉砖
		COKE_OVEN_BRICK = StApis.REGISTRATE.item("coke_oven_brick", BasicItem::new)
				.model(ItemModelGen.generated("item/material/coke_oven_brick"))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Coke Oven Brick")
				.register();

		// 焦煤
		COKE_COAL = StApis.REGISTRATE.item("coke_coal", BasicItem::new)
				.model(ItemModelGen.generated("item/material/coke_coal"))
				.tab(StCreativeTabs.MAIN.getKey())
				.burnTime(200 * 16)
				.lang("Coke Coal")
				.register();

		// 小麦粉
		WHEAT_FLOUR = StApis.REGISTRATE.item("wheat_flour", BasicItem::new)
				.model(ItemModelGen.generated("item/food/wheat_flour"))
				.tab(StCreativeTabs.FOOD.getKey())
				.lang("Wheat Flour")
				.register();

		// 面团
		DOUGH = StApis.REGISTRATE.item("dough", BasicItem::new)
				.model(ItemModelGen.generated("item/food/dough"))
				.tab(StCreativeTabs.FOOD.getKey())
				.lang("Dough")
				.register();

		// 老面
		SOURDOUGH_STARTER = StApis.REGISTRATE.item("sourdough_starter", BasicItem::new)
				.model(ItemModelGen.generated("item/food/sourdough_starter"))
				.tab(StCreativeTabs.FOOD.getKey())
				.lang("Sourdough Starter")
				.register();

		// 发酵面团
		FERMENTED_DOUGH = StApis.REGISTRATE.item("fermented_dough", BasicItem::new)
				.model(ItemModelGen.generated("item/food/fermented_dough"))
				.tab(StCreativeTabs.FOOD.getKey())
				.lang("Fermented Dough")
				.register();
	}

	/**
	 * 初始化食物, 石材碎块, 陶坯, 工具头和成品工具的注册
	 */
	public static void init() {
		StFoods.init();
		StProcessingItems.init();
		StPieceItems.init();
		StPotteryItems.init();
		StToolHeads.init();
		StTools.init();
	}
}