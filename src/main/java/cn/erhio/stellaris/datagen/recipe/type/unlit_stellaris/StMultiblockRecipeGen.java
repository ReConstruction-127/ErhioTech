package cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.stellaris.api.data.recipe.builder.multiblock.MultiblockRecipeBuilder;
import cn.erhio.stellaris.common.register.StFluids;
import cn.erhio.stellaris.common.register.StItems;
import cn.erhio.stellaris.common.register.item.StFoods;
import cn.erhio.stellaris.common.register.item.StPotteryItems;
import cn.erhio.stellaris.common.register.multiblock.StMultiblocks;
import cn.erhio.stellaris.datagen.recipe.StRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;

/**
 * 多方块机器配方生成
 */
public class StMultiblockRecipeGen extends StRecipeProvider {
	/**
	 * 沿用统一配方输出与注册表
	 */
	public StMultiblockRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 生成焦炉和土窑配方
	 */
	public static void addRecipes(RecipeOutput output) {
		addCokeOvenRecipes(output);
		addEarthKilnRecipes(output);
	}

	/**
	 * 生成焦炉的干馏配方
	 */
	private static void addCokeOvenRecipes(RecipeOutput output) {
		// 原木 => (木炭 & 杂酚油)
		MultiblockRecipeBuilder.create(save(COKE_OVEN + "creosote_from_log"))
				.recipePool(StMultiblocks.COKE_OVEN.getId())
				.inputItem(ItemTags.LOGS, 1)
				.outputItem(Items.CHARCOAL, 1)
				.outputFluid(StFluids.CREOSOTE.getSource(), 125)
				.duration(20 * 45)
				.save(output);
		// 煤炭 => (焦煤 & 杂酚油)
		MultiblockRecipeBuilder.create(save(COKE_OVEN + "creosote_from_coal"))
				.recipePool(StMultiblocks.COKE_OVEN.getId())
				.inputItem(Items.COAL, 1)
				.outputItem(StItems.COKE_COAL.asItem(), 1)
				.outputFluid(StFluids.CREOSOTE.getSource(), 250)
				.duration(20 * 30)
				.save(output);
	}

	/**
	 * 生成土窑的制炭, 烧陶, 建材和食物配方
	 */
	private static void addEarthKilnRecipes(RecipeOutput output) {
		// 浸水原木和草捆 => 木炭
		MultiblockRecipeBuilder.create(save(EARTH_KILN + "charcoal"))
				.recipePool(StMultiblocks.EARTH_KILN.getId())
				.inputItem(ItemTags.LOGS_THAT_BURN, 8)
				.inputItem(StPotteryItems.STRAW_BUNDLE.asItem(), 2)
				.outputItem(Items.CHARCOAL, 10)
				.duration(180 * 20)
				.save(output);
		// 陶制品按干坯对应烧成
		StPitKilnRecipeGen.forEachPottery((dry, result) -> {
			boolean brick = dry == StPotteryItems.DRY_FIREBRICK;
			int count = brick ? 4 : 2;
			fire(output, result.getId().getPath(), dry, count, result, count, brick ? 90 : 75);
		});
		// 黏土球 => 红砖
		fire(output, "brick", Items.CLAY_BALL, 8, Items.BRICK, 8, 60);
		// 面粉 => 面包
		fire(output, "bread", StItems.WHEAT_FLOUR, 8, Items.BREAD, 4, 45);
		// 鸡肉 => 炭烤鸡肉
		fire(output, "charcoal_roasted_chicken", Items.CHICKEN, 4, StFoods.CHARCOAL_ROASTED_CHICKEN, 4, 45);
	}

	/**
	 * 每炉消耗一个木炭, 原料与成品数量分别指定
	 */
	private static void fire(RecipeOutput output, String path, ItemLike input, int amount, ItemLike result, int count, int seconds) {
		MultiblockRecipeBuilder.create(save(EARTH_KILN + path))
				.recipePool(StMultiblocks.EARTH_KILN.getId())
				.inputItem(input.asItem(), amount)
				.inputItem(Items.CHARCOAL, 1)
				.outputItem(result.asItem(), count)
				.duration(seconds * 20)
				.save(output);
	}
}