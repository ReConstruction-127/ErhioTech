package cn.erhio.stellaris.datagen.recipe;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris.StBarrelRecipeGen;
import cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris.StDryingRecipeGen;
import cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris.StKnappingRecipeGen;
import cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris.StMillingRecipeGen;
import cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris.StMultiblockRecipeGen;
import cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris.StPitKilnRecipeGen;
import cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris.StProcessingRecipeGen;
import cn.erhio.stellaris.datagen.recipe.type.vanilla.StCookingRecipeGen;
import cn.erhio.stellaris.datagen.recipe.type.vanilla.StCraftingRecipeGen;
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
	protected static final String BARREL = "barrel/";
	protected static final String MILLING = "milling/";
	protected static final String PROCESSING = "processing/";
	protected static final String PIT_KILN = "pit_kiln/";
	protected static final String COKE_OVEN = "coke_oven/";
	protected static final String EARTH_KILN = "earth_kiln/";

	/**
	 * 同名覆盖原版配方, 保留模组命名空间内的替代配方
	 */
	private static final List<String> DISABLED_RECIPES = disabledRecipes();
	private final PackOutput packOutput;

	/**
	 * 按原版配方 ID 禁用直炼, 不影响装备回收
	 */
	private static List<String> disabledRecipes() {
		List<String> ids = new ArrayList<>(List.of(
				"crafting_table", "furnace", "campfire", "bread", "brick",
				"acacia_planks", "bamboo_planks", "birch_planks", "cherry_planks",
				"crimson_planks", "dark_oak_planks", "jungle_planks", "mangrove_planks",
				"oak_planks", "spruce_planks", "warped_planks",
				"wooden_sword", "wooden_pickaxe", "wooden_axe", "wooden_shovel", "wooden_hoe",
				"stone_sword", "stone_pickaxe", "stone_axe", "stone_shovel", "stone_hoe"
		));
		for (String method : List.of("smelting", "blasting")) {
			for (String metal : List.of("copper", "iron", "gold")) {
				String prefix = metal + "_ingot_from_" + method + "_";
				ids.add(prefix + metal + "_ore");
				ids.add(prefix + "deepslate_" + metal + "_ore");
				ids.add(prefix + "raw_" + metal);
			}
			ids.add("gold_ingot_from_" + method + "_nether_gold_ore");
			for (String ore : List.of("coal", "diamond", "emerald", "lapis", "redstone")) {
				String result = ore.equals("lapis") ? "lapis_lazuli" : ore;
				String prefix = result + "_from_" + method + "_";
				ids.add(prefix + ore + "_ore");
				ids.add(prefix + "deepslate_" + ore + "_ore");
			}
		}
		// 下界石英和下界合金碎片使用独立命名
		ids.addAll(List.of("quartz", "quartz_from_blasting", "netherite_scrap", "netherite_scrap_from_blasting"));
		return List.copyOf(ids);
	}

	/**
	 * 初始化配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public StRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
		packOutput = output;
	}

	/**
	 * 生成配方, 禁用条件和多方块配方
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
		MultiblockRecipeOutput multiblock = new MultiblockRecipeOutput(output, registries, packOutput);
		StMultiblockRecipeGen.addRecipes(multiblock);
		writes.add(multiblock.finish());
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
		StBarrelRecipeGen.addRecipes(output);
		StMillingRecipeGen.addRecipes(output);
		StProcessingRecipeGen.addRecipes(output);
	}
}