package cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.recipe.processing.ProcessingRecipe;
import cn.erhio.unlit_stellaris.common.register.StFluids;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.common.register.StMaterials;
import cn.erhio.unlit_stellaris.common.register.item.StPotteryItems;
import cn.erhio.unlit_stellaris.common.register.item.StProcessingItems;
import cn.erhio.unlit_stellaris.common.register.item.StTools;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * 石面操作, 剥皮, 木槽和煮灰配方
 */
public class StProcessingRecipeGen {
	/**
     * 按单次操作或整槽列出投入与产物
     */
	public static void addRecipes(RecipeOutput output) {
		stone(output, "needle", Items.BONE, 1, ItemStack.EMPTY, StProcessingItems.BONE_NEEDLE.asStack(2), ItemStack.EMPTY, 1);
		stone(output, "sift", StItems.WOOD_ASH, 2, StProcessingItems.FIBER_SIEVE.asStack(),
				StProcessingItems.FINE_ASH.asStack(2), StProcessingItems.CHARCOAL_BITS.asStack(), 1);
		stone(output, "flesh", StItems.RAW_HIDE, 1, StTools.FLINT_KNIFE.asStack(),
				StProcessingItems.FLESHED_HIDE.asStack(), StProcessingItems.ANIMAL_FAT.asStack(), 1);
		stone(output, "copper", Items.RAW_COPPER, 1, StTools.STONE_HAMMER.asStack(),
				StProcessingItems.CRUSHED_COPPER.asStack(8), ItemStack.EMPTY, 4);
		stone(output, "tin", StMaterials.TIN.getRawOre(), 1, StTools.STONE_HAMMER.asStack(),
				StProcessingItems.CRUSHED_TIN.asStack(8), ItemStack.EMPTY, 4);
		stone(output, "coat", StPotteryItems.CERAMIC_POT, 1, StPotteryItems.ASH_GLAZE.asStack(),
				StPotteryItems.COATED_POT.asStack(), ItemStack.EMPTY, 1);

		Fluid lye = StFluids.LYE.getSource();
		Fluid tannin = StFluids.TANNIN.getSource();
		bath(output, "leach", StProcessingItems.FINE_ASH, 2, Fluids.WATER, lye, 60,
				StProcessingItems.ASH_RESIDUE.asStack(), ItemStack.EMPTY, StProcessingItems.FIBER_SIEVE.asStack());
		bath(output, "dehair", StProcessingItems.FLESHED_HIDE, 2, lye, StFluids.SPENT_LYE.getSource(), 120,
				StProcessingItems.DEHAIRED_HIDE.asStack(2), StProcessingItems.ANIMAL_HAIR.asStack(2), ItemStack.EMPTY);
		bath(output, "wash", StProcessingItems.DEHAIRED_HIDE, 2, Fluids.WATER, StFluids.DIRTY_WATER.getSource(), 30,
				StProcessingItems.CLEAN_HIDE.asStack(2), ItemStack.EMPTY, ItemStack.EMPTY);
		bath(output, "tannin", StProcessingItems.GROUND_BARK, 4, Fluids.WATER, tannin, 90,
				StProcessingItems.SPENT_BARK.asStack(), ItemStack.EMPTY, ItemStack.EMPTY);
		bath(output, "tan", StProcessingItems.CLEAN_HIDE, 2, tannin, StFluids.SPENT_TANNIN.getSource(), 240,
				StProcessingItems.TANNED_HIDE.asStack(2), ItemStack.EMPTY, ItemStack.EMPTY);

		save(output, "glaze", new ProcessingRecipe("trough", Ingredient.of(Items.CLAY_BALL), 1,
				StProcessingItems.FINE_ASH.asStack(), StPotteryItems.ASH_GLAZE.asStack(2), ItemStack.EMPTY,
				Fluids.WATER, 250, Fluids.EMPTY, 0, 1));
		save(output, "strip", new ProcessingRecipe("strip", Ingredient.of(ItemTags.LOGS), 1, StTools.FLINT_KNIFE.asStack(),
				StProcessingItems.BARK.asStack(2), ItemStack.EMPTY, Fluids.EMPTY, 0, Fluids.EMPTY, 0, 1));
		save(output, "potash", new ProcessingRecipe("boil", Ingredient.of(StPotteryItems.CERAMIC_POT, StPotteryItems.GLAZED_POT),
				1, ItemStack.EMPTY, StProcessingItems.CRUDE_POTASH.asStack(), ItemStack.EMPTY, lye, 1000, Fluids.EMPTY, 2400, 1));
	}

	/**
     * 石面加工按最后一次操作结算
     */
	private static void stone(RecipeOutput output, String id, ItemLike input, int count, ItemStack tool,
							  ItemStack result, ItemStack extra, int strikes) {
		save(output, id, new ProcessingRecipe("stone", Ingredient.of(input), count, tool, result, extra,
				Fluids.EMPTY, 0, Fluids.EMPTY, 0, strikes));
	}

	/**
     * 整桶浸泡后保留等量浴液, 秒换算为刻
     */
	private static void bath(RecipeOutput output, String id, ItemLike input, int count, Fluid bath,
							 Fluid liquid, int seconds, ItemStack result, ItemStack extra, ItemStack filter) {
		save(output, id, new ProcessingRecipe("trough", Ingredient.of(input), count, filter, result, extra,
				bath, 1000, liquid, seconds * 20, 1));
	}

	/**
     * 将工艺交给原版配方输出
     */
	private static void save(RecipeOutput output, String id, ProcessingRecipe recipe) {
		output.accept(StApis.loadResource("processing/" + id), recipe, null);
	}
}