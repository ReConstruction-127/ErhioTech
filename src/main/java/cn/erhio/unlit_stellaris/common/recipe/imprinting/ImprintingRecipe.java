package cn.erhio.unlit_stellaris.common.recipe.imprinting;

import cn.erhio.unlit_stellaris.common.register.StRecipeTypes;
import cn.erhio.unlit_stellaris.common.register.item.StPotteryItems;
import lombok.Getter;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * 仅在压印时返还样件, 装配工具仍消耗工具头
 */
@Getter
public class ImprintingRecipe extends ShapelessRecipe {
	private final Ingredient sample;
	private final ItemStack result;

	/**
	 * 将湿通用模坯与样件组成无序配方
	 *
	 * @param sample 压印用的工具头
	 * @param result 带有对应凹槽的湿模坯
	 */
	public ImprintingRecipe(Ingredient sample, ItemStack result) {
		super("", CraftingBookCategory.MISC, result, NonNullList.of(Ingredient.EMPTY,
				Ingredient.of(StPotteryItems.WET_MOLD_BLANK), sample));
		this.sample = sample;
		this.result = result;
	}

	/**
	 * 在样件原槽位返还一件, 保留物品组件
	 *
	 * @param input 实际合成网格
	 * @return 与网格一一对应的剩余物品
	 */
	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
		NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
		for (int slot = 0; slot < input.size(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (!StPotteryItems.WET_MOLD_BLANK.isIn(stack) && sample.test(stack)) {
				remaining.set(slot, stack.copyWithCount(1));
				break;
			}
		}
		return remaining;
	}

	/**
	 * 获取压印序列化器, 继续使用原版工作台配方类型
	 *
	 * @return 压印配方的序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return StRecipeTypes.IMPRINTING.get();
	}
}