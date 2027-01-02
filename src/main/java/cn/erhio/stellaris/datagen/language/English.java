package cn.erhio.stellaris.datagen.language;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.api.client.lang.EnglishLangProvider;
import cn.erhio.stellaris.api.register.builder.item.tool.ToolType;
import cn.erhio.stellaris.common.register.multiblock.StMultiblocks;
import cn.erhio.stellaris.common.register.multiblock.StPorts;
import cn.erhio.stellaris.tags.StBlockTags;
import cn.erhio.stellaris.tags.StItemTags;
import cn.erhio.stellaris.tags.StMaterialTags;
import cn.erhio.stellaris.tags.StToolTags;

/**
 * 英文语言文件生成器
 */
public class English {
	/**
	 * 添加翻译
	 *
	 * @param provider 英文语言文件生成器
	 */
	public static void addTranslations(EnglishLangProvider provider) {
		addMultiblock(provider);
		addMachine(provider);
		addCreativeTab(provider);
		addTag(provider);
		addJade(provider);
		provider.add(StTranKeys.PROCESSING_MAIN, "Main");
		provider.add(StTranKeys.PROCESSING_OFF, "Off");
		provider.add(StTranKeys.PROCESSING_DROP_TROUGH, "Drop into the wooden trough");
		provider.add(StTranKeys.PROCESSING_HOLD_MAIN, "Hold in your main hand");
		provider.add(StTranKeys.PROCESSING_HOLD_OFF, "Hold in your off hand");
		provider.add(StTranKeys.PROCESSING_ADD, "Add");
		provider.add(StTranKeys.PROCESSING_MIX, "Mix");
		provider.add(StTranKeys.PROCESSING_SOAK, "Soak");
		provider.add(StTranKeys.PROCESSING_FILTER, "Sift");
		provider.add(StTranKeys.PROCESSING_COLLECT, "Take");
		provider.add(StTranKeys.PROCESSING_TAKE, "Result");
		provider.add(StTranKeys.PROCESSING_POT, "Fill");
		provider.add(StTranKeys.PROCESSING_BOIL, "Boil");
		provider.add(StTranKeys.PROCESSING_STRIP, "Strip");
		provider.add(StTranKeys.PROCESSING_STONE, "Use");
		provider.add(StTranKeys.PROCESSING_FLUID, "Fluid");
		provider.add(StTranKeys.PROCESSING_WATER, "Water");
		provider.add(StTranKeys.PROCESSING_LYE, "Lye");
		provider.add(StTranKeys.PROCESSING_TANNIN, "Tannin");
		provider.add(StTranKeys.PROCESSING_SPENT_LYE, "Waste");
		provider.add(StTranKeys.PROCESSING_SPENT_TANNIN, "Waste");
		provider.add(StTranKeys.PROCESSING_DIRTY_WATER, "Waste");
		provider.add(StTranKeys.PROCESSING_TITLE, "Hand Processing and Soaking");
		provider.add(StTranKeys.JADE_WOODEN_BARREL, "Wooden Barrel");
		provider.add(StTranKeys.BARREL_SOAK_TIME, "Soaking · %s s left");
		provider.add(StTranKeys.FERMENT_WARNING, "Opening early spoils this batch");
		provider.add(StTranKeys.FERMENT_PAUSED, "Paused · %s s left");
		provider.add(StTranKeys.FERMENT_TIME, "Fermenting · %s s left");
		provider.add(StTranKeys.FERMENT_READY, "Ready · Open to collect");
		provider.add(StTranKeys.FERMENT_OPEN, "Open");
		provider.add(StTranKeys.FERMENT_CLOSED, "Closed");
		provider.add(StTranKeys.FERMENT_BATCH, "1–%s per batch · Per portion shown");
		provider.add(StTranKeys.FERMENT_SEALED, "Seal for %s s");
		provider.add(StTranKeys.BARREL_SOAK, "Soak %s s");
		provider.add(StTranKeys.FERMENT_FAIL, "Open early: %s");
		provider.add(StTranKeys.JADE_WOODEN_TROUGH, "Wooden Trough");
		provider.add(StTranKeys.TROUGH_BOIL, "Boiling time left: %s s");
		provider.add(StTranKeys.TROUGH_GRAVEL, "Gravel soak pit %s/4");
		provider.add(StTranKeys.TROUGH_TAKE, "Collect %s with an empty hand");
		provider.add(StTranKeys.TROUGH_FILTER, "Filter with %s");
		provider.add(StTranKeys.TROUGH_EMPTY, "Empty · Add water with a bucket or pot");
		addTooltip(provider);
		addMessage(provider);
		addKnapping(provider);
		addPitKiln(provider);
	}

