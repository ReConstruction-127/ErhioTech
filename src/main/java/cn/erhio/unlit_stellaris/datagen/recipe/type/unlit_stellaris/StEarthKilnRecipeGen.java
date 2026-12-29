package cn.erhio.unlit_stellaris.datagen.recipe.type.unlit_stellaris;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.register.StItems;
import cn.erhio.unlit_stellaris.common.register.item.StFoods;
import cn.erhio.unlit_stellaris.common.register.item.StPotteryItems;
import cn.erhio.unlit_stellaris.common.register.multiblock.StMultiblocks;
import cn.howxu.mmcr.api.recipe.ItemInput;
import cn.howxu.mmcr.api.recipe.ItemOutput;
import cn.howxu.mmcr.api.recipe.MachineRecipeJson;
import cn.howxu.mmcr.api.recipe.requirement.ItemRequirement;
import cn.howxu.mmcr.api.recipe.requirement.MachineRequirement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 土窑加工配方使用 MMCR 的独立数据包目录
 */
@RequiredArgsConstructor
public class StEarthKilnRecipeGen implements DataProvider {
	private final PackOutput output;
	private final CompletableFuture<HolderLookup.Provider> lookup;

	/**
	 * 生成制炭, 烧陶, 建材和食物配方
	 */
	@Override
	public CompletableFuture<?> run(CachedOutput cache) {
		return lookup.thenCompose((registries) -> {
			List<CompletableFuture<?>> writes = new ArrayList<>();
			writes.add(save(cache, registries, "charcoal", 180,
					new ItemInput(Ingredient.of(ItemTags.LOGS_THAT_BURN), 8),
					new ItemInput(StPotteryItems.STRAW_BUNDLE.get(), 2), new ItemOutput(Items.CHARCOAL, 10)));

			StPitKilnRecipeGen.forEachPottery((dry, result) -> {
				boolean brick = dry == StPotteryItems.DRY_FIREBRICK;
				int count = brick ? 4 : 2;
				writes.add(fire(cache, registries, result.getId().getPath(), dry, count, result, count, brick ? 90 : 75));
			});
			writes.add(fire(cache, registries, "brick", Items.CLAY_BALL, 8, Items.BRICK, 8, 60));
			writes.add(fire(cache, registries, "bread", StItems.WHEAT_FLOUR, 8, Items.BREAD, 4, 45));
			writes.add(fire(cache, registries, "charcoal_roasted_chicken", Items.CHICKEN, 4, StFoods.CHARCOAL_ROASTED_CHICKEN, 4, 45));
			return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
		});
	}

	/**
	 * 每炉消耗一个木炭, 原料与成品数量分别指定
	 */
	private CompletableFuture<?> fire(CachedOutput cache, HolderLookup.Provider registries, String path,
									  ItemLike input, int amount, ItemLike result, int count, int seconds) {
		return save(cache, registries, path, seconds, new ItemInput(input.asItem(), amount),
				new ItemInput(Items.CHARCOAL, 1), new ItemOutput(result.asItem(), count));
	}

	/**
	 * 通过 MMCR 编解码器生成并回读校验每条配方
	 */
	private CompletableFuture<?> save(CachedOutput cache, HolderLookup.Provider registries, String path,
									  int seconds, ItemInput input, ItemInput fuel, ItemOutput result) {
		ResourceLocation id = StApis.loadResource("earth_kiln/" + path);
		ResourceLocation pool = StMultiblocks.EARTH_KILN.getId();
		List<MachineRequirement> requirements = List.of(ItemRequirement.input(input),
				ItemRequirement.input(fuel), ItemRequirement.output(result));
		JsonObject json = new JsonObject();
		json.addProperty("type", MachineRecipeJson.TYPE.toString());
		json.addProperty("recipe_pool", pool.toString());
		json.addProperty("tick_time", seconds * 20);
		json.add("requirements", MachineRequirement.CODEC.listOf()
				.encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), requirements).getOrThrow());

		// 使用与数据包重载相同的解析路径, 无效配方在生成时失败
		MachineRecipeJson.parse(id, json, registries, pool::equals);
		PackOutput.PathProvider files = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipes");
		return DataProvider.saveStable(cache, json, files.json(id));
	}

	/**
	 * 在生成日志中区分机器配方与原版配方
	 */
	@Override
	public String getName() {
		return "Earth Kiln Recipes";
	}
}