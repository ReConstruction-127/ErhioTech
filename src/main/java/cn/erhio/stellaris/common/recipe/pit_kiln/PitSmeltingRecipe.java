package cn.erhio.stellaris.common.recipe.pit_kiln;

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

import java.util.List;
import java.util.Set;

@Getter
@AllArgsConstructor
public class PitSmeltingRecipe implements Recipe<RecipeInput> {
	private final Ingredient charcoal;
	private final Ingredient crucible;
	private final Ingredient tuyere;
	private final Ingredient igniter;
	private final Ingredient primary;
	private final Ingredient secondary;
	private final int bedding;
	private final int fuel;
	private final int burnTime;
	private final int primaryCount;
	private final int secondaryCount;
	private final int temperature;
	private final int time;
	private final int amount;
	private final int freezingPoint;
	private final String metal;

	private static final Set<String> METALS = Set.of("copper", "tin", "bronze");
	private static final Codec<Integer> POSITIVE_INT = Codec.intRange(1, Integer.MAX_VALUE);

	public static final MapCodec<PitSmeltingRecipe> CODEC = RecordCodecBuilder.<PitSmeltingRecipe>mapCodec((instance) -> {
		return instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("charcoal").forGetter(PitSmeltingRecipe::getCharcoal),
				Ingredient.CODEC_NONEMPTY.fieldOf("crucible").forGetter(PitSmeltingRecipe::getCrucible),
				Ingredient.CODEC_NONEMPTY.fieldOf("tuyere").forGetter(PitSmeltingRecipe::getTuyere),
				Ingredient.CODEC_NONEMPTY.fieldOf("igniter").forGetter(PitSmeltingRecipe::getIgniter),
				Ingredient.CODEC_NONEMPTY.fieldOf("primary").forGetter(PitSmeltingRecipe::getPrimary),
				Ingredient.CODEC_NONEMPTY.optionalFieldOf("secondary", Ingredient.EMPTY).forGetter(PitSmeltingRecipe::getSecondary),
				Codec.intRange(1, 64).fieldOf("bedding").forGetter(PitSmeltingRecipe::getBedding),
				Codec.intRange(1, 64).fieldOf("fuel").forGetter(PitSmeltingRecipe::getFuel),
				POSITIVE_INT.fieldOf("burn_time").forGetter(PitSmeltingRecipe::getBurnTime),
				Codec.intRange(1, 64).fieldOf("primary_count").forGetter(PitSmeltingRecipe::getPrimaryCount),
				Codec.intRange(0, 64).optionalFieldOf("secondary_count", 0).forGetter(PitSmeltingRecipe::getSecondaryCount),
				POSITIVE_INT.fieldOf("temperature").forGetter(PitSmeltingRecipe::getTemperature),
				POSITIVE_INT.fieldOf("time").forGetter(PitSmeltingRecipe::getTime),
				POSITIVE_INT.fieldOf("amount").forGetter(PitSmeltingRecipe::getAmount),
				POSITIVE_INT.fieldOf("freezing_point").forGetter(PitSmeltingRecipe::getFreezingPoint),
				Codec.STRING.fieldOf("metal").forGetter(PitSmeltingRecipe::getMetal)
		).apply(instance, PitSmeltingRecipe::new);
	}).validate(PitSmeltingRecipe::validate);

	public static final StreamCodec<RegistryFriendlyByteBuf, PitSmeltingRecipe> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

	private static DataResult<PitSmeltingRecipe> validate(PitSmeltingRecipe recipe) {
		if (recipe.secondary.isEmpty() != (recipe.secondaryCount == 0)) {
			return DataResult.error(() -> {
				return "Pit smelting secondary ingredient and count must agree";
			});
		}
		if (!METALS.contains(recipe.metal)) {
			return DataResult.error(() -> {
				return "Unknown pit smelting metal: " + recipe.metal;
			});
		}
		return DataResult.success(recipe);
	}

	public static List<PitSmeltingRecipe> all(Level level) {
		return level.getRecipeManager().getAllRecipesFor(StRecipeTypes.PIT_SMELTING.getRecipeType())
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