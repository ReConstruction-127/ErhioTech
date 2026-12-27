package cn.erhio.erhiotech.common.register.item;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.client.model.ItemModelGen;
import cn.erhio.erhiotech.api.item.BasicItem;
import cn.erhio.erhiotech.common.register.EtCreativeTabs;
import com.tterrag.registrate.util.entry.ItemEntry;

/**
 * 黏土塑形、晾晒和烧陶材料的注册入口
 */
public class EtPotteryItems {
	/**
	 * 湿陶罐坯
	 */
	public static final ItemEntry<BasicItem> WET_POT;

	/**
	 * 干陶罐坯
	 */
	public static final ItemEntry<BasicItem> DRY_POT;

	/**
	 * 湿陶坩埚坯
	 */
	public static final ItemEntry<BasicItem> WET_CRUCIBLE;

	/**
	 * 干陶坩埚坯
	 */
	public static final ItemEntry<BasicItem> DRY_CRUCIBLE;

	/**
	 * 湿陶鼓风管坯
	 */
	public static final ItemEntry<BasicItem> WET_TUYERE;

	/**
	 * 干陶鼓风管坯
	 */
	public static final ItemEntry<BasicItem> DRY_TUYERE;

	/**
	 * 湿陶制通用模坯
	 */
	public static final ItemEntry<BasicItem> WET_MOLD_BLANK;

	/**
	 * 干陶制通用模坯
	 */
	public static final ItemEntry<BasicItem> DRY_MOLD_BLANK;

	/**
	 * 湿陶制锭模坯
	 */
	public static final ItemEntry<BasicItem> WET_INGOT_MOLD;

	/**
	 * 干陶制锭模坯
	 */
	public static final ItemEntry<BasicItem> DRY_INGOT_MOLD;

	/**
	 * 湿陶制镐头模坯
	 */
	public static final ItemEntry<BasicItem> WET_PICKAXE_MOLD;

	/**
	 * 干陶制镐头模坯
	 */
	public static final ItemEntry<BasicItem> DRY_PICKAXE_MOLD;

	/**
	 * 湿陶制斧头模坯
	 */
	public static final ItemEntry<BasicItem> WET_AXE_MOLD;

	/**
	 * 干陶制斧头模坯
	 */
	public static final ItemEntry<BasicItem> DRY_AXE_MOLD;

	/**
	 * 湿陶制锤头模坯
	 */
	public static final ItemEntry<BasicItem> WET_HAMMER_MOLD;

	/**
	 * 干陶制锤头模坯
	 */
	public static final ItemEntry<BasicItem> DRY_HAMMER_MOLD;

	/**
	 * 湿陶制铲头模坯
	 */
	public static final ItemEntry<BasicItem> WET_SHOVEL_MOLD;

	/**
	 * 干陶制铲头模坯
	 */
	public static final ItemEntry<BasicItem> DRY_SHOVEL_MOLD;

	/**
	 * 湿陶制锄头模坯
	 */
	public static final ItemEntry<BasicItem> WET_HOE_MOLD;

	/**
	 * 干陶制锄头模坯
	 */
	public static final ItemEntry<BasicItem> DRY_HOE_MOLD;

	/**
	 * 湿陶制剑刃模坯
	 */
	public static final ItemEntry<BasicItem> WET_SWORD_MOLD;

	/**
	 * 干陶制剑刃模坯
	 */
	public static final ItemEntry<BasicItem> DRY_SWORD_MOLD;

	/**
	 * 湿陶制锯片模坯
	 */
	public static final ItemEntry<BasicItem> WET_SAW_MOLD;

	/**
	 * 干陶制锯片模坯
	 */
	public static final ItemEntry<BasicItem> DRY_SAW_MOLD;

	/**
	 * 湿耐火泥砖坯
	 */
	public static final ItemEntry<BasicItem> WET_FIREBRICK;

	/**
	 * 干耐火泥砖坯
	 */
	public static final ItemEntry<BasicItem> DRY_FIREBRICK;

	/**
	 * 耐火黏土球
	 */
	public static final ItemEntry<BasicItem> FIRE_CLAY_BALL;

	/**
	 * 干草束
	 */
	public static final ItemEntry<BasicItem> STRAW_BUNDLE;

	static {
		WET_POT = register("wet_pot", "Wet Clay Pot");
		DRY_POT = register("dry_pot", "Dry Clay Pot");

		WET_CRUCIBLE = register("wet_crucible", "Wet Clay Crucible");
		DRY_CRUCIBLE = register("dry_crucible", "Dry Clay Crucible");

		WET_TUYERE = register("wet_tuyere", "Wet Clay Tuyere");
		DRY_TUYERE = register("dry_tuyere", "Dry Clay Tuyere");

		WET_MOLD_BLANK = register("wet_mold_blank", "Wet Clay Mold Blank");
		DRY_MOLD_BLANK = register("dry_mold_blank", "Dry Clay Mold Blank");

		WET_INGOT_MOLD = register("wet_ingot_mold", "Wet Clay Ingot Mold");
		DRY_INGOT_MOLD = register("dry_ingot_mold", "Dry Clay Ingot Mold");

		WET_PICKAXE_MOLD = register("wet_pickaxe_mold", "Wet Clay Pickaxe Head Mold");
		DRY_PICKAXE_MOLD = register("dry_pickaxe_mold", "Dry Clay Pickaxe Head Mold");

		WET_AXE_MOLD = register("wet_axe_mold", "Wet Clay Axe Head Mold");
		DRY_AXE_MOLD = register("dry_axe_mold", "Dry Clay Axe Head Mold");

		WET_HAMMER_MOLD = register("wet_hammer_mold", "Wet Clay Hammer Head Mold");
		DRY_HAMMER_MOLD = register("dry_hammer_mold", "Dry Clay Hammer Head Mold");

		WET_SHOVEL_MOLD = register("wet_shovel_mold", "Wet Clay Shovel Head Mold");
		DRY_SHOVEL_MOLD = register("dry_shovel_mold", "Dry Clay Shovel Head Mold");

		WET_HOE_MOLD = register("wet_hoe_mold", "Wet Clay Hoe Head Mold");
		DRY_HOE_MOLD = register("dry_hoe_mold", "Dry Clay Hoe Head Mold");

		WET_SWORD_MOLD = register("wet_sword_mold", "Wet Clay Sword Blade Mold");
		DRY_SWORD_MOLD = register("dry_sword_mold", "Dry Clay Sword Blade Mold");

		WET_SAW_MOLD = register("wet_saw_mold", "Wet Clay Saw Blade Mold");
		DRY_SAW_MOLD = register("dry_saw_mold", "Dry Clay Saw Blade Mold");

		WET_FIREBRICK = register("wet_firebrick", "Wet Firebrick");
		DRY_FIREBRICK = register("dry_firebrick", "Dry Firebrick");

		FIRE_CLAY_BALL = register("fire_clay_ball", "Fire Clay Ball");
		STRAW_BUNDLE = register("straw_bundle", "Bundle of Straw");
	}

	/**
	 * 使用同名陶器贴图注册物品
	 *
	 * @param path 物品路径
	 * @param name 英文名称
	 * @return 已注册的物品条目
	 */
	private static ItemEntry<BasicItem> register(String path, String name) {
		return EtApis.REGISTRATE.item(path, BasicItem::new)
				.model(ItemModelGen.generated("item/pottery/" + path))
				.tab(EtCreativeTabs.MAIN.getKey())
				.lang(name)
				.register();
	}

	public static void init() {
	}
}