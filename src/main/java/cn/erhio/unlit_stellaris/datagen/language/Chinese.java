package cn.erhio.unlit_stellaris.datagen.language;

import cn.erhio.unlit_stellaris.api.client.lang.ChineseLangProvider;
import cn.erhio.unlit_stellaris.api.client.lang.StTranKeys;
import cn.erhio.unlit_stellaris.api.register.builder.block.architecture.ArchitectureEntry;
import cn.erhio.unlit_stellaris.api.register.builder.block.ore.OreEntry;
import cn.erhio.unlit_stellaris.api.register.builder.item.tool.ToolType;
import cn.erhio.unlit_stellaris.common.block.ore.OreBlock;
import cn.erhio.unlit_stellaris.common.register.StCreativeTabs;
import cn.erhio.unlit_stellaris.common.register.StFluids;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.common.register.block.ArchitectureBlocks;
import cn.erhio.unlit_stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.unlit_stellaris.common.register.block.OreBlocks;
import cn.erhio.unlit_stellaris.common.register.block.SurfaceBlocks;
import cn.erhio.unlit_stellaris.common.register.item.StFoods;
import cn.erhio.unlit_stellaris.common.register.item.StPieceItems;
import cn.erhio.unlit_stellaris.common.register.item.StPotteryItems;
import cn.erhio.unlit_stellaris.common.register.item.StProcessingItems;
import cn.erhio.unlit_stellaris.common.register.item.StToolHeads;
import cn.erhio.unlit_stellaris.common.register.item.StTools;
import cn.erhio.unlit_stellaris.common.register.multiblock.StMultiblocks;
import cn.erhio.unlit_stellaris.common.register.multiblock.StPorts;
import cn.erhio.unlit_stellaris.tags.StBlockTags;
import cn.erhio.unlit_stellaris.tags.StItemTags;
import cn.erhio.unlit_stellaris.tags.StMaterialTags;
import cn.erhio.unlit_stellaris.tags.StToolTags;
import com.tterrag.registrate.util.entry.BlockEntry;
import org.jetbrains.annotations.Nullable;

/**
 * 中文语言文件生成器
 */
public class Chinese {
	/**
	 * 添加翻译
	 *
	 * @param provider 中文语言文件生成器
	 */
	public static void addTranslations(ChineseLangProvider provider) {
		addItem(provider);
		addPottery(provider);
		addBlock(provider);
		addFluid(provider);
		addMultiblock(provider);
		addMachine(provider);
		addCreativeTab(provider);
		addTag(provider);
		addJade(provider);
		provider.add("processing.unlit_stellaris.main", "主手");
		provider.add("processing.unlit_stellaris.off", "副手");
		provider.add("processing.unlit_stellaris.hold_main", "放在主手");
		provider.add("processing.unlit_stellaris.hold_off", "放在副手");
		provider.add("processing.unlit_stellaris.add", "投料");
		provider.add("processing.unlit_stellaris.mix", "调制");
		provider.add("processing.unlit_stellaris.soak", "浸泡");
		provider.add("processing.unlit_stellaris.filter", "过滤");
		provider.add("processing.unlit_stellaris.collect", "空手取");
		provider.add("processing.unlit_stellaris.take", "得到");
		provider.add("processing.unlit_stellaris.drain", "舀出");
		provider.add("processing.unlit_stellaris.scoop", "用空桶舀取槽内液体");
		provider.add("processing.unlit_stellaris.keep", "留槽");
		provider.add("processing.unlit_stellaris.pot", "装罐");
		provider.add("processing.unlit_stellaris.boil", "煮干");
		provider.add("processing.unlit_stellaris.strip", "剥皮");
		provider.add("processing.unlit_stellaris.stone", "右击");
		provider.add("processing.unlit_stellaris.water", "清水");
		provider.add("processing.unlit_stellaris.lye", "碱液");
		provider.add("processing.unlit_stellaris.tannin", "鞣液");
		provider.add("processing.unlit_stellaris.spent_lye", "废碱水");
		provider.add("processing.unlit_stellaris.spent_tannin", "废鞣液");
		provider.add("processing.unlit_stellaris.dirty_water", "污水");
		provider.add("processing.unlit_stellaris.title", "手工与木槽加工");
		provider.add("config.jade.plugin_unlit_stellaris.wooden_trough", "木槽");
		provider.add("trough.unlit_stellaris.boil", "煮灰剩余 %s 秒");
		provider.add("trough.unlit_stellaris.gravel", "砂砾渗坑 %s/4");
		provider.add("trough.unlit_stellaris.take", "空手取出%s");
		provider.add("trough.unlit_stellaris.filter", "用%s过滤");
		provider.add("trough.unlit_stellaris.empty", "空槽 · 用水桶或装水的陶罐注水");
		addTooltip(provider);
		addMessage(provider);
		addKnapping(provider);
		addPitKiln(provider);
	}

