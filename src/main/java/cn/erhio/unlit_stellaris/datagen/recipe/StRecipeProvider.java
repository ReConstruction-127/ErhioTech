package cn.erhio.unlit_stellaris.datagen.recipe;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StDryingRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StKnappingRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StPitKilnRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StMillingRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.vanilla.StCookingRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.vanilla.StCraftingRecipeGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/**
 * 模组配方的数据生成入口
 */
public class StRecipeProvider extends RecipeProvider {
	protected static final String SHAPED = "crafting/shaped/";
	protected static final String SHAPELESS = "crafting/shapeless/";
	protected static final String COOKING = "cooking/campfire/";
	protected static final String KNAPPING = "knapping/";
	protected static final String DRYING = "drying/";
	protected static final String MILLING = "milling/";
	protected static final String PIT_KILN = "pit_kiln/";

	/**
	 * 初始化配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public StRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 构建模组命名空间内的配方 ID
	 *
	 * @param path 配方相对路径
	 * @return 带模组命名空间的资源标识
	 */
	protected static ResourceLocation save(String path) {
		return StApis.loadResource(path);
	}

	/**
	 * 生成工作台, 烹饪, 打制, 晾晒, 坑窑和研磨配方
	 *
	 * @param output 配方输出
	 */
	@Override
	protected void buildRecipes(@NotNull RecipeOutput output) {
		StCraftingRecipeGen.addRecipes(output);
		StCookingRecipeGen.addRecipes(output);
		StKnappingRecipeGen.addRecipes(output);
		StDryingRecipeGen.addRecipes(output);
		StPitKilnRecipeGen.addRecipes(output);
		StMillingRecipeGen.addRecipes(output);
	}
}
