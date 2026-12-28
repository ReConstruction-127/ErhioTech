package cn.erhio.unlit_stellaris.common.recipe.pit_kiln;

import cn.erhio.unlit_stellaris.common.register.StRecipeTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 坑窑按坯位匹配配方, 时间和燃料由整窑共用
 */
@Getter
@AllArgsConstructor
public class PitKilnRecipe implements Recipe<SingleRecipeInput> {
	/**
	 * 可入窑的干坯
	 */
	private final Ingredient ingredient;
	/**
	 * 坑窑烧制完成后替换到槽位中的产物
	 */
	private final ItemStack result;
	private final ResourceLocation batch;

	public static final MapCodec<PitKilnRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(PitKilnRecipe::getIngredient),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(PitKilnRecipe::getResult),
				ResourceLocation.CODEC.fieldOf("batch").forGetter(PitKilnRecipe::getBatch)
		).apply(instance, PitKilnRecipe::new);
	});

	public static final StreamCodec<RegistryFriendlyByteBuf, PitKilnRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, PitKilnRecipe::getIngredient,
			ItemStack.STREAM_CODEC, PitKilnRecipe::getResult,
			ResourceLocation.STREAM_CODEC, PitKilnRecipe::getBatch,
			PitKilnRecipe::new
	);

	/**
	 * 检查单个坯位是否匹配
	 */
	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return ingredient.test(input.item());
	}

	/**
	 * 复制成品, 避免多个坯位共用物品栈
	 */
	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
		return result.copy();
	}

	/**
	 * 坑窑烧制玩法不受原版合成网格尺寸限制
	 *
	 * @param width  合成网格宽度
	 * @param height 合成网格高度
	 * @return 始终返回 {@code true}
	 */
	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	/**
	 * 提供界面展示用的配方产物
	 *
	 * @param provider 注册表查询入口
	 * @return 配方保存的原始产物堆叠
	 */
	@Override
	public ItemStack getResultItem(HolderLookup.Provider provider) {
		return result;
	}

	/**
	 * 返回本配方唯一一种输入材料
	 *
	 * @return 供配方查看器等调用方读取的材料列表
	 */
	@Override
	public NonNullList<Ingredient> getIngredients() {
		return NonNullList.of(Ingredient.EMPTY, ingredient);
	}

	/**
	 * 标记为特殊配方, 不在原版配方书中解锁
	 *
	 * @return 始终返回 {@code true}
	 */
	@Override
	public boolean isSpecial() {
		return true;
	}

	/**
	 * 获取注册的坑窑烧制配方序列化器
	 *
	 * @return 坑窑烧制配方序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return StRecipeTypes.PIT_KILN.getSerializer();
	}

	/**
	 * 获取注册的坑窑烧制配方类型
	 *
	 * @return 坑窑烧制配方类型
	 */
	@Override
	public RecipeType<?> getType() {
		return StRecipeTypes.PIT_KILN.getRecipeType();
	}
}