package cn.erhio.unlit_stellaris.common.register.item;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import com.tterrag.registrate.util.entry.ItemEntry;

/**
 * 制革, 浸取与矿料加工
 */
public class StProcessingItems {
	/**
	 * 纤维筛
	 */
	public static final ItemEntry<BasicItem> FIBER_SIEVE = tool("fiber_sieve", "Fiber Sieve", 32);

	/**
	 * 骨针
	 */
	public static final ItemEntry<BasicItem> BONE_NEEDLE = tool("bone_needle", "Bone Needle", 16);

	/**
	 * 树皮
	 */
	public static final ItemEntry<BasicItem> BARK = material("bark", "Bark");

	/**
	 * 碎树皮
	 */
	public static final ItemEntry<BasicItem> GROUND_BARK = material("ground_bark", "Ground Bark");

	/**
	 * 细草木灰
	 */
	public static final ItemEntry<BasicItem> FINE_ASH = material("fine_ash", "Fine Wood Ash");

	/**
	 * 炭屑
	 */
	public static final ItemEntry<BasicItem> CHARCOAL_BITS = material("charcoal_bits", "Charcoal Bits");

	/**
	 * 灰渣
	 */
	public static final ItemEntry<BasicItem> ASH_RESIDUE = material("ash_residue", "Ash Residue");

	/**
	 * 去肉兽皮
	 */
	public static final ItemEntry<BasicItem> FLESHED_HIDE = material("fleshed_hide", "Fleshed Hide");

	/**
	 * 动物脂肪
	 */
	public static final ItemEntry<BasicItem> ANIMAL_FAT = material("animal_fat", "Animal Fat");

	/**
	 * 脱毛兽皮
	 */
	public static final ItemEntry<BasicItem> DEHAIRED_HIDE = material("dehaired_hide", "Dehaired Hide");

	/**
	 * 动物毛
	 */
	public static final ItemEntry<BasicItem> ANIMAL_HAIR = material("animal_hair", "Animal Hair");

	/**
	 * 洁净兽皮
	 */
	public static final ItemEntry<BasicItem> CLEAN_HIDE = material("clean_hide", "Clean Hide");

	/**
	 * 废树皮
	 */
	public static final ItemEntry<BasicItem> SPENT_BARK = material("spent_bark", "Spent Bark");

	/**
	 * 鞣制兽皮
	 */
	public static final ItemEntry<BasicItem> TANNED_HIDE = material("tanned_hide", "Tanned Hide");

	/**
	 * 干鞣制兽皮
	 */
	public static final ItemEntry<BasicItem> DRY_HIDE = material("dry_hide", "Dried Tanned Hide");

	/**
	 * 皮革条
	 */
	public static final ItemEntry<BasicItem> LEATHER_STRIP = material("leather_strip", "Leather Strip");

	/**
	 * 风箱皮囊
	 */
	public static final ItemEntry<BasicItem> BELLOWS_BAG = material("bellows_bag", "Bellows Bag");

	/**
	 * 粗钾碱
	 */
	public static final ItemEntry<BasicItem> CRUDE_POTASH = material("crude_potash", "Crude Potash");

	/**
	 * 碎铜矿
	 */
	public static final ItemEntry<BasicItem> CRUSHED_COPPER = material("crushed_copper", "Crushed Copper Ore");

	/**
	 * 碎锡矿
	 */
	public static final ItemEntry<BasicItem> CRUSHED_TIN = material("crushed_tin", "Crushed Tin Ore");

	/**
	 * 注册中间材料
	 */
	private static ItemEntry<BasicItem> material(String id, String name) {
		return StApis.REGISTRATE.item(id, BasicItem::new)
				.model(ItemModelGen.generated("item/processing/" + id))
				.tab(StCreativeTabs.MAIN.getKey())
				.lang(name)
				.register();
	}

	/**
	 * 筛和针按加工次数消耗耐久
	 */
	private static ItemEntry<BasicItem> tool(String id, String name, int uses) {
		return StApis.REGISTRATE.<BasicItem>item(id, ProcessingTool::new)
				.properties((properties) -> {
					return properties.durability(uses);
				})
				.model(ItemModelGen.generated("item/processing/" + id))
				.tab(StCreativeTabs.TOOLS.getKey())
				.lang(name)
				.register();
	}

	/**
	 * 触发加工材料注册
	 */
	public static void init() {
	}
}