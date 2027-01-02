package cn.erhio.stellaris.api.data.recipe.builder.pit_kiln;

import cn.erhio.stellaris.api.data.recipe.builder.IRecipeBuilderSugar;
import cn.erhio.stellaris.common.block.pit_kiln.PitSmelting;
import cn.erhio.stellaris.common.recipe.pit_kiln.PitSmeltingRecipe;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

@Accessors(fluent = true, chain = true)
public class PitSmeltingBuilder implements IRecipeBuilderSugar<PitSmeltingBuilder> {
	private final List<SizedIngredient> inputs = new ArrayList<>();
	private ICondition condition;
	private final FluidStack result;
	@Setter
	private int burnTime;
	@Setter
	private int temperature;
	@Setter
	private int time;
	@Setter
	private int freezingPoint;

	private PitSmeltingBuilder(FluidStack result) {
		this.result = result;
	}

	public static PitSmeltingBuilder create(Fluid fluid, int amount) {
		return create(new FluidStack(fluid, amount));
	}

	public static PitSmeltingBuilder create(FluidStack result) {
		return new PitSmeltingBuilder(result.copy());
	}

	public PitSmeltingBuilder ingredient(Ingredient ingredient, int count) {
		return ingredient(new SizedIngredient(ingredient, count));
	}

	public PitSmeltingBuilder ingredient(SizedIngredient input) {
		if (input.ingredient().isEmpty() || input.count() <= 0) {
			throw new IllegalArgumentException("Invalid pit smelting ingredient");
		}
		inputs.add(input);
		return this;
	}

	public PitSmeltingBuilder burnTimeSeconds(int seconds) {
		return burnTime(Math.multiplyExact(20, seconds));
	}

	public PitSmeltingBuilder timeSeconds(int seconds) {
		return time(Math.multiplyExact(20, seconds));
	}

	@Override
	public PitSmeltingBuilder withCondition(ICondition condition) {
		this.condition = condition;
		return this;
	}

	@Override
	public void save(RecipeOutput output, ResourceLocation id) {
		requireNonEmpty(inputs, "ingredients", id);
		if (result.isEmpty() || result.getAmount() > PitSmelting.CAPACITY) {
			throw new IllegalArgumentException("Invalid pit smelting result for " + id);
		}
		if (burnTime <= 0 || time <= 0 || temperature <= 0 || freezingPoint <= 0) {
			throw new IllegalArgumentException("Invalid pit smelting time or temperature for " + id);
		}
		PitSmeltingRecipe recipe = new PitSmeltingRecipe(List.copyOf(inputs), result.copy(), burnTime, temperature, time, freezingPoint);
		if (condition == null) {
			output.accept(id, recipe, null);
		} else {
			output.accept(id, recipe, null, condition);
		}
	}
}