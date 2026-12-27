package cn.erhio.erhiotech.datagen.recipe.type.erhiotech;

import cn.erhio.erhiotech.api.data.recipe.builder.drying.DryingBuilder;
import cn.erhio.erhiotech.common.register.EtItems;
import cn.erhio.erhiotech.common.register.item.EtPotteryItems;
import cn.erhio.erhiotech.datagen.recipe.EtRecipeProvider;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

/**
 * 晾晒配方生成器
 */
public class EtDryingRecipeGen extends EtRecipeProvider {
	/**
	 * 初始化晾晒配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public EtDryingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 生成全部晾晒配方
	 *
	 * @param output 配方输出
	 */
	public static void addRecipes(RecipeOutput output) {
		addMaterial(output);
		DryingBuilder.create(EtPotteryItems.STRAW_BUNDLE.get())
				.ingredient(EtItems.PLANT_FIBER)
				.timeSeconds(15)
				.save(output, save(DRYING + "straw_bundle"));

		dryClay(output, EtPotteryItems.WET_POT, EtPotteryItems.DRY_POT);
		dryClay(output, EtPotteryItems.WET_CRUCIBLE, EtPotteryItems.DRY_CRUCIBLE);
		dryClay(output, EtPotteryItems.WET_TUYERE, EtPotteryItems.DRY_TUYERE);
		dryClay(output, EtPotteryItems.WET_MOLD_BLANK, EtPotteryItems.DRY_MOLD_BLANK);
		dryClay(output, EtPotteryItems.WET_INGOT_MOLD, EtPotteryItems.DRY_INGOT_MOLD);
		dryClay(output, EtPotteryItems.WET_PICKAXE_MOLD, EtPotteryItems.DRY_PICKAXE_MOLD);
		dryClay(output, EtPotteryItems.WET_AXE_MOLD, EtPotteryItems.DRY_AXE_MOLD);
		dryClay(output, EtPotteryItems.WET_HAMMER_MOLD, EtPotteryItems.DRY_HAMMER_MOLD);
		dryClay(output, EtPotteryItems.WET_SHOVEL_MOLD, EtPotteryItems.DRY_SHOVEL_MOLD);
		dryClay(output, EtPotteryItems.WET_HOE_MOLD, EtPotteryItems.DRY_HOE_MOLD);
		dryClay(output, EtPotteryItems.WET_SWORD_MOLD, EtPotteryItems.DRY_SWORD_MOLD);
		dryClay(output, EtPotteryItems.WET_SAW_MOLD, EtPotteryItems.DRY_SAW_MOLD);
		dryClay(output, EtPotteryItems.WET_FIREBRICK, EtPotteryItems.DRY_FIREBRICK);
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