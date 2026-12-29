package cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.unlit_stellaris.api.data.recipe.builder.drying.DryingBuilder;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.common.register.item.StPotteryItems;
import cn.erhio.unlit_stellaris.common.register.item.StProcessingItems;
import cn.erhio.unlit_stellaris.datagen.recipe.StRecipeProvider;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

/**
 * 晾晒配方生成器
 */
public class StDryingRecipeGen extends StRecipeProvider {
	/**
	 * 初始化晾晒配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public StDryingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 生成全部晾晒配方
	 *
	 * @param output 配方输出
	 */
	public static void addRecipes(RecipeOutput output) {
		addMaterial(output);
		DryingBuilder.create(StProcessingItems.DRY_HIDE.get())
				.ingredient(StProcessingItems.TANNED_HIDE)
				.timeSeconds(120)
				.save(output, save(DRYING + "dry_hide"));
		DryingBuilder.create(StPotteryItems.STRAW_BUNDLE.get())
				.ingredient(StItems.PLANT_FIBER)
				.timeSeconds(15)
				.save(output, save(DRYING + "straw_bundle"));

		dryClay(output, StPotteryItems.WET_POT, StPotteryItems.DRY_POT);
		dryClay(output, StPotteryItems.WET_CRUCIBLE, StPotteryItems.DRY_CRUCIBLE);
		dryClay(output, StPotteryItems.WET_TUYERE, StPotteryItems.DRY_TUYERE);
		dryClay(output, StPotteryItems.WET_MOLD_BLANK, StPotteryItems.DRY_MOLD_BLANK);
		dryClay(output, StPotteryItems.WET_INGOT_MOLD, StPotteryItems.DRY_INGOT_MOLD);
		dryClay(output, StPotteryItems.WET_PICKAXE_MOLD, StPotteryItems.DRY_PICKAXE_MOLD);
		dryClay(output, StPotteryItems.WET_AXE_MOLD, StPotteryItems.DRY_AXE_MOLD);
		dryClay(output, StPotteryItems.WET_HAMMER_MOLD, StPotteryItems.DRY_HAMMER_MOLD);
		dryClay(output, StPotteryItems.WET_SHOVEL_MOLD, StPotteryItems.DRY_SHOVEL_MOLD);
		dryClay(output, StPotteryItems.WET_HOE_MOLD, StPotteryItems.DRY_HOE_MOLD);
		dryClay(output, StPotteryItems.WET_SWORD_MOLD, StPotteryItems.DRY_SWORD_MOLD);
		dryClay(output, StPotteryItems.WET_SAW_MOLD, StPotteryItems.DRY_SAW_MOLD);
		dryClay(output, StPotteryItems.WET_FIREBRICK, StPotteryItems.DRY_FIREBRICK);
	}

	/**
	 * 为一对湿坯和干坯生成一分钟的晾晒配方
	 *
	 * @param output 配方输出
	 * @param wet    湿坯条目
	 * @param dry    干坯条目
	 */
	private static void dryClay(RecipeOutput output, ItemEntry<?> wet, ItemEntry<?> dry) {
		DryingBuilder.create(dry.get())
				.ingredient(wet)
				.timeSeconds(60)
				.save(output, save(DRYING + dry.getId().getPath()));
	}

	/**
	 * 生成小麦晾晒为木棍的配方
	 *
	 * @param output 配方输出
	 */
	private static void addMaterial(RecipeOutput output) {
		// 小麦->木棍
		DryingBuilder.create(Items.STICK)
				.ingredient(Items.WHEAT)
				.timeSeconds(5)
				.save(output, save(DRYING + "wheat"));
	}
}