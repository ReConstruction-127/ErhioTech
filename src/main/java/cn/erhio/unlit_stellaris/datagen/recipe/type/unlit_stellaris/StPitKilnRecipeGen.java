package cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.unlit_stellaris.api.data.recipe.builder.pit_kiln.PitKilnBatchBuilder;
import cn.erhio.unlit_stellaris.api.data.recipe.builder.pit_kiln.PitKilnBuilder;
import cn.erhio.unlit_stellaris.common.recipe.pit_kiln.PitKilnRecipe;
import cn.erhio.unlit_stellaris.common.register.item.StPotteryItems;
import cn.erhio.unlit_stellaris.common.register.item.StTools;
import cn.erhio.unlit_stellaris.datagen.recipe.StRecipeProvider;
import cn.erhio.unlit_stellaris.tags.StMaterialTags;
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

		fire(output, StPotteryItems.DRY_POT, StPotteryItems.CERAMIC_POT);
		fire(output, StPotteryItems.DRY_CRUCIBLE, StPotteryItems.FIRED_CRUCIBLE);
		fire(output, StPotteryItems.DRY_TUYERE, StPotteryItems.FIRED_TUYERE);
		fire(output, StPotteryItems.DRY_INGOT_MOLD, StPotteryItems.FIRED_INGOT_MOLD);
		fire(output, StPotteryItems.DRY_PICKAXE_MOLD, StPotteryItems.FIRED_PICKAXE_MOLD);
		fire(output, StPotteryItems.DRY_AXE_MOLD, StPotteryItems.FIRED_AXE_MOLD);
		fire(output, StPotteryItems.DRY_HAMMER_MOLD, StPotteryItems.FIRED_HAMMER_MOLD);
		fire(output, StPotteryItems.DRY_SHOVEL_MOLD, StPotteryItems.FIRED_SHOVEL_MOLD);
		fire(output, StPotteryItems.DRY_HOE_MOLD, StPotteryItems.FIRED_HOE_MOLD);
		fire(output, StPotteryItems.DRY_SWORD_MOLD, StPotteryItems.FIRED_SWORD_MOLD);
		fire(output, StPotteryItems.DRY_SAW_MOLD, StPotteryItems.FIRED_SAW_MOLD);
		fire(output, StPotteryItems.DRY_FIREBRICK, StPotteryItems.FIRED_FIREBRICK);
	}

	/**
	 * 烧陶和制炭共用的点火工具与双手燧石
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
	 * 一件干坯对应一件烧成品
	 */
	private static void fire(RecipeOutput output, ItemEntry<?> dry, ItemEntry<?> result) {
		PitKilnBuilder.create(result)
				.ingredient(dry.get())
				.save(output, save(PIT_KILN + result.getId().getPath()));
	}
}