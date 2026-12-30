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
				.recipePool(StMultiblocks.COKE_OVEN)
				.inputItem(ItemTags.LOGS, 1)
				.outputItem(Items.CHARCOAL, 1)
				.outputFluid(StFluids.CREOSOTE.getSource(), 125)
				.durationSeconds(12)
				.save(output);

		// 煤炭 => (焦煤 & 杂酚油)
		MultiblockRecipeBuilder.create(save(COKE_OVEN + "creosote_from_coal"))
				.recipePool(StMultiblocks.COKE_OVEN)
				.inputItem(Items.COAL, 1)
				.outputItem(StItems.COKE_COAL.asItem(), 1)
				.outputFluid(StFluids.CREOSOTE.getSource(), 250)
				.durationSeconds(8)
				.save(output);
	}

	/**
	 * 生成土窑的制炭, 烧陶, 建材和食物配方
	 */
	private static void addEarthKilnRecipes(RecipeOutput output) {
		// 原木和草捆 => 木炭
		MultiblockRecipeBuilder.create(save(EARTH_KILN + "charcoal"))
				.recipePool(StMultiblocks.EARTH_KILN)
				.inputItem(ItemTags.LOGS_THAT_BURN, 4)
				.inputItem(StPotteryItems.STRAW_BUNDLE.asItem(), 1)
				.outputItem(Items.CHARCOAL, 10)
				.durationSeconds(40)
				.save(output);

		// 黏土砖 => 红砖
		MultiblockRecipeBuilder.create(save(EARTH_KILN + "brick"))
				.recipePool(StMultiblocks.EARTH_KILN)
				.inputItem(StItems.CLAY_BRICK.get(), 1)
				.outputItem(Items.BRICK, 1)
				.durationSeconds(4)
				.fuel()
				.save(output);

		// 发酵面团 => 面包
		MultiblockRecipeBuilder.create(save(EARTH_KILN + "bread"))
				.recipePool(StMultiblocks.EARTH_KILN)
				.inputItem(StItems.FERMENTED_DOUGH.get(), 1)
				.outputItem(Items.BREAD, 1)
				.durationSeconds(8)
				.fuel()
				.save(output);

		// 生鸡肉 => 炭香窑鸡
		MultiblockRecipeBuilder.create(save(EARTH_KILN + "charcoal_roasted_chicken"))
				.recipePool(StMultiblocks.EARTH_KILN)
				.inputItem(Items.CHICKEN, 1)
				.outputItem(StFoods.CHARCOAL_ROASTED_CHICKEN.get(), 1)
				.durationSeconds(8)
				.fuel()
				.save(output);

		// 陶制品按干坯对应烧成
		StPitKilnRecipeGen.forEachPottery((dry, result) -> {
			boolean brick = dry == StPotteryItems.DRY_FIREBRICK;
			int count = brick ? 2 : 1;

			MultiblockRecipeBuilder.create(save(EARTH_KILN + result.getId().getPath()))
					.recipePool(StMultiblocks.EARTH_KILN)
					.inputItem(dry.get(), count)
					.outputItem(result.asItem(), count)
					.durationSeconds(brick ? 20 : 16)
					.fuel()
					.save(output);
		});
	}
}