package cn.erhio.unlit_stellaris.common.register.item;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.api.client.model.ItemModelGen;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;

/**
 * 食物的注册入口
 */
public class StFoods {
	/**
	 * 生羊肉片
	 */
	public static final ItemEntry<BasicItem> MUTTON_SLICE;

	/**
	 * 烤羊肉片
	 */
	public static final ItemEntry<BasicItem> COOKED_MUTTON_SLICE;

	/**
	 * 生牛肉片
	 */
	public static final ItemEntry<BasicItem> BEEF_SLICE;

	/**
	 * 烤牛肉片
	 */
	public static final ItemEntry<BasicItem> COOKED_BEEF_SLICE;

	/**
	 * 生猪肉片
	 */
	public static final ItemEntry<BasicItem> PORKCHOP_SLICE;

	/**
	 * 烤猪肉片
	 */
	public static final ItemEntry<BasicItem> COOKED_PORKCHOP_SLICE;

	/**
	 * 生鸡肉片
	 */
	public static final ItemEntry<BasicItem> CHICKEN_SLICE;

	/**
	 * 烤鸡肉片
	 */
	public static final ItemEntry<BasicItem> COOKED_CHICKEN_SLICE;

	/**
	 * 生兔肉片
	 */
	public static final ItemEntry<BasicItem> RABBIT_SLICE;

	/**
	 * 烤兔肉片
	 */
	public static final ItemEntry<BasicItem> COOKED_RABBIT_SLICE;

	/**
	 * 回南天特产
	 */
	public static final ItemEntry<BasicItem> MONSOON_DELIGHT;

	/**
     * 炭香窑鸡
     */
	public static final ItemEntry<BasicItem> CHARCOAL_ROASTED_CHICKEN;

	static {
		// 生羊肉片
		MUTTON_SLICE = registerSlice("mutton_slice", Foods.MUTTON)
				.lang("Raw Mutton Slice")
				.register();

		// 烤羊肉片
		COOKED_MUTTON_SLICE = registerSlice("cooked_mutton_slice", Foods.COOKED_MUTTON)
				.lang("Cooked Mutton Slice")
				.register();

		// 生牛肉片
		BEEF_SLICE = registerSlice("beef_slice", Foods.BEEF)
				.lang("Raw Beef Slice")
				.register();

		// 烤牛肉片
		COOKED_BEEF_SLICE = registerSlice("cooked_beef_slice", Foods.COOKED_BEEF)
				.lang("Cooked Beef Slice")
				.register();

		// 生猪肉片
		PORKCHOP_SLICE = registerSlice("porkchop_slice", Foods.PORKCHOP)
				.lang("Raw Pork Slice")
				.register();

		// 烤猪肉片
		COOKED_PORKCHOP_SLICE = registerSlice("cooked_porkchop_slice", Foods.COOKED_PORKCHOP)
				.lang("Cooked Pork Slice")
				.register();

		// 生鸡肉片
		CHICKEN_SLICE = registerSlice("chicken_slice", Foods.CHICKEN)
				.lang("Raw Chicken Slice")
				.register();

		// 烤鸡肉片
		COOKED_CHICKEN_SLICE = registerSlice("cooked_chicken_slice", Foods.COOKED_CHICKEN)
				.lang("Cooked Chicken Slice")
				.register();

		// 生兔肉片
		RABBIT_SLICE = registerSlice("rabbit_slice", Foods.RABBIT)
				.lang("Raw Rabbit Slice")
				.register();

		// 烤兔肉片
		COOKED_RABBIT_SLICE = registerSlice("cooked_rabbit_slice", Foods.COOKED_RABBIT)
				.lang("Cooked Rabbit Slice")
				.register();

		// 炭香窑鸡
		CHARCOAL_ROASTED_CHICKEN = StApis.REGISTRATE.item("charcoal_roasted_chicken", BasicItem::new)
				.model(ItemModelGen.generated("item/food/charcoal_roasted_chicken"))
				.properties((properties) -> {
					return properties.food(new FoodProperties.Builder()
							.nutrition(10)
							.saturationModifier(0.6F)
							.build());
				})
				.tab(StCreativeTabs.FOOD.getKey())
				.lang("Charcoal-Roasted Chicken")
				.register();

		// 回南天特产
		MONSOON_DELIGHT = StApis.REGISTRATE.item("monsoon_delight", BasicItem::new)
				.model(ItemModelGen.generated("item/food/monsoon_delight"))
				.properties((properties) -> {
					return properties.food(new FoodProperties.Builder()
							.nutrition(2)
							.saturationModifier(0.1F)
							.effect(new MobEffectInstance(MobEffects.POISON, 200), 1.0F)
							.build());
				})
				.tab(StCreativeTabs.FOOD.getKey())
				.lang("Monsoon Delight")
				.register();
	}

	/**
	 * 减半原版肉的营养值, 饱和度和进食时长, 保留食用效果
	 *
	 * @param path 肉片的物品注册路径
	 * @param meat 对应整块肉的食物属性
	 * @return 已设置模型, 食物属性和创造模式分页的物品构建器
	 */
	private static ItemBuilder<BasicItem, ?> registerSlice(String path, FoodProperties meat) {
		// 饥饿值只接受整数, 向下取整以免切片额外产生食物收益.
		FoodProperties slice = new FoodProperties(
				meat.nutrition() / 2,
				meat.saturation() / 2,
				meat.canAlwaysEat(),
				meat.eatSeconds() / 2,
				meat.usingConvertsTo(),
				meat.effects()
		);

		return StApis.REGISTRATE.item(path, BasicItem::new)
				.model(ItemModelGen.generated("item/food/" + path))
				.properties((properties) -> {
					return properties.food(slice);
				})
				.tab(StCreativeTabs.FOOD.getKey());
	}

	/**
	 * 触发肉片和回南天特产的注册
	 */
	public static void init() {
	}
}