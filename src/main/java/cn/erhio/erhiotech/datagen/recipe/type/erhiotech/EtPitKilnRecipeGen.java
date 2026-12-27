package cn.erhio.erhiotech.datagen.recipe.type.erhiotech;

import cn.erhio.erhiotech.api.data.recipe.builder.pit_kiln.PitKilnBatchBuilder;
import cn.erhio.erhiotech.api.data.recipe.builder.pit_kiln.PitKilnBuilder;
import cn.erhio.erhiotech.common.register.item.EtPotteryItems;
import cn.erhio.erhiotech.common.register.item.EtTools;
import cn.erhio.erhiotech.datagen.recipe.EtRecipeProvider;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.concurrent.CompletableFuture;

/**
 * 坑窑配方生成器
 */
public class EtPitKilnRecipeGen extends EtRecipeProvider {
	private static final ResourceLocation POTTERY = save(PIT_KILN_BATCH + "pottery");

	/**
	 * 初始化坑窑配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public EtPitKilnRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 生成全部坑窑配方
	 *
	 * @param output 配方输出
	 */
	public static void addRecipes(RecipeOutput output) {
		PitKilnBatchBuilder.create()
				.bedding(SizedIngredient.of(EtPotteryItems.STRAW_BUNDLE.get(), 4))
				.fuel(SizedIngredient.of(ItemTags.LOGS, 4))
				.igniter(Ingredient.of(EtTools.FIRE_DRILL.get(), Items.FLINT_AND_STEEL))
				.duration(120 * 20)
				.peakTemperature(750)
				.save(output, POTTERY);

		fire(output, EtPotteryItems.DRY_POT, EtPotteryItems.FIRED_POT);
		fire(output, EtPotteryItems.DRY_CRUCIBLE, EtPotteryItems.FIRED_CRUCIBLE);
		fire(output, EtPotteryItems.DRY_TUYERE, EtPotteryItems.FIRED_TUYERE);
		fire(output, EtPotteryItems.DRY_INGOT_MOLD, EtPotteryItems.FIRED_INGOT_MOLD);
		fire(output, EtPotteryItems.DRY_PICKAXE_MOLD, EtPotteryItems.FIRED_PICKAXE_MOLD);
		fire(output, EtPotteryItems.DRY_AXE_MOLD, EtPotteryItems.FIRED_AXE_MOLD);
		fire(output, EtPotteryItems.DRY_HAMMER_MOLD, EtPotteryItems.FIRED_HAMMER_MOLD);
		fire(output, EtPotteryItems.DRY_SHOVEL_MOLD, EtPotteryItems.FIRED_SHOVEL_MOLD);
		fire(output, EtPotteryItems.DRY_HOE_MOLD, EtPotteryItems.FIRED_HOE_MOLD);
		fire(output, EtPotteryItems.DRY_SWORD_MOLD, EtPotteryItems.FIRED_SWORD_MOLD);
		fire(output, EtPotteryItems.DRY_SAW_MOLD, EtPotteryItems.FIRED_SAW_MOLD);
		fire(output, EtPotteryItems.DRY_FIREBRICK, EtPotteryItems.FIRED_FIREBRICK);
	}

	/**
	 * 一件干坯对应一件烧成品
	 */
	private static void fire(RecipeOutput output, ItemEntry<?> dry, ItemEntry<?> result) {
		PitKilnBuilder.create(result.asStack())
				.ingredient(Ingredient.of(dry.get()))
				.batch(POTTERY)
				.save(output, save(PIT_KILN + result.getId().getPath()));
	}
}