	/**
	 * 添加物品名称
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addItem(ChineseLangProvider provider) {
		provider.addItem(StItems.PLANT_FIBER, "植物纤维");
		provider.addItem(StItems.WOOD_ASH, "草木灰");
		provider.addItem(StItems.RAW_HIDE, "生兽皮");
		provider.addItem(StProcessingItems.FIBER_SIEVE, "纤维筛");
		provider.addItem(StProcessingItems.BONE_NEEDLE, "骨针");
		provider.addItem(StProcessingItems.BARK, "树皮");
		provider.addItem(StProcessingItems.GROUND_BARK, "碎树皮");
		provider.addItem(StProcessingItems.FINE_ASH, "细草木灰");
		provider.addItem(StProcessingItems.CHARCOAL_BITS, "炭屑");
		provider.addItem(StProcessingItems.ASH_RESIDUE, "灰渣");
		provider.addItem(StProcessingItems.FLESHED_HIDE, "去肉兽皮");
		provider.addItem(StProcessingItems.ANIMAL_FAT, "动物脂肪");
		provider.addItem(StProcessingItems.DEHAIRED_HIDE, "脱毛兽皮");
		provider.addItem(StProcessingItems.ANIMAL_HAIR, "动物毛");
		provider.addItem(StProcessingItems.CLEAN_HIDE, "洁净兽皮");
		provider.addItem(StProcessingItems.SPENT_BARK, "废树皮");
		provider.addItem(StProcessingItems.TANNED_HIDE, "鞣制兽皮");
		provider.addItem(StProcessingItems.DRY_HIDE, "干鞣制兽皮");
		provider.addItem(StProcessingItems.LEATHER_STRIP, "皮革条");
		provider.addItem(StProcessingItems.BELLOWS_BAG, "风箱皮囊");
		provider.addItem(StProcessingItems.CRUDE_POTASH, "粗钾碱");
		provider.addItem(StProcessingItems.CRUSHED_COPPER, "碎铜矿");
		provider.addItem(StProcessingItems.CRUSHED_TIN, "碎锡矿");
		provider.addItem(StItems.GRASS_ROPE, "草绳");
		provider.addItem(StItems.COKE_COAL, "焦煤");
		provider.addItem(StItems.FLINT_FLAKE, "燧石石片");
		provider.addItem(StItems.FLINT_CHIPS, "燧石碎屑");
		provider.addItem(StPieceItems.COBBLESTONE_PIECE, "圆石碎块");
		provider.addItem(StPieceItems.ANDESITE_PIECE, "安山岩碎块");
		provider.addItem(StPieceItems.BASALT_PIECE, "玄武岩碎块");
		provider.addItem(StPieceItems.DIORITE_PIECE, "闪长岩碎块");
		provider.addItem(StPieceItems.GRANITE_PIECE, "花岗岩碎块");
		provider.addItem(StPieceItems.DEEPSLATE_PIECE, "深板岩碎块");
		provider.addItem(StToolHeads.STONE_AXE_HEAD, "石斧头");
		provider.addItem(StToolHeads.STONE_HAMMER_HEAD, "石锤头");
		provider.addItem(StToolHeads.STONE_HOE_HEAD, "石锄头");
		provider.addItem(StToolHeads.STONE_PICKAXE_HEAD, "石镐头");
		provider.addItem(StToolHeads.STONE_SHOVEL_HEAD, "石铲头");
		provider.addItem(StToolHeads.STONE_SWORD_HEAD, "石剑刃");
		provider.addItem(StTools.FLINT_KNIFE, "燧石小刀");
		provider.addItem(StTools.FLINT_AXE, "燧石斧");
		provider.addItem(StTools.FLINT_PICKAXE, "燧石镐");
		provider.addItem(StTools.FLINT_SHOVEL, "燧石铲");
		provider.addItem(StTools.FIRE_DRILL, "钻木取火器");
		provider.addItem(StTools.STONE_AXE, "石斧");
		provider.addItem(StTools.STONE_HAMMER, "石锤");
		provider.addItem(StTools.STONE_HOE, "石锄");
		provider.addItem(StTools.STONE_PICKAXE, "石镐");
		provider.addItem(StTools.STONE_SHOVEL, "石铲");
		provider.addItem(StTools.STONE_SWORD, "石剑");
		provider.addItem(StTools.BRICK_MOLD, "砖模具");
		provider.addItem(StFoods.BEEF_SLICE, "生牛肉片");
		provider.addItem(StFoods.COOKED_BEEF_SLICE, "烤牛肉片");
		provider.addItem(StFoods.CHICKEN_SLICE, "生鸡肉片");
		provider.addItem(StFoods.COOKED_CHICKEN_SLICE, "烤鸡肉片");
		provider.addItem(StFoods.CHARCOAL_ROASTED_CHICKEN, "炭香窑鸡");
		provider.addItem(StFoods.MUTTON_SLICE, "生羊肉片");
		provider.addItem(StFoods.COOKED_MUTTON_SLICE, "烤羊肉片");
		provider.addItem(StFoods.PORKCHOP_SLICE, "生猪肉片");
		provider.addItem(StFoods.COOKED_PORKCHOP_SLICE, "烤猪肉片");
		provider.addItem(StFoods.RABBIT_SLICE, "生兔肉片");
		provider.addItem(StFoods.COOKED_RABBIT_SLICE, "烤兔肉片");
		provider.addItem(StFoods.MONSOON_DELIGHT, "回南天特产");
		provider.addItem(StItems.GUIDE_BOOK, "指南书");
		provider.addItem(StItems.CLAY_BRICK, "黏土砖");
		provider.addItem(StItems.COKE_OVEN_BRICK, "焦炉砖");
		provider.addItem(StItems.WHEAT_FLOUR, "小麦粉");
	}

	/**
	 * 添加陶坯, 烧成品和烧陶材料名称
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addPottery(ChineseLangProvider provider) {
		provider.addItem(StPotteryItems.WET_POT, "湿陶罐坯");
		provider.addItem(StPotteryItems.DRY_POT, "干陶罐坯");
		provider.addItem(StPotteryItems.WET_CRUCIBLE, "湿陶坩埚坯");
		provider.addItem(StPotteryItems.DRY_CRUCIBLE, "干陶坩埚坯");
		provider.addItem(StPotteryItems.WET_TUYERE, "湿陶鼓风管坯");
		provider.addItem(StPotteryItems.DRY_TUYERE, "干陶鼓风管坯");
		provider.addItem(StPotteryItems.WET_MOLD_BLANK, "湿陶制通用模坯");
		provider.addItem(StPotteryItems.DRY_MOLD_BLANK, "干陶制通用模坯");
		provider.addItem(StPotteryItems.WET_INGOT_MOLD, "湿陶制锭模坯");
		provider.addItem(StPotteryItems.DRY_INGOT_MOLD, "干陶制锭模坯");
		provider.addItem(StPotteryItems.WET_PICKAXE_MOLD, "湿陶制镐头模坯");
		provider.addItem(StPotteryItems.DRY_PICKAXE_MOLD, "干陶制镐头模坯");
		provider.addItem(StPotteryItems.WET_AXE_MOLD, "湿陶制斧头模坯");
		provider.addItem(StPotteryItems.DRY_AXE_MOLD, "干陶制斧头模坯");
		provider.addItem(StPotteryItems.WET_HAMMER_MOLD, "湿陶制锤头模坯");
		provider.addItem(StPotteryItems.DRY_HAMMER_MOLD, "干陶制锤头模坯");
		provider.addItem(StPotteryItems.WET_SHOVEL_MOLD, "湿陶制铲头模坯");
		provider.addItem(StPotteryItems.DRY_SHOVEL_MOLD, "干陶制铲头模坯");
		provider.addItem(StPotteryItems.WET_HOE_MOLD, "湿陶制锄头模坯");
		provider.addItem(StPotteryItems.DRY_HOE_MOLD, "干陶制锄头模坯");
		provider.addItem(StPotteryItems.WET_SWORD_MOLD, "湿陶制剑刃模坯");
		provider.addItem(StPotteryItems.DRY_SWORD_MOLD, "干陶制剑刃模坯");
		provider.addItem(StPotteryItems.WET_SAW_MOLD, "湿陶制锯片模坯");
		provider.addItem(StPotteryItems.DRY_SAW_MOLD, "干陶制锯片模坯");
		provider.addItem(StPotteryItems.WET_FIREBRICK, "湿耐火泥砖坯");
		provider.addItem(StPotteryItems.DRY_FIREBRICK, "干耐火泥砖坯");
		provider.addItem(StPotteryItems.FIRE_CLAY_BALL, "耐火黏土球");
		provider.addItem(StPotteryItems.STRAW_BUNDLE, "干草束");
		provider.addItem(StPotteryItems.CERAMIC_POT, "陶罐");
		provider.addItem(StPotteryItems.ASH_GLAZE, "灰釉");
		provider.addItem(StPotteryItems.COATED_POT, "已上釉的陶罐");
		provider.addItem(StPotteryItems.GLAZED_POT, "釉陶罐");
		provider.addItem(StPotteryItems.FIRED_CRUCIBLE, "陶坩埚");
		provider.addItem(StPotteryItems.FIRED_TUYERE, "陶鼓风管");
		provider.addItem(StPotteryItems.FIRED_INGOT_MOLD, "陶制锭模");
		provider.addItem(StPotteryItems.FIRED_PICKAXE_MOLD, "陶制镐头模");
		provider.addItem(StPotteryItems.FIRED_AXE_MOLD, "陶制斧头模");
		provider.addItem(StPotteryItems.FIRED_HAMMER_MOLD, "陶制锤头模");
		provider.addItem(StPotteryItems.FIRED_SHOVEL_MOLD, "陶制铲头模");
		provider.addItem(StPotteryItems.FIRED_HOE_MOLD, "陶制锄头模");
		provider.addItem(StPotteryItems.FIRED_SWORD_MOLD, "陶制剑刃模");
		provider.addItem(StPotteryItems.FIRED_SAW_MOLD, "陶制锯片模");
		provider.addItem(StPotteryItems.FIRED_FIREBRICK, "耐火砖");
	}

	/**
	 * 添加方块名称
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addBlock(ChineseLangProvider provider) {
		provider.addBlock(SurfaceBlocks.TWIG, "枯枝");
		provider.addBlock(SurfaceBlocks.ROCK_FLINT, "地表燧石");
		provider.addBlock(SurfaceBlocks.LOOSE_STONE, "地表石块");
		provider.addBlock(FunctionalBlocks.DRYING_RACK, "晾晒架");
		provider.addBlock(FunctionalBlocks.STONE_MILL, "手推石磨");
		provider.addBlock(FunctionalBlocks.PIT_KILN, "坑窑");
		provider.addBlock(FunctionalBlocks.WOODEN_TROUGH, "木槽");
		provider.addBlock(FunctionalBlocks.SOAK_PIT, "砂砾渗坑");
		addOre(provider, OreBlocks.TIN, "锡");
		addArchitecture(provider, ArchitectureBlocks.COKE_OVEN_BRICKS, "焦炉砖");
	}

	private static void addFluid(ChineseLangProvider provider) {
		provider.addFluid(StFluids.CREOSOTE, "杂酚油", "杂酚油桶");
		provider.addFluid(StFluids.LYE, "草木灰碱液", "草木灰碱液桶");
		provider.addFluid(StFluids.TANNIN, "树皮鞣液", "树皮鞣液桶");
		provider.addFluid(StFluids.SPENT_LYE, "废碱水", "废碱水桶");
		provider.addFluid(StFluids.DIRTY_WATER, "污水", "污水桶");
		provider.addFluid(StFluids.SPENT_TANNIN, "废鞣液", "废鞣液桶");
	}

	/**
	 * 添加多方块机器与配方池名称
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addMultiblock(ChineseLangProvider provider) {
		provider.addMultiblock(StMultiblocks.COKE_OVEN, "焦炉");
		provider.addMultiblock(StMultiblocks.EARTH_KILN, "土窑");
	}

	/**
	 * 添加矿石方块名称
	 *
	 * @param provider 中文语言文件生成器
	 * @param entry    矿石注册项
	 * @param name     矿石名称
	 */
	private static void addOre(ChineseLangProvider provider, OreEntry entry, String name) {
		addOreBlock(provider, entry.getStone(), name + "矿石");
		addOreBlock(provider, entry.getDeepslate(), "深板岩" + name + "矿石");
		addOreBlock(provider, entry.getNether(), "下界" + name + "矿石");
		addOreBlock(provider, entry.getEnd(), "末地" + name + "矿石");
	}

