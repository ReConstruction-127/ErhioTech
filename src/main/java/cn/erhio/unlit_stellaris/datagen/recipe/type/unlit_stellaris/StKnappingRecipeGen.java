package cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.unlit_stellaris.api.data.recipe.builder.knapping.Catalyst;
import cn.erhio.unlit_stellaris.api.data.recipe.builder.knapping.KnappingBuilder;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.common.register.item.StToolHeads;
import cn.erhio.unlit_stellaris.common.register.item.StTools;
import cn.erhio.unlit_stellaris.datagen.recipe.StRecipeProvider;
import cn.erhio.unlit_stellaris.tags.StItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;

import java.util.concurrent.CompletableFuture;

/**
 * 工具头打制配方生成器
 */
public class StKnappingRecipeGen extends StRecipeProvider {
	/**
	 * 初始化工具头打制配方生成器
	 *
	 * @param output 数据包输出位置
	 * @param future 注册表查询的异步结果
	 */
	public StKnappingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> future) {
		super(output, future);
	}

	/**
	 * 生成全部工具头打制配方
	 *
	 * @param output 配方输出
	 */
	public static void addRecipes(RecipeOutput output) {
		addStoneTools(output);
	}

	/**
	 * 生成全部石制工具头的打制配方
	 */
	private static void addStoneTools(RecipeOutput output) {
		String stone = "stone/";

		// 石制锤子
		KnappingBuilder.create(StToolHeads.STONE_HAMMER_HEAD)
				.pattern("       ")
				.pattern(" ##### ")
				.pattern("#######")
				.pattern("#######")
				.pattern("#######")
				.pattern(" ##### ")
				.pattern("       ")
				.material(StItemTags.STONE_PIECES, 4)
				.catalyst(Catalyst.ofItem(StItems.FLINT_FLAKE))
				.catalyst(Catalyst.ofItem(StTools.STONE_HAMMER, 1, 1))
				.save(output, save(KNAPPING + stone + "hammer"));

		// 石制斧头
		KnappingBuilder.create(StToolHeads.STONE_AXE_HEAD)
				.pattern("##     ")
				.pattern("####   ")
				.pattern("###### ")
				.pattern("#######")
				.pattern("###### ")
				.pattern("####   ")
				.pattern("##     ")
				.material(StItemTags.STONE_PIECES, 3)
				.catalyst(Catalyst.ofItem(StItems.FLINT_FLAKE))
				.catalyst(Catalyst.ofItem(StTools.STONE_HAMMER, 1, 1))
				.save(output, save(KNAPPING + stone + "axe"));

		// 石制镐头
		KnappingBuilder.create(StToolHeads.STONE_PICKAXE_HEAD)
				.pattern("       ")
				.pattern("  ###  ")
				.pattern(" ##### ")
				.pattern("#######")
				.pattern("## # ##")
				.pattern("#     #")
				.pattern("       ")
				.material(StItemTags.STONE_PIECES, 3)
				.catalyst(Catalyst.ofItem(StItems.FLINT_FLAKE))
				.catalyst(Catalyst.ofItem(StTools.STONE_HAMMER, 1, 1))
				.save(output, save(KNAPPING + stone + "pickaxe"));

		// 石制铲头
		KnappingBuilder.create(StToolHeads.STONE_SHOVEL_HEAD)
				.pattern("  ###  ")
				.pattern("  ###  ")
				.pattern(" ##### ")
				.pattern(" ##### ")
				.pattern(" ##### ")
				.pattern("  ###  ")
				.pattern("   #   ")
				.material(StItemTags.STONE_PIECES, 2)
				.catalyst(Catalyst.ofItem(StItems.FLINT_FLAKE))
				.catalyst(Catalyst.ofItem(StTools.STONE_HAMMER, 1, 1))
				.save(output, save(KNAPPING + stone + "shovel"));

		// 石制锄头
		KnappingBuilder.create(StToolHeads.STONE_HOE_HEAD)
				.pattern("       ")
				.pattern(" ##### ")
				.pattern("###### ")
				.pattern("##  ## ")
				.pattern("##     ")
				.pattern("#      ")
				.pattern("       ")
				.material(StItemTags.STONE_PIECES, 2)
				.catalyst(Catalyst.ofItem(StItems.FLINT_FLAKE))
				.catalyst(Catalyst.ofItem(StTools.STONE_HAMMER, 1, 1))
				.save(output, save(KNAPPING + stone + "hoe"));

		// 石制剑头
		KnappingBuilder.create(StToolHeads.STONE_SWORD_HEAD)
				.pattern("   #   ")
				.pattern("  ###  ")
				.pattern("  ###  ")
				.pattern("  ###  ")
				.pattern("  ###  ")
				.pattern(" ##### ")
				.pattern("   #   ")
				.material(StItemTags.STONE_PIECES, 3)
				.catalyst(Catalyst.ofItem(StItems.FLINT_FLAKE))
				.catalyst(Catalyst.ofItem(StTools.STONE_HAMMER, 1, 1))
				.save(output, save(KNAPPING + stone + "sword"));
	}
}