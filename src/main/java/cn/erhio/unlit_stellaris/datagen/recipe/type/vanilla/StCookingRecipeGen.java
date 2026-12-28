package cn.erhio.unlit_stellaris.datagen.recipe.type.vanilla;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.register.item.StFoods;
import cn.erhio.unlit_stellaris.datagen.recipe.StRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.neoforged.neoforge.common.conditions.FalseCondition;

import java.util.concurrent.CompletableFuture;

/**
 * 营火烹饪配方生成器
 */
public class StCookingRecipeGen extends StRecipeProvider {
	/**
	 * 营火烹饪时间
	 */
	private static final int COOKING_TIME = 300;

	/**
	 * 初始化营火烹饪配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public StCookingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 禁用原版熔炉制炭并生成营火烹饪配方
	 */
	public static void addRecipes(RecipeOutput output) {
		// 同 ID 覆盖原版制炭配方, 重载数据包时也跳过加载
		output.accept(StApis.loadVanilla("charcoal"), new SmeltingRecipe(
				"", CookingBookCategory.MISC, Ingredient.of(ItemTags.LOGS_THAT_BURN),
				Items.CHARCOAL.getDefaultInstance(), 0.15F, 200
		), null, FalseCondition.INSTANCE);

		// 牛肉->熟牛排
		SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(StFoods.BEEF_SLICE), RecipeCategory.FOOD, StFoods.COOKED_BEEF_SLICE, 0.15F, COOKING_TIME)
				.unlockedBy("slice", has(StFoods.BEEF_SLICE))
				.save(output, save(COOKING + "food/slice/beef"));

		// 鸡肉->熟鸡排
		SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(StFoods.CHICKEN_SLICE), RecipeCategory.FOOD, StFoods.COOKED_CHICKEN_SLICE, 0.15F, COOKING_TIME)
				.unlockedBy("slice", has(StFoods.CHICKEN_SLICE))
				.save(output, save(COOKING + "food/slice/chicken"));

		// 羊肉->熟羊排
		SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(StFoods.MUTTON_SLICE), RecipeCategory.FOOD, StFoods.COOKED_MUTTON_SLICE, 0.15F, COOKING_TIME)
				.unlockedBy("slice", has(StFoods.MUTTON_SLICE))
				.save(output, save(COOKING + "food/slice/mutton"));

		// 猪肉->熟猪排
		SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(StFoods.PORKCHOP_SLICE), RecipeCategory.FOOD, StFoods.COOKED_PORKCHOP_SLICE, 0.15F, COOKING_TIME)
				.unlockedBy("slice", has(StFoods.PORKCHOP_SLICE))
				.save(output, save(COOKING + "food/slice/porkchop"));

		// 兔肉->熟兔排
		SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(StFoods.RABBIT_SLICE), RecipeCategory.FOOD, StFoods.COOKED_RABBIT_SLICE, 0.15F, COOKING_TIME)
				.unlockedBy("slice", has(StFoods.RABBIT_SLICE))
				.save(output, save(COOKING + "food/slice/rabbit"));
	}
}