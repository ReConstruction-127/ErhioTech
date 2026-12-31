package cn.erhio.stellaris.api.data.recipe.builder.barrel;

import cn.erhio.stellaris.api.data.recipe.builder.IRecipeBuilderSugar;
import cn.erhio.stellaris.common.recipe.barrel.BarrelRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.Optional;

public class BarrelBuilder implements IRecipeBuilderSugar<BarrelBuilder> {
	private SizedIngredient ingredient;
	private SizedFluidIngredient fluidInput;
	private ItemStack result = ItemStack.EMPTY;
	private FluidStack fluidOutput = FluidStack.EMPTY;
	private int time;
	private int maxBatch = 1;
	private boolean sealed;
	private ItemStack spoiled = ItemStack.EMPTY;
	private ICondition condition;

	/**
	 * 创建木桶加工配方
	 */
	public static BarrelBuilder create() {
		return new BarrelBuilder();
	}

	/**
	 * 指定物品及单批用量
	 */
	public BarrelBuilder ingredient(ItemLike item, int count) {
		return ingredient(Ingredient.of(item), count);
	}

	/**
	 * 指定原料条件和数量
	 */
	public BarrelBuilder ingredient(Ingredient items, int count) {
		ingredient = new SizedIngredient(items, count);
		return this;
	}

	/**
	 * 指定流体及用量
	 */
	public BarrelBuilder fluidInput(Fluid fluid, int amount) {
		return fluidInput(FluidIngredient.single(fluid), amount);
	}

	/**
	 * 指定流体条件和毫桶数
	 */
	public BarrelBuilder fluidInput(FluidIngredient fluids, int amount) {
		fluidInput = new SizedFluidIngredient(fluids, amount);
		return this;
	}

	public BarrelBuilder fluidInput(TagKey<Fluid> tag, int amount) {
		return fluidInput(FluidIngredient.tag(tag), amount);
	}

	/**
	 * 设置物品产出
	 */
	public BarrelBuilder result(ItemStack stack) {
		result = stack;
		return this;
	}

	public BarrelBuilder result(Item item, int count) {
		return result(new ItemStack(item, count));
	}

	/**
	 * 设置液体产出
	 */
	public BarrelBuilder fluidOutput(Fluid fluid, int amount) {
		fluidOutput = new FluidStack(fluid, amount);
		return this;
	}

	/**
	 * 将秒数换算为游戏刻
	 */
	public BarrelBuilder timeSeconds(int seconds) {
		time = Math.multiplyExact(seconds, 20);
		return this;
	}

	/**
	 * 设置一次合盖可同时加工的份数
	 */
	public BarrelBuilder maxBatch(int count) {
		maxBatch = count;
		return this;
	}

	/**
	 * 合盖后开始计时
	 */
	public BarrelBuilder sealed() {
		sealed = true;
		return this;
	}

	/**
	 * 指定提前开盖的变质产物
	 */
	public BarrelBuilder spoiled(ItemStack stack) {
		spoiled = stack;
		return this;
	}

	/**
	 * 添加数据包加载条件
	 */
	@Override
	public BarrelBuilder withCondition(ICondition condition) {
		this.condition = condition;
		return this;
	}

	/**
	 * 校验并输出木桶配方
	 */
	@Override
	public void save(RecipeOutput output, ResourceLocation id) {
		BarrelRecipe recipe = new BarrelRecipe(
				Optional.ofNullable(ingredient),
				Optional.ofNullable(fluidInput),
				result,
				fluidOutput,
				time,
				sealed,
				spoiled,
				maxBatch
		);
		recipe.validate().getOrThrow();
		if (condition == null) {
			output.accept(id, recipe, null);
		} else {
			output.accept(id, recipe, null, condition);
		}
	}
}