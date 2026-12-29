package cn.erhio.unlit_stellaris.common.register.item;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.common.item.tool.CeramicPotItem;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import com.tterrag.registrate.util.entry.ItemEntry;

/**
 * 黏土塑形, 晾晒和烧陶材料的注册入口
 */
public class StPotteryItems {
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

	/**
	 * 陶罐
	 */
	public static final ItemEntry<CeramicPotItem> CERAMIC_POT;

	/**
     * 灰釉
     */
	public static final ItemEntry<BasicItem> ASH_GLAZE;

	/**
     * 已上釉的陶罐
     */
	public static final ItemEntry<BasicItem> COATED_POT;

	/**
     * 复烧后的釉陶罐
     */
	public static final ItemEntry<CeramicPotItem> GLAZED_POT;

	/**
	 * 陶坩埚
	 */
	public static final ItemEntry<BasicItem> FIRED_CRUCIBLE;

	/**
	 * 陶鼓风管
	 */
	public static final ItemEntry<BasicItem> FIRED_TUYERE;

	/**
	 * 陶制锭模
	 */
	public static final ItemEntry<BasicItem> FIRED_INGOT_MOLD;

	/**
	 * 陶制镐头模
	 */
	public static final ItemEntry<BasicItem> FIRED_PICKAXE_MOLD;

	/**
	 * 陶制斧头模
	 */
	public static final ItemEntry<BasicItem> FIRED_AXE_MOLD;

	/**
	 * 陶制锤头模
	 */
	public static final ItemEntry<BasicItem> FIRED_HAMMER_MOLD;

	/**
	 * 陶制铲头模
	 */
	public static final ItemEntry<BasicItem> FIRED_SHOVEL_MOLD;

	/**
	 * 陶制锄头模
	 */
	public static final ItemEntry<BasicItem> FIRED_HOE_MOLD;

	/**
	 * 陶制剑刃模
	 */
	public static final ItemEntry<BasicItem> FIRED_SWORD_MOLD;

	/**
	 * 陶制锯片模
	 */
	public static final ItemEntry<BasicItem> FIRED_SAW_MOLD;

	/**
	 * 耐火泥砖
	 */
	public static final ItemEntry<BasicItem> FIRED_FIREBRICK;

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

		CERAMIC_POT = StApis.REGISTRATE.item("ceramic_pot", CeramicPotItem::new)
				.model(ItemModelGen.generated("item/pottery/dry_pot"))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Ceramic Pot")
				.register();

		ASH_GLAZE = register("ash_glaze", "Ash Glaze");
		COATED_POT = register("coated_pot", "Glaze-Coated Pot");
		GLAZED_POT = StApis.REGISTRATE.item("glazed_pot", CeramicPotItem::new)
				.model(ItemModelGen.generated("item/pottery/glazed_pot"))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang("Glazed Pot")
				.register();

		FIRED_CRUCIBLE = fired("ceramic_crucible", "Ceramic Crucible", DRY_CRUCIBLE);
		FIRED_TUYERE = fired("ceramic_tuyere", "Ceramic Tuyere", DRY_TUYERE);
		FIRED_INGOT_MOLD = fired("ceramic_ingot_mold", "Ceramic Ingot Mold", DRY_INGOT_MOLD);
		FIRED_PICKAXE_MOLD = fired("ceramic_pickaxe_mold", "Ceramic Pickaxe Head Mold", DRY_PICKAXE_MOLD);
		FIRED_AXE_MOLD = fired("ceramic_axe_mold", "Ceramic Axe Head Mold", DRY_AXE_MOLD);
		FIRED_HAMMER_MOLD = fired("ceramic_hammer_mold", "Ceramic Hammer Head Mold", DRY_HAMMER_MOLD);
		FIRED_SHOVEL_MOLD = fired("ceramic_shovel_mold", "Ceramic Shovel Head Mold", DRY_SHOVEL_MOLD);
		FIRED_HOE_MOLD = fired("ceramic_hoe_mold", "Ceramic Hoe Head Mold", DRY_HOE_MOLD);
		FIRED_SWORD_MOLD = fired("ceramic_sword_mold", "Ceramic Sword Blade Mold", DRY_SWORD_MOLD);
		FIRED_SAW_MOLD = fired("ceramic_saw_mold", "Ceramic Saw Blade Mold", DRY_SAW_MOLD);
		FIRED_FIREBRICK = fired("firebrick", "Firebrick", DRY_FIREBRICK);
	}

	/**
	 * 使用同名陶器贴图注册物品
	 *
	 * @param path 物品路径
	 * @param name 英文名称
	 * @return 已注册的物品条目
	 */
	private static ItemEntry<BasicItem> register(String path, String name) {
		return StApis.REGISTRATE.item(path, BasicItem::new)
				.model(ItemModelGen.generated("item/pottery/" + path))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang(name)
				.register();
	}

	/**
	 * 沿用干坯轮廓, 以赤陶色区分烧成品
	 */
	private static ItemEntry<BasicItem> fired(String path, String name, ItemEntry<BasicItem> dry) {
		return StApis.REGISTRATE.item(path, BasicItem::new)
				.model(ItemModelGen.generated("item/pottery/" + dry.getId().getPath()))
				.color(() -> {
					return () -> {
						return (stack, layer) -> {
							return 0xFFFF9672;
						};
					};
				})
				.tab(StCreativeTabs.MAIN.getKey())
				.lang(name)
				.register();
	}

	/**
	 * 触发陶器物品注册
	 */
	public static void init() {
	}
}