package cn.erhio.stellaris.datagen.recipe.type.vanilla;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.block.architecture.wood.WoodBlock;
import cn.erhio.stellaris.api.block.architecture.wood.WoodTypes;
import cn.erhio.stellaris.common.recipe.imprinting.ImprintingRecipe;
import cn.erhio.stellaris.common.register.StItems;
import cn.erhio.stellaris.common.register.block.FunctionalBlocks;
import cn.erhio.stellaris.common.register.item.*;
import cn.erhio.stellaris.common.register.multiblock.StMultiblocks;
import cn.erhio.stellaris.common.register.multiblock.StPorts;
import cn.erhio.stellaris.datagen.recipe.StRecipeProvider;
import cn.erhio.stellaris.tags.StMaterialTags;
import cn.erhio.stellaris.tags.StToolTags;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.FalseCondition;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 生成所有有序与无序配方
 */
public class StCraftingRecipeGen extends StRecipeProvider {
	/**
	 * 初始化合成配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public StCraftingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 生成本类中的全部有序与无序配方
	 *
	 * @param output 配方输出
	 */
	public static void addRecipes(RecipeOutput output) {
		// 覆盖兔子皮直合皮革的原版配方
		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.LEATHER)
				.pattern("HH")
				.pattern("HH")
				.define('H', Items.RABBIT_HIDE)
				.unlockedBy("has_rabbit_hide", has(Items.RABBIT_HIDE))
				.save(output.withConditions(FalseCondition.INSTANCE), StApis.loadVanilla("leather"));