	/**
	 * 添加建筑方块名称
	 *
	 * @param provider 中文语言文件生成器
	 * @param entry    建筑方块注册项
	 * @param name     建筑方块名称
	 */
	private static void addArchitecture(ChineseLangProvider provider, ArchitectureEntry<?> entry, String name) {
		addArchitectureBlock(provider, entry.getFull(), name);
		addArchitectureBlock(provider, entry.getSlab(), name + "台阶");
		addArchitectureBlock(provider, entry.getStairs(), name + "楼梯");
		addArchitectureBlock(provider, entry.getWall(), name + "墙");
	}

	/**
	 * 添加单个建筑方块名称
	 *
	 * @param provider 中文语言文件生成器
	 * @param block    建筑方块
	 * @param name     显示名称
	 */
	private static void addArchitectureBlock(ChineseLangProvider provider, @Nullable BlockEntry<?> block, String name) {
		if (block == null) {
			return;
		}

		provider.addBlock(block, name);
	}

	/**
	 * 添加单个矿石方块名称
	 *
	 * @param provider 中文语言文件生成器
	 * @param block    矿石方块
	 * @param name     显示名称
	 */
	private static void addOreBlock(ChineseLangProvider provider, @Nullable BlockEntry<OreBlock> block, String name) {
		if (block == null) {
			return;
		}

		provider.addBlock(block, name);
	}

