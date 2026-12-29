package cn.erhio.stellaris.datagen.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.WithConditions;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class MultiblockRecipeOutput implements RecipeOutput {
	private final CachedOutput cache;
	private final HolderLookup.Provider registries;
	private final PackOutput.PathProvider pathProvider;
	private final Set<ResourceLocation> ids = new HashSet<>();
	private final List<CompletableFuture<?>> writes = new ArrayList<>();

	public MultiblockRecipeOutput(CachedOutput cache, HolderLookup.Provider registries, PackOutput output) {
		this.cache = cache;
		this.registries = registries;
		pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipes");
	}

	// 编码配方并写入 MMCR 读取的 recipes 目录
	@Override
	public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
		if (!ids.add(id)) {
			throw new IllegalStateException("Duplicate multiblock recipe " + id);
		}
		writes.add(DataProvider.saveStable(cache, registries, Recipe.CONDITIONAL_CODEC, Optional.of(new WithConditions<>(recipe, conditions)), pathProvider.json(id)));
	}

	// 多方块配方不生成进度
	@Override
	public Advancement.Builder advancement() {
		return Advancement.Builder.recipeAdvancement();
	}

	// 等待所有配方写完
	public CompletableFuture<?> finish() {
		return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
	}
}