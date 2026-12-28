package cn.erhio.unlit_stellaris.compat.guideme.recipe;

import cn.erhio.unlit_stellaris.common.register.StRecipeTypes;
import cn.erhio.unlit_stellaris.compat.guideme.recipe.knapping.GuideKnappingRecipe;
import guideme.compiler.tags.RecipeTypeMappingSupplier;

/**
 * GuideME 配方类型映射入口
 */
public class StGuideRecipeTypes implements RecipeTypeMappingSupplier {
	/**
	 * 将石器打制配方映射为指南中的配方框
	 *
	 * @param mappings GuideME 配方类型映射表
	 */
	@Override
	public void collect(RecipeTypeMappings mappings) {
		mappings.add(StRecipeTypes.KNAPPING.getRecipeType(), GuideKnappingRecipe::knapping);
	}
}