	/**
	 * 添加多方块机器, 控制器和端口名称
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addMachine(ChineseLangProvider provider) {
		provider.addBlock(StPorts.COKE_OVEN_BUS.getBlock(), "焦炉仓");
		provider.addBlock(StPorts.EARTH_KILN_BUS.getBlock(), "土窑仓");
	}

	/**
	 * 添加创造模式标签页名称
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addCreativeTab(ChineseLangProvider provider) {
		provider.addCreativeTab(StCreativeTabs.MAIN, "致尚未点燃的群星");
		provider.addCreativeTab(StCreativeTabs.TOOLS, "致尚未点燃的群星 - 工具");
		provider.addCreativeTab(StCreativeTabs.ARCHITECTURES, "致尚未点燃的群星 - 建筑方块");
		provider.addCreativeTab(StCreativeTabs.FOOD, "致尚未点燃的群星 - 食物");
		provider.addCreativeTab(StCreativeTabs.FUNCTIONAL, "致尚未点燃的群星 - 功能方块");
		provider.addCreativeTab(StCreativeTabs.MACHINES, "致尚未点燃的群星 - 机器");
	}

	/**
	 * 添加方块和物品标签名称
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addTag(ChineseLangProvider provider) {
		provider.add(StBlockTags.INCORRECT_FOR_FLINT_TOOL, "燧石工具无法采集的方块");
		provider.add(StMaterialTags.FLINTS, "燧石");
		provider.add(StToolTags.HAMMER, "锤");
		provider.add(StItemTags.HIDDEN_FROM_RECIPE_VIEWERS, "配方查看器中隐藏的物品");
		provider.add(StToolTags.PLANK_AXES, "劈板用斧");
		provider.add(StToolTags.TOOL_HEADS, "工具头");
		provider.add(ToolType.HAMMER.getHeadTag(), "锤头");
		provider.add(ToolType.AXE.getHeadTag(), "斧头");
		provider.add(ToolType.PICKAXE.getHeadTag(), "镐头");
		provider.add(ToolType.SHOVEL.getHeadTag(), "铲头");
		provider.add(ToolType.HOE.getHeadTag(), "锄头");
		provider.add(ToolType.SWORD.getHeadTag(), "剑刃");
		provider.add(StItemTags.STONE_PIECES, "岩石碎块");
	}

	/**
	 * 添加 Jade 配置项名称
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addJade(ChineseLangProvider provider) {
		provider.add(StTranKeys.JADE_PLUGIN + ".pit_kiln", "坑窑");
		provider.add(StTranKeys.JADE_PLUGIN, "致尚未点燃的群星");
		provider.add(StTranKeys.JADE_CAMPFIRE_TIME, "营火燃烧时间");
		provider.add(StTranKeys.JADE_DRYING_RACK, "晾晒架");
	}

	/**
	 * 添加方块提示
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addTooltip(ChineseLangProvider provider) {
		provider.add(StTranKeys.TOOLTIP_BURN_REMAINING, "剩余燃烧时间：%s");
		provider.add(StTranKeys.TOOLTIP_BURN_AVAILABLE, "可燃烧时间：%s");
		provider.add(StTranKeys.TOOLTIP_DRYING_SECONDS, "%s 秒");
		provider.add(StTranKeys.TOOLTIP_DRYING_MOLDING, "发霉倒计时：%s");
		provider.add(StTranKeys.TOOLTIP_MAX_TEMPERATURE, "可承受最高温度: %s K");
	}

	/**
	 * 添加状态栏消息
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addMessage(ChineseLangProvider provider) {
		provider.add(StTranKeys.langKey("campfire", "ash"), "草木灰 %s/%s");
		provider.add(StTranKeys.langKey("campfire", "collect"), "潜行空手右击收灰");
		provider.add(StTranKeys.MESSAGE_NEEDS_FUEL, "请先给营火添加燃料");
		provider.add(StTranKeys.MESSAGE_TOO_HOT, "这个流体太热了!");
	}

	/**
	 * 添加石器打制界面与 JEI 提示
	 *
	 * @param provider 中文语言文件生成器
	 */
	private static void addKnapping(ChineseLangProvider provider) {
		provider.add(StTranKeys.langKey("knapping", "title"), "石器打制");
		provider.add(StTranKeys.langKey("knapping", "left"), "剩余 %s 格");
		provider.add(StTranKeys.langKey("knapping", "tolerance"), "还可误击 %s 次");
		provider.add(StTranKeys.langKey("knapping", "hint"), "从外向内左键敲击灰色格子，保留金色区域。");
		provider.add(StTranKeys.langKey("knapping", "preview"), "首次敲击消耗材料，中途退出会损失石坯。");
		provider.add(StTranKeys.langKey("knapping", "exit"), "打制中途退出会损失石坯。");
		provider.add(StTranKeys.langKey("knapping", "shortage"), "材料不足或工具不匹配，请检查背包和主手工具。");
		provider.add(StTranKeys.langKey("knapping", "crack"), "石坯已开裂！再敲到金色区域就会碎。");
		provider.add(StTranKeys.langKey("knapping", "broken"), "石坯已破碎。请只敲击灰色格子。");
		provider.add(StTranKeys.langKey("knapping", "jei"), "手持工具，潜行右击岩石顶面");
	}

	/**
	 * 添加坑窑状态与整窑用料提示
	 */
	private static void addPitKiln(ChineseLangProvider provider) {
		provider.add(StTranKeys.langKey("pit_kiln", "contents"), "原料 %s/%s  铺底 %s/%s  燃料 %s/%s");
		provider.add(StTranKeys.langKey("pit_kiln", "missing"), "方案失效，潜行空手右击取回材料");
		provider.add(StTranKeys.langKey("pit_kiln", "ready"), "已备好，可以点火");
		provider.add(StTranKeys.langKey("pit_kiln", "finished"), "已烧成 %s 件，空手右击领取");
		provider.add(StTranKeys.langKey("pit_kiln", "batch"), "每窑 1～%s 件 · %s 秒 · %s °C");
	}
}