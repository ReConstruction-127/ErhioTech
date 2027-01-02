package cn.erhio.stellaris.common.recipe.pit_kiln;

import cn.erhio.stellaris.common.block.pit_kiln.PitSmelting;
import cn.erhio.stellaris.common.register.StRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
@AllArgsConstructor
public class PitSmeltingRecipe implements Recipe<RecipeInput> {
	private final List<SizedIngredient> inputs;
	private final FluidStack result;
	private final int burnTime;
	private final int temperature;
	private final int time;
	private final int freezingPoint;

	private static final Codec<Integer> POSITIVE_INT = Codec.intRange(1, Integer.MAX_VALUE);

	public static final MapCodec<PitSmeltingRecipe> CODEC = RecordCodecBuilder.<PitSmeltingRecipe>mapCodec((instance) -> {
		return instance.group(
				SizedIngredient.FLAT_CODEC.listOf().fieldOf("ingredients").forGetter(PitSmeltingRecipe::getInputs),
				FluidStack.CODEC.fieldOf("result").forGetter(PitSmeltingRecipe::getResult),
				POSITIVE_INT.fieldOf("burn_time").forGetter(PitSmeltingRecipe::getBurnTime),
				POSITIVE_INT.fieldOf("temperature").forGetter(PitSmeltingRecipe::getTemperature),
				POSITIVE_INT.fieldOf("time").forGetter(PitSmeltingRecipe::getTime),
				POSITIVE_INT.fieldOf("freezing_point").forGetter(PitSmeltingRecipe::getFreezingPoint)
		).apply(instance, PitSmeltingRecipe::new);
	}).validate(PitSmeltingRecipe::validate);

	public static final StreamCodec<RegistryFriendlyByteBuf, PitSmeltingRecipe> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

	private static DataResult<PitSmeltingRecipe> validate(PitSmeltingRecipe recipe) {
		if (recipe.inputs.isEmpty()) {
			return DataResult.error(() -> {
				return "Pit smelting requires at least one ingredient";
			});
		}
		if (recipe.result.isEmpty() || recipe.result.getAmount() > PitSmelting.CAPACITY) {
			return DataResult.error(() -> {
				return "Pit smelting result must contain 1 to " + PitSmelting.CAPACITY + " mB";
			});
		}
		return DataResult.success(recipe);
	}

	public boolean matchesInputs(List<ItemStack> ores, ItemStack extra, boolean exact) {
		List<ItemStack> loaded = new ArrayList<>();
		for (ItemStack ore : ores) {
			if (!ore.isEmpty()) {
				loaded.add(ore.copyWithCount(1));
			}
		}
		if (!extra.isEmpty()) {
			loaded.add(extra.copyWithCount(1));
		}

		long required = 0;
		List<Ingredient> slots = new ArrayList<>();
		for (SizedIngredient input : inputs) {
			required += input.count();
			int slotCount = Math.min(input.count(), loaded.size());
			for (int i = 0; i < slotCount; i++) {
				slots.add(input.ingredient());
			}
		}
		if (loaded.size() > required || (exact && loaded.size() != required)) {
			return false;
		}

		int[] assigned = new int[slots.size()];
		Arrays.fill(assigned, -1);
		for (int i = 0; i < loaded.size(); i++) {
			if (!assign(i, loaded, slots, assigned, new boolean[slots.size()])) {
				return false;
			}
		}
		return true;
	}

	private static boolean assign(int index, List<ItemStack> loaded, List<Ingredient> slots, int[] assigned, boolean[] visited) {
		// 原料条件重叠时重新分配先前匹配的物品。
		for (int slot = 0; slot < slots.size(); slot++) {
			if (visited[slot] || !slots.get(slot).test(loaded.get(index))) {
				continue;
			}
			visited[slot] = true;
			if (assigned[slot] == -1 || assign(assigned[slot], loaded, slots, assigned, visited)) {
				assigned[slot] = index;
				return true;
			}
		}
		return false;
	}

	public static List<PitSmeltingRecipe> all(Level level) {
		return level.getRecipeManager()
				.getAllRecipesFor(StRecipeTypes.PIT_SMELTING.getRecipeType())
				.stream()
				.map(RecipeHolder::value)
				.toList();
	}

	@Override
	public boolean matches(RecipeInput input, Level level) {
		// 装料匹配由坑窑通过 all(Level) 处理
		return false;
	}

	@Override
	public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider registries) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public RecipeSerializer<PitSmeltingRecipe> getSerializer() {
		return StRecipeTypes.PIT_SMELTING.getSerializer();
	}

	@Override
	public RecipeType<PitSmeltingRecipe> getType() {
		return StRecipeTypes.PIT_SMELTING.getRecipeType();
	}
}