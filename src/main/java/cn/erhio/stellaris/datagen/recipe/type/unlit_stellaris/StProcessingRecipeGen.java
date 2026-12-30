package cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.stellaris.api.data.recipe.builder.processing.ProcessingBuilder;
import cn.erhio.stellaris.common.register.StFluids;
import cn.erhio.stellaris.common.register.StItems;
import cn.erhio.stellaris.common.register.StMaterials;
import cn.erhio.stellaris.common.register.item.StPotteryItems;
import cn.erhio.stellaris.common.register.item.StProcessingItems;
import cn.erhio.stellaris.common.register.item.StTools;
import cn.erhio.stellaris.datagen.recipe.StRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

/**
 * 石面操作, 剥皮, 木槽和煮灰配方
 */
public class StProcessingRecipeGen extends StRecipeProvider {
	/**
	 * 沿用统一配方输出目录和注册表
	 */
	public StProcessingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 按加工方式生成配方
	 */
	public static void addRecipes(RecipeOutput output) {
		addStoneRecipes(output);
		addStrippingRecipes(output);
		addTroughRecipes(output);
		addBoilingRecipes(output);
	}

	/**
	 * 石面加工默认操作一次, 碎矿单独指定敲击次数
	 */
	private static void addStoneRecipes(RecipeOutput output) {
		// 骨针
		ProcessingBuilder.stone(StProcessingItems.BONE_NEEDLE.asStack(2))
				.ingredient(Items.BONE)
				.save(output, save(PROCESSING + "needle"));

		// 细草木灰, 炭屑
		ProcessingBuilder.stone(StProcessingItems.FINE_ASH.asStack(2))
				.ingredient(StItems.WOOD_ASH, 2)
				.tool(StProcessingItems.FIBER_SIEVE)
				.secondary(StProcessingItems.CHARCOAL_BITS.asStack())
				.save(output, save(PROCESSING + "sift"));

		// 去肉兽皮, 动物脂肪
		ProcessingBuilder.stone(StProcessingItems.FLESHED_HIDE.asStack())
				.ingredient(StItems.RAW_HIDE)
				.tool(StTools.FLINT_KNIFE)
				.secondary(StProcessingItems.ANIMAL_FAT.asStack())
				.save(output, save(PROCESSING + "flesh"));

		// 碎铜矿
		ProcessingBuilder.stone(StProcessingItems.CRUSHED_COPPER.asStack(8))
				.ingredient(Items.RAW_COPPER)
				.tool(StTools.STONE_HAMMER)
				.strikes(4)
				.save(output, save(PROCESSING + "copper"));

		// 碎锡矿
		ProcessingBuilder.stone(StProcessingItems.CRUSHED_TIN.asStack(8))
				.ingredient(StMaterials.TIN.getRawOre())
				.tool(StTools.STONE_HAMMER)
				.strikes(4)
				.save(output, save(PROCESSING + "tin"));

		// 已上釉的陶罐
		ProcessingBuilder.stone(StPotteryItems.COATED_POT.asStack())
				.ingredient(StPotteryItems.CERAMIC_POT)
				.consumable(StPotteryItems.ASH_GLAZE.asStack())
				.save(output, save(PROCESSING + "coat"));
	}

	/**
	 * 用小刀剥取原木上的树皮
	 */
	private static void addStrippingRecipes(RecipeOutput output) {
		// 树皮
		ProcessingBuilder.strip(StProcessingItems.BARK.asStack(2))
				.ingredient(Ingredient.of(ItemTags.LOGS))
				.tool(StTools.FLINT_KNIFE)
				.save(output, save(PROCESSING + "strip"));
	}

	/**
	 * 木槽浸泡会替换槽液, 即时调制只扣除用水
	 */
	private static void addTroughRecipes(RecipeOutput output) {
		// 泥巴
		ProcessingBuilder.trough(new ItemStack(Items.MUD, 8))
				.ingredient(Items.DIRT, 8)
				.fluidInput(FluidTags.WATER, 1000)
				.save(output, save(PROCESSING + "mud"));

		// 小麦粉和水揉成面团
		ProcessingBuilder.trough(StItems.DOUGH.asStack())
				.ingredient(StItems.WHEAT_FLOUR, 2)
				.fluidInput(FluidTags.WATER, 250)
				.timeSeconds(10)
				.save(output, save(PROCESSING + "dough"));

		// 草木灰碱液, 灰渣
		ProcessingBuilder.trough(StProcessingItems.ASH_RESIDUE.asStack())
				.ingredient(StProcessingItems.FINE_ASH, 2)
				.fluidInput(FluidTags.WATER, 1000)
				.fluidOutput(StFluids.LYE.getSource())
				.filter(StProcessingItems.FIBER_SIEVE)
				.timeSeconds(30)
				.save(output, save(PROCESSING + "leach"));

		// 脱毛兽皮, 动物毛, 废碱水
		ProcessingBuilder.trough(StProcessingItems.DEHAIRED_HIDE.asStack(2))
				.ingredient(StProcessingItems.FLESHED_HIDE, 2)
				.fluidInput(StFluids.LYE.getSource(), 1000)
				.fluidOutput(StFluids.SPENT_LYE.getSource())
				.secondary(StProcessingItems.ANIMAL_HAIR.asStack(2))
				.timeSeconds(60)
				.save(output, save(PROCESSING + "dehair"));

		// 洁净兽皮, 污水
		ProcessingBuilder.trough(StProcessingItems.CLEAN_HIDE.asStack(2))
				.ingredient(StProcessingItems.DEHAIRED_HIDE, 2)
				.fluidInput(FluidTags.WATER, 1000)
				.fluidOutput(StFluids.DIRTY_WATER.getSource())
				.timeSeconds(15)
				.save(output, save(PROCESSING + "wash"));

		// 树皮鞣液, 废树皮
		ProcessingBuilder.trough(StProcessingItems.SPENT_BARK.asStack())
				.ingredient(StProcessingItems.GROUND_BARK, 4)
				.fluidInput(FluidTags.WATER, 1000)
				.fluidOutput(StFluids.TANNIN.getSource())
				.timeSeconds(45)
				.save(output, save(PROCESSING + "tannin"));

		// 鞣制兽皮, 废鞣液
		ProcessingBuilder.trough(StProcessingItems.TANNED_HIDE.asStack(2))
				.ingredient(StProcessingItems.CLEAN_HIDE, 2)
				.fluidInput(StFluids.TANNIN.getSource(), 1000)
				.fluidOutput(StFluids.SPENT_TANNIN.getSource())
				.timeSeconds(90)
				.save(output, save(PROCESSING + "tan"));

		// 灰釉
		ProcessingBuilder.trough(StPotteryItems.ASH_GLAZE.asStack(2))
				.ingredient(Items.CLAY_BALL)
				.consumable(StProcessingItems.FINE_ASH.asStack())
				.fluidInput(FluidTags.WATER, 250)
				.save(output, save(PROCESSING + "glaze"));
	}

	/**
	 * 两种陶罐都能在营火上煮干碱液
	 */
	private static void addBoilingRecipes(RecipeOutput output) {
		// 粗钾碱
		ProcessingBuilder.boil(StProcessingItems.CRUDE_POTASH.asStack())
				.ingredient(Ingredient.of(StPotteryItems.CERAMIC_POT, StPotteryItems.GLAZED_POT))
				.fluidInput(StFluids.LYE.getSource(), 1000)
				.timeSeconds(120)
				.save(output, save(PROCESSING + "potash"));
	}
}