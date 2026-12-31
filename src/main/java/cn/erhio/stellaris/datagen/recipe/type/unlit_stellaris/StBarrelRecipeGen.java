package cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.stellaris.api.data.recipe.builder.barrel.BarrelBuilder;
import cn.erhio.stellaris.common.register.StFluids;
import cn.erhio.stellaris.common.register.StItems;
import cn.erhio.stellaris.common.register.item.StFoods;
import cn.erhio.stellaris.datagen.recipe.StRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

/**
 * 木桶配方生成器
 */
public class StBarrelRecipeGen extends StRecipeProvider {
	/**
	 * 复用配方输出目录和注册表
	 */
	public StBarrelRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 按单批定义发酵与浸泡
	 */
	public static void addRecipes(RecipeOutput output) {
		// 老面
		BarrelBuilder.create()
				.ingredient(StItems.DOUGH, 1)
				.result(StItems.SOURDOUGH_STARTER.asStack())
				.timeSeconds(90)
				.sealed()
				.spoiled(StFoods.MONSOON_DELIGHT.asStack())
				.save(output, save(BARREL + "sourdough_starter"));

		// 酵母液
		BarrelBuilder.create()
				.ingredient(StItems.SOURDOUGH_STARTER, 1)
				.fluidInput(FluidTags.WATER, 1000)
				.fluidOutput(StFluids.YEAST_LIQUID.getSource(), 1000)
				.timeSeconds(10)
				.save(output, save(BARREL + "yeast_liquid"));

		// 发酵面团
		BarrelBuilder.create()
				.ingredient(StItems.DOUGH, 1)
				.fluidInput(StFluids.YEAST_LIQUID.getSource(), 125)
				.result(StItems.FERMENTED_DOUGH.asStack())
				.maxBatch(8)
				.timeSeconds(30)
				.sealed()
				.save(output, save(BARREL + "fermented_dough"));

		// 泥巴
		BarrelBuilder.create()
				.result(Items.MUD, 8)
				.fluidInput(FluidTags.WATER, 1000)
				.ingredient(Items.DIRT, 8)
				.timeSeconds(30)
				.save(output, save(BARREL + "mud"));
	}
}