	/**
	 * 添加多方块机器, 控制器和端口名称
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addMachine(EnglishLangProvider provider) {
		provider.addBlock(StPorts.COKE_OVEN_BUS.getBlock(), "Coke Oven Bin");
		provider.addBlock(StPorts.EARTH_KILN_BUS.getBlock(), "Earth Kiln Bin");
		provider.addBlock(StPorts.FUEL_INPUT_PORT.getBlock(), "Fuel Input Port");
		provider.add(StTranKeys.JEI_REQUIRES_FUEL, "Requires fuel");
		provider.add(StTranKeys.FAILURE_MISSING_FUEL, "Missing fuel");
	}

	/**
	 * 添加多方块机器与配方池名称
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addMultiblock(EnglishLangProvider provider) {
		provider.addMultiblock(StMultiblocks.COKE_OVEN, "Coke Oven");
		provider.addMultiblock(StMultiblocks.EARTH_KILN, "Earth Kiln");
	}

	/**
	 * 添加创造模式标签页名称
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addCreativeTab(EnglishLangProvider provider) {
		provider.add(StTranKeys.MAIN_TAB, "To the Unlit Stellaris");
		provider.add(StTranKeys.TOOLS_TAB, "To the Unlit Stellaris - Tools");
		provider.add(StTranKeys.ARCHITECTURE_TAB, "To the Unlit Stellaris - Building Blocks");
		provider.add(StTranKeys.FOOD_TAB, "To the Unlit Stellaris - Food");
		provider.add(StTranKeys.FUNCTIONAL_TAB, "To the Unlit Stellaris - Functional Blocks");
		provider.add(StTranKeys.MACHINE_TAB, "To the Unlit Stellaris - Machines");
	}

	/**
	 * 添加方块和物品标签名称
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addTag(EnglishLangProvider provider) {
		provider.add(StBlockTags.INCORRECT_FOR_FLINT_TOOL, "Blocks Flint Tools Cannot Harvest");
		provider.add(StMaterialTags.FLINTS, "Flints");
		provider.add(StToolTags.HAMMER, "Hammers");
		provider.add(StItemTags.HIDDEN_FROM_RECIPE_VIEWERS, "Hidden from Recipe Viewers");
		provider.add(StToolTags.PLANK_AXES, "Axes for Splitting Logs");
		provider.add(StToolTags.TOOL_HEADS, "Tool Heads");
		provider.add(ToolType.HAMMER.getHeadTag(), "Hammer Heads");
		provider.add(ToolType.AXE.getHeadTag(), "Axe Heads");
		provider.add(ToolType.PICKAXE.getHeadTag(), "Pickaxe Heads");
		provider.add(ToolType.SHOVEL.getHeadTag(), "Shovel Heads");
		provider.add(ToolType.HOE.getHeadTag(), "Hoe Heads");
		provider.add(ToolType.SWORD.getHeadTag(), "Sword Blades");
		provider.add(StItemTags.STONE_PIECES, "Stone Pieces");
		provider.add(StItemTags.PIT_SMELTING_FUELS, "Pit Smelting Fuels");
	}

	/**
	 * 添加 Jade 配置项名称
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addJade(EnglishLangProvider provider) {
		provider.add(StTranKeys.JADE_PIT_KILN, "Pit Kiln");
		provider.add(StTranKeys.JADE_PLUGIN, "To the Unlit Stellaris");
		provider.add(StTranKeys.JADE_CAMPFIRE_TIME, "Campfire Burn Time");
		provider.add(StTranKeys.JADE_DRYING_RACK, "Drying Rack");
	}

	/**
	 * 添加方块提示
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addTooltip(EnglishLangProvider provider) {
		provider.add(StTranKeys.TOOLTIP_BURN_REMAINING, "Burn time remaining: %s");
		provider.add(StTranKeys.TOOLTIP_BURN_AVAILABLE, "Available burn time: %s");
		provider.add(StTranKeys.TOOLTIP_DRYING_SECONDS, "%s s");
		provider.add(StTranKeys.TOOLTIP_DRYING_MOLDING, "Molds in: %s");
		provider.add(StTranKeys.TOOLTIP_MAX_TEMPERATURE, "Maximum Temperature Resistance: %s K");
	}

	/**
	 * 添加状态栏消息
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addMessage(EnglishLangProvider provider) {
		provider.add(StTranKeys.CAMPFIRE_ASH, "Limit %s");
		provider.add(StTranKeys.CAMPFIRE_COLLECT, "Sneak and right-click with an empty hand to collect");
		provider.add(StTranKeys.MESSAGE_NEEDS_FUEL, "Add fuel before relighting the campfire.");
		provider.add(StTranKeys.MESSAGE_TOO_HOT, "This fluid is too HOT!");
	}

	/**
	 * 添加石器打制界面与 JEI 提示
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addKnapping(EnglishLangProvider provider) {
		provider.add(StTranKeys.KNAPPING_TITLE, "Stone Knapping");
		provider.add(StTranKeys.KNAPPING_LEFT, "Cells left: %s");
		provider.add(StTranKeys.KNAPPING_TOLERANCE, "Mistakes left: %s");
		provider.add(StTranKeys.KNAPPING_HINT, "Left-click gray cells from the outside in.");
		provider.add(StTranKeys.KNAPPING_PREVIEW, "First hit uses materials. Leaving breaks the blank.");
		provider.add(StTranKeys.KNAPPING_EXIT, "Leaving now will destroy the blank.");
		provider.add(StTranKeys.KNAPPING_NO_MATERIAL, "Not enough stone · Gather more stone pieces");
		provider.add(StTranKeys.KNAPPING_SHORTAGE, "Not enough materials or wrong tool.");
		provider.add(StTranKeys.KNAPPING_CRACK, "Cracked! Hit gold again and the blank breaks.");
		provider.add(StTranKeys.KNAPPING_BROKEN, "The blank broke. Strike only the gray cells.");
		provider.add(StTranKeys.KNAPPING_JEI, "Sneak + right-click rock top");
	}

	/**
	 * 添加坑窑状态与整窑用料提示
	 */
	private static void addPitKiln(EnglishLangProvider provider) {
		provider.add(StTranKeys.PIT_SMELTING_HEAT, "%s °C · %s/%s s at %s °C");
		provider.add(StTranKeys.PIT_SMELTING_BLOW, "Hold use on the tuyere with an empty hand");
		provider.add(StTranKeys.PIT_SMELTING_LOSS, "Breaking the pit destroys the metal");
		provider.add(StTranKeys.PIT_SMELTING_COLD_COPPER, "Solidified copper · %s mB");
		provider.add(StTranKeys.PIT_SMELTING_COLD_TIN, "Solidified tin · %s mB");
		provider.add(StTranKeys.PIT_SMELTING_COLD_BRONZE, "Solidified bronze · %s mB");
		provider.add(StTranKeys.PIT_SMELTING_COLD_OTHER, "Solidified %2$s · %1$s mB");
		provider.add(StTranKeys.PIT_SMELTING_SPENT, "Out of charcoal. Break the pit to recover the ore.");
		provider.add(StTranKeys.PIT_SMELTING_JEI_TITLE, "Pit Smelting");
		provider.add(StTranKeys.PIT_SMELTING_JEI_HOLD, "Hold at %s °C for %s s");
		provider.add(StTranKeys.PIT_SMELTING_JEI_THERMAL, "Burn %s s · Freeze at %s °C");
		provider.add(StTranKeys.PIT_SMELTING_JEI_BASE, "Base fuel");
		provider.add(StTranKeys.PIT_SMELTING_JEI_TOP, "Top fuel");
		provider.add(StTranKeys.PIT_SMELTING_JEI_FLINTS, "Hold one flint in each hand");
		provider.add(StTranKeys.PIT_SMELTING_PREP, "1 fuel → crucible → ingredients → 3 fuel → tuyere");
		provider.add(StTranKeys.PIT_SMELTING_READY, "Ready to ignite");
		provider.add(StTranKeys.PIT_KILN_MISSING, "Missing batch. Sneak and right-click empty-handed to unload.");
		provider.add(StTranKeys.PIT_KILN_BATCH, "1–%s · %s s · %s °C");
	}
}