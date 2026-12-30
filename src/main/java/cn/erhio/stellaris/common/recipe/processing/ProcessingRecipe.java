package cn.erhio.stellaris.common.recipe.processing;

import cn.erhio.stellaris.common.register.StRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;

import java.util.ArrayList;
import java.util.List;

/**
 * 加工配方
 */
@Getter
@AllArgsConstructor
public class ProcessingRecipe implements Recipe<SingleRecipeInput> {
	private final String action;
	private final Ingredient ingredient;
	private final int count;
	private final ItemStack tool;
	private final ItemStack result;
	private final ItemStack secondary;
	private final FluidIngredient bath;
	private final int amount;
	private final Fluid liquid;
	private final int time;
	private final int strikes;

	/**
	 * 加工配方编码器
	 */
	public static final MapCodec<ProcessingRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				Codec.STRING.fieldOf("action").forGetter(ProcessingRecipe::getAction),
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ProcessingRecipe::getIngredient),
				Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(ProcessingRecipe::getCount),
				ItemStack.CODEC.optionalFieldOf("tool", ItemStack.EMPTY).forGetter(ProcessingRecipe::getTool),
				ItemStack.CODEC.fieldOf("result").forGetter(ProcessingRecipe::getResult),
				ItemStack.CODEC.optionalFieldOf("secondary", ItemStack.EMPTY).forGetter(ProcessingRecipe::getSecondary),
				Codec.withAlternative(FluidIngredient.CODEC, BuiltInRegistries.FLUID.byNameCodec(), (fluid) -> {
					return fluid == Fluids.EMPTY ? FluidIngredient.empty() : FluidIngredient.single(fluid);
				}).optionalFieldOf("bath", FluidIngredient.empty()).forGetter(ProcessingRecipe::getBath),
				Codec.intRange(0, 1000).optionalFieldOf("amount", 0).forGetter(ProcessingRecipe::getAmount),
				BuiltInRegistries.FLUID.byNameCodec().optionalFieldOf("liquid", Fluids.EMPTY).forGetter(ProcessingRecipe::getLiquid),
				Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("time", 0).forGetter(ProcessingRecipe::getTime),
				Codec.intRange(1, 64).optionalFieldOf("strikes", 1).forGetter(ProcessingRecipe::getStrikes)
		).apply(instance, ProcessingRecipe::new);
	});

	/**
	 * 加工配方流编码器
	 */
	public static final StreamCodec<RegistryFriendlyByteBuf, ProcessingRecipe> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

	/**
	 * 保留同种原料在不同浴液或用量下的候选配方
	 */
	public static List<ProcessingRecipe> forAction(Level level, String action) {
		List<ProcessingRecipe> recipes = new ArrayList<>();
		for (RecipeHolder<ProcessingRecipe> holder : level.getRecipeManager().getAllRecipesFor(StRecipeTypes.PROCESSING.getRecipeType())) {
			if (holder.value().action.equals(action)) {
				recipes.add(holder.value());
			}
		}
		return recipes;
	}

	/**
	 * 先按操作与原料筛选, 再由设施检查工具和液体
	 */
	public static ProcessingRecipe find(Level level, String action, ItemStack stack) {
		for (RecipeHolder<ProcessingRecipe> holder : level.getRecipeManager().getAllRecipesFor(StRecipeTypes.PROCESSING.getRecipeType())) {
			ProcessingRecipe recipe = holder.value();
			if (recipe.action.equals(action) && recipe.ingredient.test(stack)) {
				return recipe;
			}
		}
		return null;
	}

	/**
	 * 按配方原料匹配物品或标签
	 */
	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return input.item().getCount() >= count && ingredient.test(input.item());
	}

	/**
	 * 复制产物, 保留数量与数据组件
	 */
	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
		return result.copy();
	}

	/**
	 * 加工不受合成网格尺寸限制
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
	 * 加工由加工设施处理, 不进入原版合成书
	 */
	@Override
	public boolean isSpecial() {
		return true;
	}

	/**
	 * 返回加工配方序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return StRecipeTypes.PROCESSING.getSerializer();
	}

	/**
	 * 返回加工设施查询使用的配方类型
	 */
	@Override
	public RecipeType<?> getType() {
		return StRecipeTypes.PROCESSING.getRecipeType();
	}
}