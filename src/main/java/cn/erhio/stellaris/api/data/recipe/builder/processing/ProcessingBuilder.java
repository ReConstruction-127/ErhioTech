package cn.erhio.stellaris.api.data.recipe.builder.processing;

import cn.erhio.stellaris.api.data.recipe.builder.IRecipeBuilderSugar;
import cn.erhio.stellaris.common.recipe.processing.ProcessingRecipe;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;

/**
 * 石面加工, 剥皮, 木槽和煮灰配方构建器
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class ProcessingBuilder implements IRecipeBuilderSugar<ProcessingBuilder> {
	private final String action;
	private final ItemStack result;
	private Ingredient ingredient;
	private int count = 1;
	private ItemStack tool = ItemStack.EMPTY;
	private ItemStack secondary = ItemStack.EMPTY;
	private FluidIngredient bath = FluidIngredient.empty();
	private int amount;
	private Fluid liquid = Fluids.EMPTY;
	private int time;
	private int strikes = 1;
	private ICondition condition;

	/**
	 * 指定石面加工的主产物
	 */
	public static ProcessingBuilder stone(ItemStack result) {
		return new ProcessingBuilder("stone", result);
	}

	/**
	 * 指定原木剥皮的掉落物
	 */
	public static ProcessingBuilder strip(ItemStack result) {
		return new ProcessingBuilder("strip", result);
	}

	/**
	 * 指定木槽加工后取出的物品
	 */
	public static ProcessingBuilder trough(ItemStack result) {
		return new ProcessingBuilder("trough", result);
	}

	/**
	 * 指定营火煮干后留下的物品
	 */
	public static ProcessingBuilder boil(ItemStack result) {
		return new ProcessingBuilder("boil", result);
	}

	/**
	 * 投入一件原料
	 */
	public ProcessingBuilder ingredient(ItemLike item) {
		return ingredient(item, 1);
	}

	/**
	 * 指定每批投入的物品和数量
	 */
	public ProcessingBuilder ingredient(ItemLike item, int count) {
		return ingredient(Ingredient.of(item), count);
	}

	/**
	 * 接受标签或多种可替换的原料
	 */
	public ProcessingBuilder ingredient(Ingredient ingredient) {
		return ingredient(ingredient, 1);
	}

	/**
	 * 指定原料匹配条件和每批用量
	 */
	public ProcessingBuilder ingredient(Ingredient ingredient, int count) {
		this.ingredient = ingredient;
		this.count = count;
		return this;
	}

	/**
	 * 指定石面加工或剥皮所用的工具
	 */
	public ProcessingBuilder tool(ItemLike tool) {
		this.tool = tool.asItem().getDefaultInstance();
		return this;
	}

	/**
	 * 指定加工时额外消耗的物品
	 */
	public ProcessingBuilder consumable(ItemStack stack) {
		tool = stack;
		return this;
	}

	/**
	 * 指定浸泡结束后使用的过滤工具
	 */
	public ProcessingBuilder filter(ItemLike filter) {
		return tool(filter);
	}

	/**
	 * 指定随主产物一同产出的副产物
	 */
	public ProcessingBuilder secondary(ItemStack secondary) {
		this.secondary = secondary;
		return this;
	}

	/**
	 * 指定所需流体和用量, 单位为 mB
	 */
	public ProcessingBuilder fluidInput(Fluid fluid, int amount) {
		return fluidInput(fluid == Fluids.EMPTY ? FluidIngredient.empty() : FluidIngredient.single(fluid), amount);
	}

	public ProcessingBuilder fluidInput(FluidStack stack) {
		return fluidInput(stack.getFluid(), stack.getAmount());
	}

	/**
	 * 接受标签中的任意流体
	 */
	public ProcessingBuilder fluidInput(TagKey<Fluid> tag, int amount) {
		return fluidInput(FluidIngredient.tag(tag), amount);
	}

	/**
	 * 指定流体条件和独立的用量
	 */
	public ProcessingBuilder fluidInput(FluidIngredient ingredient, int amount) {
		bath = ingredient;
		this.amount = amount;
		return this;
	}

	/**
	 * 指定加工后替换原槽液的流体
	 */
	public ProcessingBuilder fluidOutput(Fluid fluid) {
		liquid = fluid;
		return this;
	}

	/**
	 * 将加工秒数换算为游戏刻
	 */
	public ProcessingBuilder timeSeconds(int seconds) {
		time = Math.multiplyExact(seconds, 20);
		return this;
	}

	/**
	 * 指定石面加工所需的敲击次数
	 */
	public ProcessingBuilder strikes(int strikes) {
		this.strikes = strikes;
		return this;
	}

	/**
	 * 附加数据包加载条件
	 */
	@Override
	public ProcessingBuilder withCondition(ICondition condition) {
		this.condition = condition;
		return this;
	}

	/**
	 * 按配方编码范围校验参数并输出
	 */
	@Override
	public void save(RecipeOutput output, ResourceLocation id) {
		requireNonNull(ingredient, "ingredient", id);
		requireNonNull(result, "result", id);
		if (ingredient.isEmpty() || result.isEmpty() || count < 1 || count > 64) {
			throw new IllegalArgumentException("Invalid processing ingredient or result: " + id);
		}
		if (strikes < 1 || strikes > 64 || time < 0) {
			throw new IllegalArgumentException("Invalid processing strikes or time: " + id);
		}
		if (amount < 0 || amount > 1000 || bath.isEmpty() != (amount == 0)) {
			throw new IllegalArgumentException("Invalid processing fluid input: " + id);
		}
		ProcessingRecipe recipe = new ProcessingRecipe(action, ingredient, count, tool, result, secondary,
				bath, amount, liquid, time, strikes);
		if (condition != null) {
			output.accept(id, recipe, null, condition);
		} else {
			output.accept(id, recipe, null);
		}
	}
}