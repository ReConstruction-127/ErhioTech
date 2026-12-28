package cn.erhio.unlit_stellaris.common.recipe.milling;

import cn.erhio.unlit_stellaris.common.register.StRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 研磨配方
 */
@Getter
@AllArgsConstructor
public class MillingRecipe implements Recipe<SingleRecipeInput> {
	private final Ingredient ingredient;
	private final ItemStack result;
	/**
	 * 完成一件原料所需的有效摇磨次数
	 */
	private final int turns;

	public static final MapCodec<MillingRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				Ingredient.MAP_CODEC_NONEMPTY.fieldOf("ingredient").forGetter(MillingRecipe::getIngredient),
				ItemStack.CODEC.fieldOf("result").forGetter(MillingRecipe::getResult),
				Codec.intRange(1, Integer.MAX_VALUE).fieldOf("turns").forGetter(MillingRecipe::getTurns)
		).apply(instance, MillingRecipe::new);
	});

	/**
	 * 向客户端同步原料, 成品, 次数
	 */
	public static final StreamCodec<RegistryFriendlyByteBuf, MillingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, MillingRecipe::getIngredient,
			ItemStack.STREAM_CODEC, MillingRecipe::getResult,
			ByteBufCodecs.VAR_INT, MillingRecipe::getTurns,
			MillingRecipe::new
	);

	/**
	 * 从当前世界的数据包中匹配单份原料
	 */
	public static MillingRecipe find(Level level, ItemStack stack) {
		return level.getRecipeManager().getRecipeFor(StRecipeTypes.MILLING.getRecipeType(), new SingleRecipeInput(stack), level)
				.map(RecipeHolder::value).orElse(null);
	}

	/**
	 * 按配方原料匹配物品或标签
	 */
	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return ingredient.test(input.item());
	}

	/**
	 * 复制产物, 保留数量与数据组件
	 */
	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
		return result.copy();
	}

	/**
	 * 研磨不受合成网格尺寸限制
	 */
	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	/**
	 * 提供配方预览产物
	 */
	@Override
	public ItemStack getResultItem(HolderLookup.Provider provider) {
		return result;
	}

	/**
	 * 公开单个原料槽
	 */
	@Override
	public NonNullList<Ingredient> getIngredients() {
		return NonNullList.of(Ingredient.EMPTY, ingredient);
	}

	/**
	 * 研磨由石磨处理, 不进入原版合成书
	 */
	@Override
	public boolean isSpecial() {
		return true;
	}

	/**
	 * 返回研磨配方序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return StRecipeTypes.MILLING.getSerializer();
	}

	/**
	 * 返回石磨查询使用的配方类型
	 */
	@Override
	public RecipeType<?> getType() {
		return StRecipeTypes.MILLING.getRecipeType();
	}
}