		addShaped(output);
		addShapeless(output);
		addPottery(output);
		addLeatherwork(output);
	}

	/**
     * 木槽, 手工具与皮革制品
     */
	private static void addLeatherwork(RecipeOutput output) {
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FunctionalBlocks.WOODEN_TROUGH)
				.requires(ItemTags.PLANKS).requires(ItemTags.PLANKS).requires(ItemTags.PLANKS)
				.requires(ItemTags.PLANKS).requires(ItemTags.PLANKS).requires(StItems.GRASS_ROPE, 2)
				.unlockedBy("rope", has(StItems.GRASS_ROPE))
				.save(output, save(SHAPELESS + "wooden_trough"));
		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, StProcessingItems.FIBER_SIEVE)
				.pattern("SFS").pattern("FRF").pattern("SFS")
				.define('S', Items.STICK).define('F', StItems.PLANT_FIBER).define('R', StItems.GRASS_ROPE)
				.unlockedBy("rope", has(StItems.GRASS_ROPE))
				.save(output, save(SHAPED + "fiber_sieve"));
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StItems.RAW_HIDE)
				.requires(Items.RABBIT_HIDE, 4).requires(StProcessingItems.BONE_NEEDLE)
				.unlockedBy("hide", has(Items.RABBIT_HIDE))
				.save(output, save(SHAPELESS + "raw_hide"));
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.LEATHER)
				.requires(StProcessingItems.DRY_HIDE).requires(StProcessingItems.ANIMAL_FAT)
				.unlockedBy("hide", has(StProcessingItems.DRY_HIDE))
				.save(output, save(SHAPELESS + "oiled_leather"));
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StProcessingItems.LEATHER_STRIP, 4)
				.requires(Items.LEATHER).requires(StTools.FLINT_KNIFE)
				.unlockedBy("leather", has(Items.LEATHER))
				.save(output, save(SHAPELESS + "leather_strip"));
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StProcessingItems.BELLOWS_BAG)
				.requires(Items.LEATHER, 2).requires(StItems.GRASS_ROPE, 2).requires(StProcessingItems.BONE_NEEDLE)
				.unlockedBy("leather", has(Items.LEATHER))
				.save(output, save(SHAPELESS + "bellows_bag"));
	}

	/**
	 * 生成黏土塑形, 工具模, 耐火材料和晾晒架配方
	 *
	 * @param output 配方输出
	 */
	private static void addPottery(RecipeOutput output) {
		// 湿陶罐坯
		shapeClay(output, StPotteryItems.WET_POT, 1, "C C", "CCC");

		// 湿陶炉坯
		shapeClay(output, StPotteryItems.WET_CRUCIBLE, 1, "C C", "C C", "CCC");

		// 湿陶鼓风管坯
		shapeClay(output, StPotteryItems.WET_TUYERE, 2, "CCC", "   ", "CCC");

		// 湿陶制通用模坯
		shapeClay(output, StPotteryItems.WET_MOLD_BLANK, 1, "CCC", "CCC");

		// 湿陶制锭模坯
		shapeClay(output, StPotteryItems.WET_INGOT_MOLD, 1, "CCC", "C C", "CCC");

		// 湿镐头模坯
		imprint(output, StToolHeads.STONE_PICKAXE_HEAD, StPotteryItems.WET_PICKAXE_MOLD);

		// 湿斧头模坯
		imprint(output, StToolHeads.STONE_AXE_HEAD, StPotteryItems.WET_AXE_MOLD);

		// 湿锤头模坯
		imprint(output, StToolHeads.STONE_HAMMER_HEAD, StPotteryItems.WET_HAMMER_MOLD);

		// 湿铲头模坯
		imprint(output, StToolHeads.STONE_SHOVEL_HEAD, StPotteryItems.WET_SHOVEL_MOLD);

		// 湿锄头模坯
		imprint(output, StToolHeads.STONE_HOE_HEAD, StPotteryItems.WET_HOE_MOLD);

		// 湿剑刃模坯
		imprint(output, StToolHeads.STONE_SWORD_HEAD, StPotteryItems.WET_SWORD_MOLD);

		// 湿陶制锯片模坯
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StPotteryItems.WET_SAW_MOLD)
				.requires(StPotteryItems.WET_MOLD_BLANK)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("blank", has(StPotteryItems.WET_MOLD_BLANK))
				.save(output, save(SHAPELESS + "pottery/wet_saw_mold"));

		// 耐火黏土球
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StPotteryItems.FIRE_CLAY_BALL, 4)
				.requires(Items.CLAY_BALL, 2)
				.requires(Items.GRAVEL)
				.requires(Items.SAND)
				.unlockedBy("clay", has(Items.CLAY_BALL))
				.save(output, save(SHAPELESS + "pottery/fire_clay_ball"));

		// 晾晒架
		ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, FunctionalBlocks.DRYING_RACK)
				.pattern("S S")
				.pattern("RRR")
				.pattern("S S")
				.define('S', Items.STICK)
				.define('R', StItems.GRASS_ROPE)
				.unlockedBy("rope", has(StItems.GRASS_ROPE))
				.save(output, save(SHAPED + "pottery/drying_rack"));
	}

	/**
	 * 按指定图案将黏土球塑成湿坯
	 *
	 * @param output  配方输出
	 * @param result  湿坯条目
	 * @param count   产出数量
	 * @param pattern 每行图案, C 表示黏土球
	 */
	private static void shapeClay(RecipeOutput output, ItemEntry<?> result, int count, String... pattern) {
		ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result, count);
		for (String row : pattern) {
			builder.pattern(row);
		}
		builder.define('C', Items.CLAY_BALL)
				.unlockedBy("clay", has(Items.CLAY_BALL))
				.save(output, save(SHAPED + "pottery/" + result.getId().getPath()));
	}

	/**
	 * 取得通用模坯后解锁对应的工具头压印配方
	 *
	 * @param output 配方输出
	 * @param sample 返还的石质样件
	 * @param result 压印后的湿模坯
	 */
	private static void imprint(RecipeOutput output, ItemLike sample, ItemEntry<?> result) {
		ResourceLocation id = save(SHAPELESS + "pottery/" + result.getId().getPath());
		ImprintingRecipe recipe = new ImprintingRecipe(Ingredient.of(sample), result.asStack());
		output.accept(id, recipe, output.advancement()
				.addCriterion("blank", has(StPotteryItems.WET_MOLD_BLANK))
				.rewards(AdvancementRewards.Builder.recipe(id))
				.build(id.withPrefix("recipes/misc/")));
	}

	/**
	 * 生成全部有序配方
	 *
	 * @param output 配方输出
	 */
	private static void addShaped(RecipeOutput output) {
		// 木桶
		ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, FunctionalBlocks.FERMENTATION_BARREL)
				.pattern("PSP")
				.pattern("PRP")
				.pattern("PRP")
				.define('P', ItemTags.PLANKS)
				.define('S', ItemTags.WOODEN_SLABS)
				.define('R', StItems.GRASS_ROPE)
				.unlockedBy("rope", has(StItems.GRASS_ROPE))
				.save(output, save(SHAPED + "fermentation_barrel"));

		addTools(output);
		addMaterial(output);
		addWorkbench(output);
		addStoneMill(output);
		addEarthKiln(output);
	}

	/**
	 * 先用坑窑制备耐火砖和鼓风管, 再组装土窑
	 */
	private static void addEarthKiln(RecipeOutput output) {
		ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, StMultiblocks.EARTH_KILN.getControllerItem())
				.pattern("MFM")
				.pattern("FTF")
				.pattern("MFM")
				.define('M', Items.MUD_BRICKS)
				.define('F', StPotteryItems.FIRED_FIREBRICK)
				.define('T', StPotteryItems.FIRED_TUYERE)
				.unlockedBy("has_tuyere", has(StPotteryItems.FIRED_TUYERE))
				.save(output, save(SHAPED + "workbench/earth_kiln_controller"));

		ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, StPorts.EARTH_KILN_BUS.getBlock())
				.pattern(" M ")
				.pattern("MCM")
				.pattern(" M ")
				.define('M', Items.MUD_BRICKS)
				.define('C', Items.CHEST)
				.unlockedBy("has_mud_bricks", has(Items.MUD_BRICKS))
				.save(output, save(SHAPED + "workbench/earth_kiln_bus"));
	}

	/**
	 * 生成手推石磨配方
	 *
	 * @param output 配方输出
	 */
	private static void addStoneMill(RecipeOutput output) {
		ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, FunctionalBlocks.STONE_MILL)
				.pattern(" S ")
				.pattern("CPC")
				.pattern("PPP")
				.define('S', StPieceItems.COBBLESTONE_PIECE)
				.define('C', Items.COBBLESTONE)
				.define('P', ItemTags.PLANKS)
				.unlockedBy("stone", has(Items.COBBLESTONE))
				.save(output, save(SHAPED + "workbench/stone_mill"));
	}

	/**
	 * 生成全部无序配方
	 *
	 * @param output 配方输出
	 */
	private static void addShapeless(RecipeOutput output) {
		addPieces(output);
		addFood(output);
		addPlanks(output);

		moldBrick(output, Items.CLAY_BALL, StItems.CLAY_BRICK, "clay_brick");
		moldBrick(output, StPotteryItems.FIRE_CLAY_BALL, StPotteryItems.WET_FIREBRICK, "pottery/wet_firebrick");
	}

	/**
	 * 用可重复使用的砖模具将四个同种黏土球压成一块砖
	 */
	private static void moldBrick(RecipeOutput output, ItemLike clay, ItemLike brick, String path) {
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, brick)
				.requires(StTools.BRICK_MOLD)
				.requires(clay, 4)
				.unlockedBy("mold", has(StTools.BRICK_MOLD))
				.save(output, save(SHAPELESS + path));
	}

	/**
	 * 生成石制工具, 燧石工具和钻木取火器的有序配方
	 *
	 * @param output 配方输出
	 */
	private static void addTools(RecipeOutput output) {
		// 石锤
		tool(output, StTools.STONE_HAMMER, StToolHeads.STONE_HAMMER_HEAD, "hammer");

		// 石斧
		tool(output, StTools.STONE_AXE, StToolHeads.STONE_AXE_HEAD, "axe");

		// 石镐
		tool(output, StTools.STONE_PICKAXE, StToolHeads.STONE_PICKAXE_HEAD, "pickaxe");

		// 石铲
		tool(output, StTools.STONE_SHOVEL, StToolHeads.STONE_SHOVEL_HEAD, "shovel");

		// 石锄
		tool(output, StTools.STONE_HOE, StToolHeads.STONE_HOE_HEAD, "hoe");

		// 石剑
		tool(output, StTools.STONE_SWORD, StToolHeads.STONE_SWORD_HEAD, "sword");

		// 燧石斧
		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, StTools.FLINT_AXE)
				.pattern("AA")
				.pattern("BC")
				.define('A', StItems.FLINT_FLAKE)
				.define('B', Tags.Items.RODS_WOODEN)
				.define('C', Tags.Items.STRINGS)
				.unlockedBy("flint", has(StItems.FLINT_FLAKE))
				.save(output, save(SHAPED + "tools/flint/axe"));

		// 燧石小刀
		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, StTools.FLINT_KNIFE)
				.pattern("AB")
				.pattern("C ")
				.define('A', StItems.FLINT_FLAKE)
				.define('B', Tags.Items.STRINGS)
				.define('C', Tags.Items.RODS_WOODEN)
				.unlockedBy("flint", has(StItems.FLINT_FLAKE))
				.save(output, save(SHAPED + "tools/flint/knife"));

		// 燧石镐
		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, StTools.FLINT_PICKAXE)
				.pattern("AB")
				.pattern("AC")
				.define('A', StItems.FLINT_FLAKE)
				.define('B', Tags.Items.STRINGS)
				.define('C', Tags.Items.RODS_WOODEN)
				.unlockedBy("flint", has(StItems.FLINT_FLAKE))
				.save(output, save(SHAPED + "tools/flint/pickaxe"));

		// 燧石铲
		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, StTools.FLINT_SHOVEL)
				.pattern("A ")
				.pattern("BC")
				.define('A', StItems.FLINT_FLAKE)
				.define('B', Tags.Items.STRINGS)
				.define('C', Tags.Items.RODS_WOODEN)
				.unlockedBy("flint", has(StItems.FLINT_FLAKE))
				.save(output, save(SHAPED + "tools/flint/shovel"));

		// 钻木取火器
		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, StTools.FIRE_DRILL)
				.pattern("AB")
				.pattern("CA")
				.define('A', Tags.Items.RODS_WOODEN)
				.define('B', Tags.Items.STRINGS)
				.define('C', ItemTags.PLANKS)
				.unlockedBy("planks", has(ItemTags.PLANKS))
				.save(output, save(SHAPED + "tools/fire_drill"));

		// 砖模具
		ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, StTools.BRICK_MOLD)
				.requires(ItemTags.PLANKS)
				.requires(StToolTags.KNIFES)
				.unlockedBy("planks", has(ItemTags.PLANKS))
				.save(output, save(SHAPELESS + "tools/brick_mold"));
	}

	/**
	 * 生成石制工具头, 草绳与木棍的组装配方
	 *
	 * @param output 配方输出
	 * @param tool   组装后的工具
	 * @param head   打制出的工具头
	 * @param path   配方路径
	 */
	private static void tool(RecipeOutput output, ItemLike tool, ItemLike head, String path) {
		ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, tool)
				.pattern("HR")
				.pattern("S ")
				.pattern("S ")
				.define('H', head)
				.define('R', StItems.GRASS_ROPE)
				.define('S', Tags.Items.RODS_WOODEN)
				.unlockedBy("has_head", has(head))
				.save(output, save(SHAPED + "tools/stone/" + path));
	}

	/**
	 * 生成草绳的有序配方
	 *
	 * @param output 配方输出
	 */
	private static void addMaterial(RecipeOutput output) {
		// 草绳
		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, StItems.GRASS_ROPE)
				.pattern("AA")
				.pattern("A ")
				.define('A', StItems.PLANT_FIBER)
				.unlockedBy("fiber", has(StItems.PLANT_FIBER))
				.save(output, save(SHAPED + "material/grass_rope"));
	}

	/**
	 * 生成营火与工作台的有序配方
	 *
	 * @param output 配方输出
	 */
	private static void addWorkbench(RecipeOutput output) {
		// 营火
		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.CAMPFIRE)
				.pattern(" A ")
				.pattern("ABA")
				.pattern("CCC")
				.define('A', Tags.Items.RODS_WOODEN)
				.define('B', StItems.PLANT_FIBER)
				.define('C', ItemTags.LOGS)
				.unlockedBy("logs", has(ItemTags.LOGS))
				.save(output, save(SHAPED + "workbench/campfire"));

		// 工作台
		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Blocks.CRAFTING_TABLE)
				.pattern("AA")
				.pattern("BC")
				.define('A', StMaterialTags.FLINTS)
				.define('B', ItemTags.LOGS)
				.define('C', ItemTags.PLANKS)
				.unlockedBy("planks", has(ItemTags.PLANKS))
				.save(output, save(SHAPED + "workbench/crafting_table"));
	}

	/**
	 * 生成石料与碎块互转的无序配方
	 *
	 * @param output 配方输出
	 */
	private static void addPieces(RecipeOutput output) {
		// 圆石 + 石锤 -> 4 个圆石碎块
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StPieceItems.COBBLESTONE_PIECE, 4)
				.requires(Items.COBBLESTONE)
				.requires(StTools.STONE_HAMMER)
				.unlockedBy("stone", has(Items.COBBLESTONE))
				.save(output, save(SHAPELESS + "material/piece/cobblestone_piece"));

		// 4 个圆石碎块 -> 圆石
		ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.COBBLESTONE)
				.requires(StPieceItems.COBBLESTONE_PIECE, 4)
				.unlockedBy("piece", has(StPieceItems.COBBLESTONE_PIECE))
				.save(output, save(SHAPELESS + "material/piece/cobblestone_from_pieces"));

		// 安山岩 + 石锤 -> 4 个安山岩碎块
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StPieceItems.ANDESITE_PIECE, 4)
				.requires(Items.ANDESITE)
				.requires(StTools.STONE_HAMMER)
				.unlockedBy("stone", has(Items.ANDESITE))
				.save(output, save(SHAPELESS + "material/piece/andesite_piece"));

		// 4 个安山岩碎块 -> 安山岩
		ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.ANDESITE)
				.requires(StPieceItems.ANDESITE_PIECE, 4)
				.unlockedBy("piece", has(StPieceItems.ANDESITE_PIECE))
				.save(output, save(SHAPELESS + "material/piece/andesite_from_pieces"));

		// 玄武岩 + 石锤 -> 4 个玄武岩碎块
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StPieceItems.BASALT_PIECE, 4)
				.requires(Items.BASALT)
				.requires(StTools.STONE_HAMMER)
				.unlockedBy("stone", has(Items.BASALT))
				.save(output, save(SHAPELESS + "material/piece/basalt_piece"));

		// 4 个玄武岩碎块 -> 玄武岩
		ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.BASALT)
				.requires(StPieceItems.BASALT_PIECE, 4)
				.unlockedBy("piece", has(StPieceItems.BASALT_PIECE))
				.save(output, save(SHAPELESS + "material/piece/basalt_from_pieces"));

		// 闪长岩 + 石锤 -> 4 个闪长岩碎块
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StPieceItems.DIORITE_PIECE, 4)
				.requires(Items.DIORITE)
				.requires(StTools.STONE_HAMMER)
				.unlockedBy("stone", has(Items.DIORITE))
				.save(output, save(SHAPELESS + "material/piece/diorite_piece"));

		// 4 个闪长岩碎块 -> 闪长岩
		ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.DIORITE)
				.requires(StPieceItems.DIORITE_PIECE, 4)
				.unlockedBy("piece", has(StPieceItems.DIORITE_PIECE))
				.save(output, save(SHAPELESS + "material/piece/diorite_from_pieces"));

		// 花岗岩 + 石锤 -> 4 个花岗岩碎块
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StPieceItems.GRANITE_PIECE, 4)
				.requires(Items.GRANITE)
				.requires(StTools.STONE_HAMMER)
				.unlockedBy("stone", has(Items.GRANITE))
				.save(output, save(SHAPELESS + "material/piece/granite_piece"));

		// 4 个花岗岩碎块 -> 花岗岩
		ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.GRANITE)
				.requires(StPieceItems.GRANITE_PIECE, 4)
				.unlockedBy("piece", has(StPieceItems.GRANITE_PIECE))
				.save(output, save(SHAPELESS + "material/piece/granite_from_pieces"));

		// 深板岩圆石 + 石锤 -> 4 个深板岩碎块
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, StPieceItems.DEEPSLATE_PIECE, 4)
				.requires(Items.COBBLED_DEEPSLATE)
				.requires(StTools.STONE_HAMMER)
				.unlockedBy("deepslate", has(Items.COBBLED_DEEPSLATE))
				.save(output, save(SHAPELESS + "material/piece/deepslate_piece"));

		// 4 个深板岩碎块 -> 深板岩圆石
		ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.COBBLED_DEEPSLATE)
				.requires(StPieceItems.DEEPSLATE_PIECE, 4)
				.unlockedBy("piece", has(StPieceItems.DEEPSLATE_PIECE))
				.save(output, save(SHAPELESS + "material/piece/cobbled_deepslate_from_pieces"));
	}

	/**
	 * 生成用燧石小刀切肉片的无序配方
	 *
	 * @param output 配方输出
	 */
	private static void addFood(RecipeOutput output) {
		// 生牛肉 -> 2 片生牛肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.BEEF_SLICE, 2)
				.requires(Items.BEEF)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("beef", has(Items.BEEF))
				.save(output, save(SHAPELESS + "food/slice/beef_slice"));

		// 牛排 -> 2 片熟牛肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.COOKED_BEEF_SLICE, 2)
				.requires(Items.COOKED_BEEF)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("cooked_beef", has(Items.COOKED_BEEF))
				.save(output, save(SHAPELESS + "food/slice/cooked_beef_slice"));

		// 生鸡肉 -> 2 片生鸡肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.CHICKEN_SLICE, 2)
				.requires(Items.CHICKEN)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("chicken", has(Items.CHICKEN))
				.save(output, save(SHAPELESS + "food/slice/chicken_slice"));

		// 熟鸡肉 -> 2 片熟鸡肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.COOKED_CHICKEN_SLICE, 2)
				.requires(Items.COOKED_CHICKEN)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("cooked_chicken", has(Items.COOKED_CHICKEN))
				.save(output, save(SHAPELESS + "food/slice/cooked_chicken_slice"));

		// 生羊肉 -> 2 片生羊肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.MUTTON_SLICE, 2)
				.requires(Items.MUTTON)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("mutton", has(Items.MUTTON))
				.save(output, save(SHAPELESS + "food/slice/mutton_slice"));

		// 熟羊肉 -> 2 片熟羊肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.COOKED_MUTTON_SLICE, 2)
				.requires(Items.COOKED_MUTTON)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("cooked_mutton", has(Items.COOKED_MUTTON))
				.save(output, save(SHAPELESS + "food/slice/cooked_mutton_slice"));

		// 生猪肉 -> 2 片生猪肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.PORKCHOP_SLICE, 2)
				.requires(Items.PORKCHOP)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("porkchop", has(Items.PORKCHOP))
				.save(output, save(SHAPELESS + "food/slice/porkchop_slice"));

		// 熟猪肉 -> 2 片熟猪肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.COOKED_PORKCHOP_SLICE, 2)
				.requires(Items.COOKED_PORKCHOP)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("cooked_porkchop", has(Items.COOKED_PORKCHOP))
				.save(output, save(SHAPELESS + "food/slice/cooked_porkchop_slice"));

		// 生兔肉 -> 2 片生兔肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.RABBIT_SLICE, 2)
				.requires(Items.RABBIT)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("rabbit", has(Items.RABBIT))
				.save(output, save(SHAPELESS + "food/slice/rabbit_slice"));

		// 熟兔肉 -> 2 片熟兔肉
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, StFoods.COOKED_RABBIT_SLICE, 2)
				.requires(Items.COOKED_RABBIT)
				.requires(StTools.FLINT_KNIFE)
				.unlockedBy("cooked_rabbit", has(Items.COOKED_RABBIT))
				.save(output, save(SHAPELESS + "food/slice/cooked_rabbit_slice"));
	}

	/**
	 * 生成用斧加工木板的无序配方
	 *
	 * @param output 配方输出
	 */
	private static void addPlanks(RecipeOutput output) {
		List<WoodBlock> types = List.of(
				WoodTypes.ACACIA,
				WoodTypes.BAMBOO,
				WoodTypes.BIRCH,
				WoodTypes.CHERRY,
				WoodTypes.CRIMSON,
				WoodTypes.DARK_OAK,
				WoodTypes.JUNGLE,
				WoodTypes.MANGROVE,
				WoodTypes.OAK,
				WoodTypes.SPRUCE,
				WoodTypes.WARPED
		);
		types.forEach((wood) -> {
			addPlank(output, wood);
		});
	}

	/**
	 * 生成指定树种的木板加工配方
	 *
	 * @param output 配方输出
	 * @param wood   木材类型
	 */
	private static void addPlank(RecipeOutput output, WoodBlock wood) {
		ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, wood.getPlank(), 2)
				.group("planks")
				.requires(wood.getLogTag())
				.requires(StToolTags.PLANK_AXES)
				.unlockedBy("axe", has(StToolTags.PLANK_AXES))
				.save(output, save(SHAPELESS + "material/planks/" + wood.getName() + "_planks"));
	}
}