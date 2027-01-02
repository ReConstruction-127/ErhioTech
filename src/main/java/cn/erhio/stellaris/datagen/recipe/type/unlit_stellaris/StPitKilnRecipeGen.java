package cn.erhio.stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.stellaris.api.data.recipe.builder.pit_kiln.PitKilnBatchBuilder;
import cn.erhio.stellaris.api.data.recipe.builder.pit_kiln.PitKilnBuilder;
import cn.erhio.stellaris.api.fluid.FluidAmounts;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitSmeltingRecipe;
import cn.erhio.stellaris.common.register.StMaterialTypes;
import cn.erhio.stellaris.common.register.StMaterials;
import cn.erhio.stellaris.common.register.item.StFoods;
import cn.erhio.stellaris.common.register.item.StPotteryItems;
import cn.erhio.stellaris.common.register.item.StTools;
import cn.erhio.stellaris.datagen.recipe.StRecipeProvider;
import cn.erhio.stellaris.tags.StMaterialTags;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/**
 * 坑窑配方生成器
 */
public class StPitKilnRecipeGen extends StRecipeProvider {
	/**
	 * 初始化坑窑配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public StPitKilnRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 生成全部坑窑配方
	 *
	 * @param output 配方输出
	 */
	public static void addRecipes(RecipeOutput output) {
		PitKilnBatchBuilder.create()
				.bedding(SizedIngredient.of(StPotteryItems.STRAW_BUNDLE.get(), 4))
				.fuel(SizedIngredient.of(ItemTags.LOGS, 4))
				.igniter(igniters())
				.timeSeconds(120)
				.peakTemperature(750)
				.save(output, PitKilnRecipe.DEFAULT_BATCH);

		charcoal(output);
		roastChicken(output);
		smelting(output);
		fire(output, StPotteryItems.COATED_POT, StPotteryItems.GLAZED_POT);

		forEachPottery((dry, result) -> {
			fire(output, dry, result);
		});
	}

	private static void smelting(RecipeOutput output) {
		Ingredient copper = Ingredient.of(StMaterials.COPPER.getItem(StMaterialTypes.CRUSHED_ORE));
		Ingredient tin = Ingredient.of(StMaterials.TIN.getItem(StMaterialTypes.CRUSHED_ORE));
		for (int count = 2; count <= 8; count += 2) {
			int amount = count / 2 * FluidAmounts.INGOT;
			smelting(output, "copper_" + count, "copper", copper, count, Ingredient.EMPTY, 0, 1100, 600, amount, 1085);
			smelting(output, "tin_" + count, "tin", tin, count, Ingredient.EMPTY, 0, 1000, 600, amount, 232);
		}
		smelting(output, "bronze", "bronze", copper, 6, tin, 2, 1100, 900, 4 * FluidAmounts.INGOT, 950);
	}

	private static void smelting(RecipeOutput output, String name, String metal, Ingredient primary, int primaryCount,
			Ingredient secondary, int secondaryCount, int temperature, int time, int amount, int freezingPoint) {
		PitSmeltingRecipe recipe = new PitSmeltingRecipe(
				Ingredient.of(Items.CHARCOAL),
				Ingredient.of(StPotteryItems.FIRED_CRUCIBLE.get()),
				Ingredient.of(StPotteryItems.FIRED_TUYERE.get()),
				igniters(), primary, secondary, 1, 3, 1800, primaryCount, secondaryCount,
				temperature, time, amount, freezingPoint, metal
		);
		output.accept(save("pit_smelting/" + name), recipe, null);
	}

	/**
	 * 两种窑共用干坯与烧成品的对应关系
	 */
	static void forEachPottery(BiConsumer<ItemEntry<?>, ItemEntry<?>> consumer) {
		consumer.accept(StPotteryItems.DRY_POT, StPotteryItems.CERAMIC_POT);
		consumer.accept(StPotteryItems.DRY_CRUCIBLE, StPotteryItems.FIRED_CRUCIBLE);
		consumer.accept(StPotteryItems.DRY_TUYERE, StPotteryItems.FIRED_TUYERE);
		consumer.accept(StPotteryItems.DRY_INGOT_MOLD, StPotteryItems.FIRED_INGOT_MOLD);
		consumer.accept(StPotteryItems.DRY_PICKAXE_MOLD, StPotteryItems.FIRED_PICKAXE_MOLD);
		consumer.accept(StPotteryItems.DRY_AXE_MOLD, StPotteryItems.FIRED_AXE_MOLD);
		consumer.accept(StPotteryItems.DRY_HAMMER_MOLD, StPotteryItems.FIRED_HAMMER_MOLD);
		consumer.accept(StPotteryItems.DRY_SHOVEL_MOLD, StPotteryItems.FIRED_SHOVEL_MOLD);
		consumer.accept(StPotteryItems.DRY_HOE_MOLD, StPotteryItems.FIRED_HOE_MOLD);
		consumer.accept(StPotteryItems.DRY_SWORD_MOLD, StPotteryItems.FIRED_SWORD_MOLD);
		consumer.accept(StPotteryItems.DRY_SAW_MOLD, StPotteryItems.FIRED_SAW_MOLD);
		consumer.accept(StPotteryItems.DRY_FIREBRICK, StPotteryItems.FIRED_FIREBRICK);
	}

	/**
	 * 各批次共用的点火工具与双手燧石
	 */
	private static Ingredient igniters() {
		return CompoundIngredient.of(Ingredient.of(StTools.FIRE_DRILL.get(), Items.FLINT_AND_STEEL),
				Ingredient.of(StMaterialTags.FLINTS));
	}

	/**
	 * 铺草前的可燃原木逐根制炭, 铺草后的两根只作燃料
	 */
	private static void charcoal(RecipeOutput output) {
		ResourceLocation batchId = save("pit_kiln_batch/charcoal");
		PitKilnBatchBuilder.create()
				.bedding(SizedIngredient.of(StPotteryItems.STRAW_BUNDLE.get(), 4))
				.fuel(SizedIngredient.of(ItemTags.LOGS_THAT_BURN, 2))
				.igniter(igniters())
				.timeSeconds(150)
				.peakTemperature(500)
				.save(output, batchId);

		PitKilnBuilder.create(Items.CHARCOAL)
				.ingredient(ItemTags.LOGS_THAT_BURN)
				.batchId(batchId)
				.save(output, save(PIT_KILN + "charcoal_from_log"));
	}

	/**
	 * 生鸡肉单独成窑, 每件原料烤成一份窑鸡
	 */
	private static void roastChicken(RecipeOutput output) {
		ResourceLocation batchId = save("pit_kiln_batch/charcoal_roasted_chicken");
		PitKilnBatchBuilder.create()
				.bedding(SizedIngredient.of(StPotteryItems.STRAW_BUNDLE.get(), 4))
				.fuel(SizedIngredient.of(ItemTags.LOGS_THAT_BURN, 2))
				.igniter(igniters())
				.timeSeconds(60)
				.peakTemperature(200)
				.save(output, batchId);

		PitKilnBuilder.create(StFoods.CHARCOAL_ROASTED_CHICKEN)
				.ingredient(Items.CHICKEN)
				.batchId(batchId)
				.save(output, save(PIT_KILN + "charcoal_roasted_chicken"));
	}

	/**
	 * 每件干坯或已上釉的陶罐对应一件烧成品
	 */
	private static void fire(RecipeOutput output, ItemEntry<?> dry, ItemEntry<?> result) {
		PitKilnBuilder.create(result)
				.ingredient(dry.get())
				.save(output, save(PIT_KILN + result.getId().getPath()));
	}
}