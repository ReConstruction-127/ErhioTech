package cn.erhio.erhiotech.common.register.item;

import cn.erhio.erhiotech.api.EtApis;
import cn.erhio.erhiotech.api.client.model.ItemModelGen;
import cn.erhio.erhiotech.api.item.BasicItem;
import cn.erhio.erhiotech.common.item.tool.flint.FlintAxeItem;
import cn.erhio.erhiotech.common.item.tool.flint.FlintKnifeItem;
import cn.erhio.erhiotech.common.register.EtCreativeTabs;
import cn.erhio.erhiotech.common.register.EtToolTiers;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.world.item.*;

import java.util.List;
import java.util.function.BiFunction;

/**
 * 石制工具, 燧石工具和钻木取火器的注册入口
 */
public class EtTools {
	/**
	 * 从创造模式物品栏和配方查看器隐藏的原版木质与石质工具
	 */
	public static final List<Item> HIDDEN_VANILLA_TOOLS = List.of(
			Items.WOODEN_AXE,
			Items.WOODEN_HOE,
			Items.WOODEN_PICKAXE,
			Items.WOODEN_SHOVEL,
			Items.WOODEN_SWORD,
			Items.STONE_AXE,
			Items.STONE_HOE,
			Items.STONE_PICKAXE,
			Items.STONE_SHOVEL,
			Items.STONE_SWORD
	);

	/**
	 * 具有 100 点耐久的石锤
	 */
	public static final ItemEntry<DiggerItem> STONE_HAMMER;

	/**
	 * 可用于劈木板且会扣除耐久的石斧
	 */
	public static final ItemEntry<FlintAxeItem> STONE_AXE;

	/**
	 * 使用原版石质工具等级的石镐
	 */
	public static final ItemEntry<PickaxeItem> STONE_PICKAXE;

	/**
	 * 使用原版石质工具等级的石铲
	 */
	public static final ItemEntry<ShovelItem> STONE_SHOVEL;

	/**
	 * 使用原版石质工具等级的石锄
	 */
	public static final ItemEntry<HoeItem> STONE_HOE;

	/**
	 * 使用原版石质工具等级的石剑
	 */
	public static final ItemEntry<SwordItem> STONE_SWORD;

	/**
	 * 燧石小刀
	 */
	public static final ItemEntry<FlintKnifeItem> FLINT_KNIFE;

	/**
	 * 燧石斧
	 */
	public static final ItemEntry<FlintAxeItem> FLINT_AXE;

	/**
	 * 燧石镐
	 */
	public static final ItemEntry<PickaxeItem> FLINT_PICKAXE;

	/**
	 * 燧石铲
	 */
	public static final ItemEntry<ShovelItem> FLINT_SHOVEL;

	/**
	 * 钻木取火器
	 */
	public static final ItemEntry<FlintAndSteelItem> FIRE_DRILL;

	static {
		// 石制锤子
		STONE_HAMMER = EtApis.REGISTRATE.hammer("stone_hammer", 100)
				.color(EtToolHeads.STONE_COLOR)
				.lang("Stone Hammer")
				.register();

		// 石制斧头
		STONE_AXE = EtApis.REGISTRATE.axe("stone_axe", Tiers.STONE, FlintAxeItem::new)
				.color(EtToolHeads.STONE_COLOR)
				.lang("Stone Axe")
				.register();

		// 石制镐子
		STONE_PICKAXE = EtApis.REGISTRATE.pickaxe("stone_pickaxe", Tiers.STONE)
				.color(EtToolHeads.STONE_COLOR)
				.lang("Stone Pickaxe")
				.register();

		// 石制铲子
		STONE_SHOVEL = EtApis.REGISTRATE.shovel("stone_shovel", Tiers.STONE)
				.color(EtToolHeads.STONE_COLOR)
				.lang("Stone Shovel")
				.register();

		// 石制锄头
		STONE_HOE = EtApis.REGISTRATE.hoe("stone_hoe", Tiers.STONE)
				.color(EtToolHeads.STONE_COLOR)
				.lang("Stone Hoe")
				.register();

		// 石制剑
		STONE_SWORD = EtApis.REGISTRATE.sword("stone_sword", Tiers.STONE)
				.color(EtToolHeads.STONE_COLOR)
				.lang("Stone Sword")
				.register();

		// 燧石小刀
		FLINT_KNIFE = flintTool("flint_knife", FlintKnifeItem::new, 2.0F, -1.8F)
				.lang("Flint Knife")
				.register();

		// 燧石斧头
		FLINT_AXE = flintTool("flint_axe", FlintAxeItem::new, 5.0F, -3.2F)
				.lang("Flint Axe")
				.register();

		// 燧石镐子
		FLINT_PICKAXE = flintTool("flint_pickaxe", PickaxeItem::new, 1.0F, -2.8F)
				.lang("Flint Pickaxe")
				.register();

		// 燧石铲子
		FLINT_SHOVEL = flintTool("flint_shovel", ShovelItem::new, 1.5F, -3.0F)
				.lang("Flint Shovel")
				.register();

		// 钻木取火器
		FIRE_DRILL = EtApis.REGISTRATE.item("fire_drill", FlintAndSteelItem::new)
				.model(ItemModelGen.handheld("item/tool/fire_drill"))
				.properties((properties) -> {
					return properties.durability(8);
				})
				.tab(EtCreativeTabs.TOOLS.getKey())
				.lang("Fire Drill")
				.register();
	}

	/**
	 * 使用统一的燧石工具等级配置手持模型和攻击属性
	 *
	 * @param <T>     要创建的挖掘工具类型
	 * @param path    物品注册路径, 也用于查找手持模型
	 * @param factory 接收工具等级和物品属性的构造函数
	 * @param damage  攻击伤害修正值
	 * @param speed   攻击速度修正值
	 * @return 尚未完成注册的工具物品构建器
	 */
	private static <T extends DiggerItem> ItemBuilder<T, ?> flintTool(
			String path,
			BiFunction<Tier, Item.Properties, T> factory,
			float damage,
			float speed
	) {
		return EtApis.REGISTRATE.item(path, (properties) -> {
					return factory.apply(EtToolTiers.FLINT, properties);
				})
				.model(ItemModelGen.handheld("item/tool/" + path))
				.properties((properties) -> {
					return properties.attributes(DiggerItem.createAttributes(EtToolTiers.FLINT, damage, speed));
				})
				.tab(EtCreativeTabs.TOOLS.getKey());
	}

	/**
	 * 触发石制工具, 燧石工具和钻木取火器的注册
	 */
	public static void init() {
	}
}
