package cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.stellaris.api.data.recipe.builder.milling.MillingBuilder;
import cn.erhio.stellaris.common.register.StItems;
import cn.erhio.stellaris.common.register.StMaterialTypes;
import cn.erhio.stellaris.common.register.StMaterials;
import cn.erhio.stellaris.common.register.item.StProcessingItems;
import cn.erhio.stellaris.datagen.recipe.StRecipeProvider;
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
		MillingBuilder.create(StProcessingItems.GROUND_BARK, 1)
				.ingredient(StProcessingItems.BARK)
				.turns(4)
				.save(output, save(MILLING + "ground_bark"));
		MillingBuilder.create(StMaterials.COPPER.getItem(StMaterialTypes.CRUSHED_ORE), 10)
				.ingredient(Items.RAW_COPPER)
				.turns(8)
				.save(output, save(MILLING + "crushed_copper"));
		MillingBuilder.create(StMaterials.TIN.getItem(StMaterialTypes.CRUSHED_ORE), 10)
				.ingredient(StMaterials.TIN.getRawOre())
				.turns(8)
				.save(output, save(MILLING + "crushed_tin"));
		MillingBuilder.create(StItems.WHEAT_FLOUR, 2)
				.ingredient(Items.WHEAT)
				.turns(4)
				.save(output, save(MILLING + "wheat_flour"));
	}
}