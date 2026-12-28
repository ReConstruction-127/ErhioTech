package cn.erhio.unlit_stellaris.api.data.recipe.builder.milling;

import cn.erhio.unlit_stellaris.api.data.recipe.builder.IRecipeBuilderSugar;
import cn.erhio.unlit_stellaris.common.recipe.milling.MillingRecipe;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * 研磨配方构建器
 */
public class MillingBuilder implements IRecipeBuilderSugar<MillingBuilder> {
	private Ingredient ingredient;
	private int turns;
	private final ItemStack result;
	private ICondition condition;

	/**
	 * 保存本次生成的产物堆叠
	 */
	private MillingBuilder(ItemStack result) {
		this.result = result;
	}

	/**
	 * 指定产物和每份原料的产量
	 */
	public static MillingBuilder create(ItemLike result, int count) {
		return new MillingBuilder(result.asItem().getDefaultInstance().copyWithCount(count));
	}

	/**
	 * 指定一种原料物品
	 */
	public MillingBuilder ingredient(ItemLike item) {
		return ingredient(Ingredient.of(item));
	}

	/**
	 * 接受标签或多个可替换的原料
	 */
	public MillingBuilder ingredient(Ingredient ingredient) {
		this.ingredient = ingredient;
		return this;
	}

	/**
	 * 设置完成一件原料所需的有效摇磨次数
	 */
	public MillingBuilder turns(int turns) {
		this.turns = turns;
		return this;
	}

	/**
	 * 附加数据包加载条件
	 */
	@Override
	public MillingBuilder withCondition(ICondition condition) {
		this.condition = condition;
		return this;
	}

	/**
	 * 校验参数并将配方交给数据生成器
	 */
	@Override
	public void save(RecipeOutput output, ResourceLocation id) {
		requireNonNull(ingredient, "ingredient", id);
		requireNonNull(result, "result", id);
		if (ingredient.isEmpty() || result.isEmpty() || turns < 1) {
			throw new IllegalArgumentException("Invalid milling recipe: " + id);
		}
		MillingRecipe recipe = new MillingRecipe(ingredient, result, turns);
		if (condition != null) {
			output.accept(id, recipe, null, condition);
		} else {
			output.accept(id, recipe, null);
		}
	}
}