package cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.unlit_stellaris.api.data.recipe.builder.milling.MillingBuilder;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.datagen.recipe.StRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

/**
 * 研磨配方生成
 */
public class StMillingRecipeGen extends StRecipeProvider {
	/**
	 * 沿用统一配方输出目录和注册表
	 */
	public StMillingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 生成石磨的原料, 产量, 每件摇磨次数
	 */
	public static void addRecipes(RecipeOutput output) {
		MillingBuilder.create(StItems.WHEAT_FLOUR, 2)
				.ingredient(Items.WHEAT)
				.turns(5)
				.save(output, save(MILLING + "wheat_flour"));
	}
}