package cn.erhio.stellaris.compat.jei.api;

import cn.erhio.stellaris.common.recipe.barrel.BarrelRecipe;
import cn.erhio.stellaris.common.recipe.drying.DryingRecipe;
import cn.erhio.stellaris.common.recipe.knapping.KnappingRecipe;
import cn.erhio.stellaris.common.recipe.milling.MillingRecipe;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitSmeltingRecipe;
import cn.erhio.stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.stellaris.common.register.StRecipeTypes;
import lombok.experimental.UtilityClass;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * 将模组配方类型对应到 JEI 分类
 */
@UtilityClass
public class JeiRecipeType {
	public final RecipeType<RecipeHolder<KnappingRecipe>> KNAPPING;
	public final RecipeType<RecipeHolder<DryingRecipe>> DRYING;
	public final RecipeType<RecipeHolder<PitKilnRecipe>> PIT_KILN;
	public final RecipeType<RecipeHolder<PitSmeltingRecipe>> PIT_SMELTING;
	public final RecipeType<RecipeHolder<BarrelRecipe>> BARREL;
	public final RecipeType<RecipeHolder<MillingRecipe>> MILLING;
	public final RecipeType<RecipeHolder<ProcessingRecipe>> PROCESSING;

	static {
		KNAPPING = addType(StRecipeTypes.KNAPPING.getRecipeType());
		DRYING = addType(StRecipeTypes.DRYING.getRecipeType());
		PIT_KILN = addType(StRecipeTypes.PIT_KILN.getRecipeType());
		PIT_SMELTING = addType(StRecipeTypes.PIT_SMELTING.getRecipeType());
		BARREL = addType(StRecipeTypes.BARREL.getRecipeType());
		MILLING = addType(StRecipeTypes.MILLING.getRecipeType());
		PROCESSING = addType(StRecipeTypes.PROCESSING.getRecipeType());
	}

	/**
	 * 从游戏配方类型创建 JEI 配方类型
	 *
	 * @param <T>    对应的配方类
	 * @param recipe 游戏配方类型
	 * @return 使用配方条目的 JEI 配方类型
	 */
	private <T extends Recipe<?>> RecipeType<RecipeHolder<T>> addType(net.minecraft.world.item.crafting.RecipeType<T> recipe) {
		return RecipeType.createFromVanilla(recipe);
	}
}