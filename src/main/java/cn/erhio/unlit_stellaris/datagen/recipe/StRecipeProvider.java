package cn.erhio.unlit_stellaris.datagen.recipe;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StDryingRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StKnappingRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StPitKilnRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris.StMillingRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.vanilla.StCookingRecipeGen;
import cn.erhio.unlit_stellaris.datagen.recipe.type.vanilla.StCraftingRecipeGen;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.FalseCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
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
     * 同名覆盖原版配方, 保留模组命名空间内的替代配方
     */
	private static final List<String> DISABLED_RECIPES = List.of(
			"crafting_table", "furnace", "campfire", "bread", "brick",
			"acacia_planks", "bamboo_planks", "birch_planks", "cherry_planks",
			"crimson_planks", "dark_oak_planks", "jungle_planks", "mangrove_planks",
			"oak_planks", "spruce_planks", "warped_planks",
			"wooden_sword", "wooden_pickaxe", "wooden_axe", "wooden_shovel", "wooden_hoe",
			"stone_sword", "stone_pickaxe", "stone_axe", "stone_shovel", "stone_hoe"
	);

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
     * 生成恒假条件, 用配方加载器校验后写入原版路径
     */
	@Override
	protected CompletableFuture<?> run(@NotNull CachedOutput output, HolderLookup.Provider registries) {
		JsonObject disabled = new JsonObject();
		ICondition.writeConditions(registries, disabled, FalseCondition.INSTANCE);
		if (Recipe.CONDITIONAL_CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), disabled)
				.getOrThrow().isPresent()) {
			throw new IllegalStateException("Disabled recipe passed its load condition");
		}

		List<CompletableFuture<?>> writes = new ArrayList<>();
		writes.add(super.run(output, registries));
		for (String id : DISABLED_RECIPES) {
			writes.add(DataProvider.saveStable(output, disabled, recipePathProvider.json(StApis.loadVanilla(id))));
		}
		return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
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