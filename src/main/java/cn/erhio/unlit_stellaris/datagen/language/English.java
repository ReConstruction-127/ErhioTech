package cn.erhio.unlit_stellaris.datagen.language;

import cn.erhio.unlit_stellaris.api.client.lang.StTranKeys;
import cn.erhio.unlit_stellaris.api.client.lang.EnglishLangProvider;
import cn.erhio.unlit_stellaris.api.register.builder.item.tool.ToolType;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import cn.erhio.unlit_stellaris.common.register.multiblock.StMultiblocks;
import cn.erhio.unlit_stellaris.common.register.multiblock.StPorts;
import cn.erhio.unlit_stellaris.tags.StBlockTags;
import cn.erhio.unlit_stellaris.tags.StItemTags;
import cn.erhio.unlit_stellaris.tags.StMaterialTags;
import cn.erhio.unlit_stellaris.tags.StToolTags;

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
		provider.add("processing.unlit_stellaris.main", "Main");
		provider.add("processing.unlit_stellaris.off", "Off");
		provider.add("processing.unlit_stellaris.hold_main", "Hold in your main hand");
		provider.add("processing.unlit_stellaris.hold_off", "Hold in your off hand");
		provider.add("processing.unlit_stellaris.add", "Add");
		provider.add("processing.unlit_stellaris.mix", "Mix");
		provider.add("processing.unlit_stellaris.soak", "Soak");
		provider.add("processing.unlit_stellaris.filter", "Sift");
		provider.add("processing.unlit_stellaris.collect", "Take");
		provider.add("processing.unlit_stellaris.take", "Result");
		provider.add("processing.unlit_stellaris.drain", "Drain");
		provider.add("processing.unlit_stellaris.scoop", "Scoop from the trough with an empty bucket");
		provider.add("processing.unlit_stellaris.keep", "Keep");
		provider.add("processing.unlit_stellaris.pot", "Fill");
		provider.add("processing.unlit_stellaris.boil", "Boil");
		provider.add("processing.unlit_stellaris.strip", "Strip");
		provider.add("processing.unlit_stellaris.stone", "Use");
		provider.add("processing.unlit_stellaris.water", "Water");
		provider.add("processing.unlit_stellaris.lye", "Lye");
		provider.add("processing.unlit_stellaris.tannin", "Tannin");
		provider.add("processing.unlit_stellaris.spent_lye", "Waste");
		provider.add("processing.unlit_stellaris.spent_tannin", "Waste");
		provider.add("processing.unlit_stellaris.dirty_water", "Waste");
		provider.add("processing.unlit_stellaris.title", "Hand and Trough Processing");
		provider.add("config.jade.plugin_unlit_stellaris.wooden_trough", "Wooden Trough");
		provider.add("trough.unlit_stellaris.boil", "Boiling time left: %s s");
		provider.add("trough.unlit_stellaris.gravel", "Gravel soak pit %s/4");
		provider.add("trough.unlit_stellaris.take", "Collect %s with an empty hand");
		provider.add("trough.unlit_stellaris.filter", "Filter with %s");
		provider.add("trough.unlit_stellaris.empty", "Empty · Add water with a bucket or pot");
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
		provider.addCreativeTab(StCreativeTabs.MAIN, "To the Unlit Stellaris");
		provider.addCreativeTab(StCreativeTabs.TOOLS, "To the Unlit Stellaris - Tools");
		provider.addCreativeTab(StCreativeTabs.ARCHITECTURES, "To the Unlit Stellaris - Building Blocks");
		provider.addCreativeTab(StCreativeTabs.FOOD, "To the Unlit Stellaris - Food");
		provider.addCreativeTab(StCreativeTabs.FUNCTIONAL, "To the Unlit Stellaris - Functional Blocks");
		provider.addCreativeTab(StCreativeTabs.MACHINES, "To the Unlit Stellaris - Machines");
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
	}

	/**
	 * 添加 Jade 配置项名称
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addJade(EnglishLangProvider provider) {
		provider.add(StTranKeys.JADE_PLUGIN + ".pit_kiln", "Pit Kiln");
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
		provider.add(StTranKeys.langKey("campfire", "ash"), "Wood ash %s/%s");
		provider.add(StTranKeys.langKey("campfire", "collect"), "Sneak and right-click with an empty hand to collect");
		provider.add(StTranKeys.MESSAGE_NEEDS_FUEL, "Add fuel before relighting the campfire.");
		provider.add(StTranKeys.MESSAGE_TOO_HOT, "This fluid is too HOT!");
	}

	/**
	 * 添加石器打制界面与 JEI 提示
	 *
	 * @param provider 英文语言文件生成器
	 */
	private static void addKnapping(EnglishLangProvider provider) {
		provider.add(StTranKeys.langKey("knapping", "title"), "Stone Knapping");
		provider.add(StTranKeys.langKey("knapping", "left"), "Cells left: %s");
		provider.add(StTranKeys.langKey("knapping", "tolerance"), "Mistakes left: %s");
		provider.add(StTranKeys.langKey("knapping", "hint"), "Left-click gray cells from the outside in.");
		provider.add(StTranKeys.langKey("knapping", "preview"), "First hit uses materials. Leaving breaks the blank.");
		provider.add(StTranKeys.langKey("knapping", "exit"), "Leaving now will destroy the blank.");
		provider.add(StTranKeys.langKey("knapping", "shortage"), "Not enough materials or wrong tool.");
		provider.add(StTranKeys.langKey("knapping", "crack"), "Cracked! Hit gold again and the blank breaks.");
		provider.add(StTranKeys.langKey("knapping", "broken"), "The blank broke. Strike only the gray cells.");
		provider.add(StTranKeys.langKey("knapping", "jei"), "Sneak + right-click rock top");
	}

	/**
	 * 添加坑窑状态与整窑用料提示
	 */
	private static void addPitKiln(EnglishLangProvider provider) {
		provider.add(StTranKeys.langKey("pit_kiln", "contents"), "Pieces %s/%s  Bedding %s/%s  Fuel %s/%s");
		provider.add(StTranKeys.langKey("pit_kiln", "missing"), "Missing batch. Sneak and right-click empty-handed to unload.");
		provider.add(StTranKeys.langKey("pit_kiln", "ready"), "Ready to light");
		provider.add(StTranKeys.langKey("pit_kiln", "finished"), "%s fired. Right-click with an empty hand.");
		provider.add(StTranKeys.langKey("pit_kiln", "batch"), "1–%s · %s s · %s °C");
	}
}