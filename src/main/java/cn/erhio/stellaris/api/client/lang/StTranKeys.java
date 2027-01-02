package cn.erhio.stellaris.api.client.lang;

import cn.erhio.stellaris.UnlitStellaris;
import net.minecraft.resources.ResourceLocation;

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
			JADE_DRYING_RACK,
			JADE_PIT_KILN,
			JADE_WOODEN_BARREL,
			JADE_WOODEN_TROUGH;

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

	public static final String
			PROCESSING_MAIN,
			PROCESSING_OFF,
			PROCESSING_DROP_TROUGH,
			PROCESSING_HOLD_MAIN,
			PROCESSING_HOLD_OFF,
			PROCESSING_ADD,
			PROCESSING_MIX,
			PROCESSING_SOAK,
			PROCESSING_FILTER,
			PROCESSING_COLLECT,
			PROCESSING_TAKE,
			PROCESSING_POT,
			PROCESSING_BOIL,
			PROCESSING_STRIP,
			PROCESSING_STONE,
			PROCESSING_FLUID,
			PROCESSING_WATER,
			PROCESSING_LYE,
			PROCESSING_TANNIN,
			PROCESSING_SPENT_LYE,
			PROCESSING_SPENT_TANNIN,
			PROCESSING_DIRTY_WATER,
			PROCESSING_TITLE;

	public static final String
			TROUGH_BOIL,
			TROUGH_GRAVEL,
			TROUGH_TAKE,
			TROUGH_FILTER,
			TROUGH_EMPTY;

	public static final String
			JEI_REQUIRES_FUEL,
			FAILURE_MISSING_FUEL;

	public static final String
			CAMPFIRE_ASH,
			CAMPFIRE_COLLECT;

	public static final String
			KNAPPING_TITLE,
			KNAPPING_LEFT,
			KNAPPING_TOLERANCE,
			KNAPPING_HINT,
			KNAPPING_PREVIEW,
			KNAPPING_EXIT,
			KNAPPING_NO_MATERIAL,
			KNAPPING_SHORTAGE,
			KNAPPING_CRACK,
			KNAPPING_BROKEN,
			KNAPPING_JEI;

	public static final String
			PIT_SMELTING_HEAT,
			PIT_SMELTING_BLOW,
			PIT_SMELTING_LOSS,
			PIT_SMELTING_COLD_COPPER,
			PIT_SMELTING_COLD_TIN,
			PIT_SMELTING_COLD_BRONZE,
			PIT_SMELTING_COLD_OTHER,
			PIT_SMELTING_SPENT,
			PIT_SMELTING_JEI_TITLE,
			PIT_SMELTING_JEI_HOLD,
			PIT_SMELTING_JEI_THERMAL,
			PIT_SMELTING_JEI_BASE,
			PIT_SMELTING_JEI_TOP,
			PIT_SMELTING_JEI_FLINTS,
			PIT_SMELTING_PREP,
			PIT_SMELTING_READY,
			PIT_KILN_MISSING,
			PIT_KILN_BATCH;

	public static final String
			BARREL_SOAK_TIME,
			FERMENT_WARNING,
			FERMENT_PAUSED,
			FERMENT_TIME,
			FERMENT_READY,
			FERMENT_OPEN,
			FERMENT_CLOSED,
			FERMENT_BATCH,
			FERMENT_SEALED,
			BARREL_SOAK,
			FERMENT_FAIL;

	static {
		BARREL_SOAK_TIME = langKey("barrel", "soak_time");
		FERMENT_WARNING = langKey("fermentation", "warning");
		FERMENT_PAUSED = langKey("fermentation", "paused");
		FERMENT_TIME = langKey("fermentation", "time");
		FERMENT_READY = langKey("fermentation", "ready");
		FERMENT_OPEN = langKey("fermentation", "open");
		FERMENT_CLOSED = langKey("fermentation", "closed");
		FERMENT_BATCH = langKey("fermentation", "batch");
		FERMENT_SEALED = langKey("fermentation", "sealed");
		BARREL_SOAK = langKey("barrel", "soak");
		FERMENT_FAIL = langKey("fermentation", "fail");

		MAIN_TAB = setCreativeTabKey("main");
		TOOLS_TAB = setCreativeTabKey("tools");
		ARCHITECTURE_TAB = setCreativeTabKey("architecture");
		FOOD_TAB = setCreativeTabKey("food");
		FUNCTIONAL_TAB = setCreativeTabKey("functional");
		MACHINE_TAB = setCreativeTabKey("machines");

		JADE_PLUGIN = String.format("config.jade.plugin_%s", UnlitStellaris.MODID);
		JADE_CAMPFIRE_TIME = String.format("%s.campfire_time", JADE_PLUGIN);
		JADE_DRYING_RACK = String.format("%s.drying_rack", JADE_PLUGIN);

		JADE_PIT_KILN = JADE_PLUGIN + ".pit_kiln";
		JADE_WOODEN_TROUGH = JADE_PLUGIN + ".wooden_trough";
		JADE_WOODEN_BARREL = JADE_PLUGIN + ".wooden_barrel";

		TOOLTIP_BURN_REMAINING = langKey("tooltip", "burn_remaining");
		TOOLTIP_BURN_AVAILABLE = langKey("tooltip", "burn_available");
		TOOLTIP_DRYING_SECONDS = langKey("tooltip", "drying_seconds");
		TOOLTIP_DRYING_MOLDING = langKey("tooltip", "drying_molding");

		MESSAGE_NEEDS_FUEL = langKey("message", "needs_fuel");
		MESSAGE_TOO_HOT = langKey("message", "too_hot");

		TOOLTIP_MAX_TEMPERATURE = langKey("tooltip", "maxTemperature");

		PROCESSING_MAIN = processing("main");
		PROCESSING_OFF = processing("off");
		PROCESSING_DROP_TROUGH = processing("drop_trough");
		PROCESSING_HOLD_MAIN = processing("hold_main");
		PROCESSING_HOLD_OFF = processing("hold_off");
		PROCESSING_ADD = processing("add");
		PROCESSING_MIX = processing("mix");
		PROCESSING_SOAK = processing("soak");
		PROCESSING_FILTER = processing("filter");
		PROCESSING_COLLECT = processing("collect");
		PROCESSING_TAKE = processing("take");
		PROCESSING_POT = processing("pot");
		PROCESSING_BOIL = processing("boil");
		PROCESSING_STRIP = processing("strip");
		PROCESSING_STONE = processing("stone");
		PROCESSING_FLUID = processing("fluid");
		PROCESSING_WATER = processing("water");
		PROCESSING_LYE = processing("lye");
		PROCESSING_TANNIN = processing("tannin");
		PROCESSING_SPENT_LYE = processing("spent_lye");
		PROCESSING_SPENT_TANNIN = processing("spent_tannin");
		PROCESSING_DIRTY_WATER = processing("dirty_water");
		PROCESSING_TITLE = processing("title");

		TROUGH_BOIL = langKey("trough", "boil");
		TROUGH_GRAVEL = langKey("trough", "gravel");
		TROUGH_TAKE = langKey("trough", "take");
		TROUGH_FILTER = langKey("trough", "filter");
		TROUGH_EMPTY = langKey("trough", "empty");

		JEI_REQUIRES_FUEL = langKey("jei", "requires_fuel");
		FAILURE_MISSING_FUEL = langKey("failure", "missing_fuel");

		CAMPFIRE_ASH = langKey("campfire", "ash");
		CAMPFIRE_COLLECT = langKey("campfire", "collect");

		KNAPPING_TITLE = langKey("knapping", "title");
		KNAPPING_LEFT = langKey("knapping", "left");
		KNAPPING_TOLERANCE = langKey("knapping", "tolerance");
		KNAPPING_HINT = langKey("knapping", "hint");
		KNAPPING_PREVIEW = langKey("knapping", "preview");
		KNAPPING_EXIT = langKey("knapping", "exit");
		KNAPPING_NO_MATERIAL = langKey("knapping", "no_material");
		KNAPPING_SHORTAGE = langKey("knapping", "shortage");
		KNAPPING_CRACK = langKey("knapping", "crack");
		KNAPPING_BROKEN = langKey("knapping", "broken");
		KNAPPING_JEI = langKey("knapping", "jei");

		PIT_SMELTING_HEAT = langKey("pit_smelting", "heat");
		PIT_SMELTING_BLOW = langKey("pit_smelting", "blow");
		PIT_SMELTING_LOSS = langKey("pit_smelting", "loss");
		PIT_SMELTING_COLD_COPPER = langKey("pit_smelting", "cold_copper");
		PIT_SMELTING_COLD_TIN = langKey("pit_smelting", "cold_tin");
		PIT_SMELTING_COLD_OTHER = langKey("pit_smelting", "cold_other");
		PIT_SMELTING_COLD_BRONZE = langKey("pit_smelting", "cold_bronze");
		PIT_SMELTING_SPENT = langKey("pit_smelting", "spent");
		PIT_SMELTING_JEI_TITLE = langKey("pit_smelting", "jei_title");
		PIT_SMELTING_JEI_HOLD = langKey("pit_smelting", "jei_hold");
		PIT_SMELTING_JEI_THERMAL = langKey("pit_smelting", "jei_thermal");
		PIT_SMELTING_JEI_BASE = langKey("pit_smelting", "jei_base");
		PIT_SMELTING_JEI_TOP = langKey("pit_smelting", "jei_top");
		PIT_SMELTING_JEI_FLINTS = langKey("pit_smelting", "jei_flints");
		PIT_SMELTING_PREP = langKey("pit_smelting", "prep");
		PIT_SMELTING_READY = langKey("pit_smelting", "ready");
		PIT_KILN_MISSING = langKey("pit_kiln", "missing");
		PIT_KILN_BATCH = langKey("pit_kiln", "batch");
	}

	public static String processing(String path) {
		return langKey("processing", path);
	}

	public static String machine(ResourceLocation id) {
		return id.toLanguageKey("machine");
	}

	public static String recipePool(ResourceLocation id) {
		return id.toLanguageKey("recipe_pool");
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