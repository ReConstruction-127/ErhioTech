package cn.erhio.stellaris.common.recipe.barrel;

import cn.erhio.stellaris.common.register.StRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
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
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.Optional;

@Getter
@AllArgsConstructor
public class BarrelRecipe implements Recipe<SingleRecipeInput> {
	public static final int CAPACITY = 1000;
	private final Optional<SizedIngredient> ingredient;
	private final Optional<SizedFluidIngredient> fluidInput;
	private final ItemStack result;
	private final FluidStack fluidOutput;
	private final int time;
	private final boolean sealed;
	private final ItemStack spoiled;
	private final int maxBatch;

	/**
	 * 数据包与网络同步共用校验规则
	 */
	public static final MapCodec<BarrelRecipe> CODEC = RecordCodecBuilder.<BarrelRecipe>mapCodec((instance) -> {
		return instance.group(
				SizedIngredient.FLAT_CODEC.optionalFieldOf("ingredient").forGetter(BarrelRecipe::getIngredient),
				SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid_input").forGetter(BarrelRecipe::getFluidInput),
				ItemStack.STRICT_CODEC.optionalFieldOf("result", ItemStack.EMPTY).forGetter(BarrelRecipe::getResult),
				FluidStack.CODEC.optionalFieldOf("fluid_output", FluidStack.EMPTY).forGetter(BarrelRecipe::getFluidOutput),
				Codec.intRange(1, Integer.MAX_VALUE).fieldOf("time").forGetter(BarrelRecipe::getTime),
				Codec.BOOL.optionalFieldOf("sealed", false).forGetter(BarrelRecipe::isSealed),
				ItemStack.STRICT_CODEC.optionalFieldOf("spoiled", ItemStack.EMPTY).forGetter(BarrelRecipe::getSpoiled),
				Codec.intRange(1, 64).optionalFieldOf("max_batch", 1).forGetter(BarrelRecipe::getMaxBatch)
		).apply(instance, BarrelRecipe::new);
	}).validate(BarrelRecipe::validate);

	public static final StreamCodec<RegistryFriendlyByteBuf, BarrelRecipe> STREAM_CODEC =
			ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

	/**
	 * 校验输入输出与密封条件
	 */
	public DataResult<BarrelRecipe> validate() {
		if (time <= 0 || ingredient.isEmpty() && fluidInput.isEmpty() || result.isEmpty() && fluidOutput.isEmpty()
				|| ingredient.isPresent() && ingredient.get().count() > 64
				|| fluidInput.isPresent() && fluidInput.get().amount() > CAPACITY
				|| fluidOutput.getAmount() > CAPACITY || !sealed && !spoiled.isEmpty()) {
			return DataResult.error(() -> {
				return "Invalid barrel inputs, outputs or seal";
			});
		}
		if (maxBatch > 1 && !sealed) {
			return DataResult.error(() -> {
				return "Barrel recipes with max_batch > 1 require sealed=true";
			});
		}
		if (maxBatch < 1 || maxBatch > 64 || maxBatch > 1 && (ingredient.isEmpty()
				|| fluidInput.isEmpty() || result.isEmpty() || !fluidOutput.isEmpty() || !spoiled.isEmpty()
				|| ingredient.get().count() != 1 || maxBatch > CAPACITY / fluidInput.get().amount()
				|| maxBatch > result.getMaxStackSize() / result.getCount())) {
			return DataResult.error(() -> {
				return "Batch fermentation requires one item per portion, sufficient liquid and stackable results";
			});
		}
		return DataResult.success(this);
	}

	/**
	 * 换液时必须用完原液
	 */
	public boolean acceptsFluid(FluidStack bath) {
		if (fluidInput.isEmpty()) {
			return bath.isEmpty();
		}
		SizedFluidIngredient fluid = fluidInput.get();
		return fluid.test(bath) && (fluidOutput.isEmpty() || bath.getAmount() == fluid.amount());
	}

	/**
	 * 计算当前液量可支持的原料数量
	 */
	public int inputLimit(FluidStack bath) {
		if (maxBatch == 1) {
			return ingredient.orElseThrow().count();
		}
		return Math.min(maxBatch, bath.getAmount() / fluidInput.orElseThrow().amount());
	}

	/**
	 * 按实际加工份数保留余液
	 */
	public FluidStack remainingFluid(FluidStack bath, int portions) {
		if (!fluidOutput.isEmpty()) {
			return fluidOutput.copy();
		}
		if (fluidInput.isEmpty() || bath.getAmount() == fluidInput.get().amount() * portions) {
			return FluidStack.EMPTY;
		}
		return bath.copyWithAmount(bath.getAmount() - fluidInput.get().amount() * portions);
	}

	/**
	 * 仅匹配物品部分,液体由木桶校验
	 */
	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return ingredient.isEmpty() ? input.item().isEmpty() : ingredient.get().test(input.item());
	}

	/**
	 * 返回本批成品副本
	 */
	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
		return result.copy();
	}

	/**
	 * 不限制工作台尺寸
	 */
	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	/**
	 * 获取成品预览
	 */
	@Override
	public ItemStack getResultItem(HolderLookup.Provider provider) {
		return result;
	}

	/**
	 * 返回可选的物品原料
	 */
	@Override
	public NonNullList<Ingredient> getIngredients() {
		if (ingredient.isEmpty()) {
			return NonNullList.create();
		}
		return NonNullList.of(Ingredient.EMPTY, ingredient.get().ingredient());
	}

	/**
	 * 从工作台配方书隐藏
	 */
	@Override
	public boolean isSpecial() {
		return true;
	}

	/**
	 * 获取木桶序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return StRecipeTypes.BARREL.getSerializer();
	}

	/**
	 * 获取独立的木桶配方类型
	 */
	@Override
	public RecipeType<?> getType() {
		return StRecipeTypes.BARREL.getRecipeType();
	}
}