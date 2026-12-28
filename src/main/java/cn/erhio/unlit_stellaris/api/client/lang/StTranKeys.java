package cn.erhio.unlit_stellaris.api.client.lang;

import cn.erhio.unlit_stellaris.UnlitStellaris;

public class StTranKeys {
	public static final String
			MAIN_TAB,
			TOOLS_TAB,
			ARCHITECTURE_TAB,
			FOOD_TAB,
			FUNCTIONAL_TAB,
			MACHINE_TAB;

	public static final String
			JADE_PLUGIN,
			JADE_CAMPFIRE_TIME,
			JADE_DRYING_RACK;

	public static final String
			TOOLTIP_BURN_REMAINING,
			TOOLTIP_BURN_AVAILABLE,
			TOOLTIP_DRYING_SECONDS,
			TOOLTIP_DRYING_MOLDING;

	public static final String
			MESSAGE_NEEDS_FUEL,
			MESSAGE_TOO_HOT;

	public static final String
			TOOLTIP_MAX_TEMPERATURE;

	static {
		MAIN_TAB = setCreativeTabKey("main");
		TOOLS_TAB = setCreativeTabKey("tools");
		ARCHITECTURE_TAB = setCreativeTabKey("architecture");
		FOOD_TAB = setCreativeTabKey("food");
		FUNCTIONAL_TAB = setCreativeTabKey("functional");
		MACHINE_TAB = setCreativeTabKey("machines");

		JADE_PLUGIN = String.format("config.jade.plugin_%s", UnlitStellaris.MODID);
		JADE_CAMPFIRE_TIME = String.format("%s.campfire_time", JADE_PLUGIN);
		JADE_DRYING_RACK = String.format("%s.drying_rack", JADE_PLUGIN);

		TOOLTIP_BURN_REMAINING = langKey("tooltip", "burn_remaining");
		TOOLTIP_BURN_AVAILABLE = langKey("tooltip", "burn_available");
		TOOLTIP_DRYING_SECONDS = langKey("tooltip", "drying_seconds");
		TOOLTIP_DRYING_MOLDING = langKey("tooltip", "drying_molding");

		MESSAGE_NEEDS_FUEL = langKey("message", "needs_fuel");
		MESSAGE_TOO_HOT = langKey("message", "too_hot");

		TOOLTIP_MAX_TEMPERATURE = langKey("tooltip", "maxTemperature");
	}

	/**
	 * 返回带模组 id 的类型语言键
	 *
	 * @param type 语言键类型
	 * @param key  语言键路径
	 * @return 完整语言键
	 */
	public static String langKey(String type, String key) {
		return String.format("%s.%s.%s", type, UnlitStellaris.MODID, key);
	}

	/**
	 * 返回创造模式标签页的语言键
	 *
	 * @param key 标签页标识
	 * @return 标签页语言键
	 */
	private static String setCreativeTabKey(String key) {
		return String.format("itemGroup.%s.%s", UnlitStellaris.MODID, key);
	}
}