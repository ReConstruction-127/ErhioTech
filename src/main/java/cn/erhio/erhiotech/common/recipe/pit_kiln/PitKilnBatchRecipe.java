package cn.erhio.erhiotech.common.recipe.pit_kiln;

import cn.erhio.erhiotech.common.register.EtRecipeTypes;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * 同一批次的所有坯位共用燃料, 点火工具和烧制曲线
 */
@Getter
@AllArgsConstructor
public class PitKilnBatchRecipe implements Recipe<SingleRecipeInput> {
	public static final int MAX_FUEL = 64;
	private final SizedIngredient bedding;
	private final SizedIngredient fuel;
	private final Ingredient igniter;
	private final int duration;
	private final int peakTemperature;

	private static final Codec<SizedIngredient> MATERIAL = RecordCodecBuilder.create((instance) -> {
		return instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(SizedIngredient::ingredient),
				Codec.intRange(1, MAX_FUEL).fieldOf("count").forGetter(SizedIngredient::count)
		).apply(instance, SizedIngredient::new);
	});
	public static final MapCodec<PitKilnBatchRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				MATERIAL.fieldOf("bedding").forGetter(PitKilnBatchRecipe::getBedding),
				MATERIAL.fieldOf("fuel").forGetter(PitKilnBatchRecipe::getFuel),
				Ingredient.CODEC_NONEMPTY.fieldOf("igniter").forGetter(PitKilnBatchRecipe::getIgniter),
				ExtraCodecs.POSITIVE_INT.fieldOf("duration").forGetter(PitKilnBatchRecipe::getDuration),
				ExtraCodecs.POSITIVE_INT.fieldOf("peak_temperature").forGetter(PitKilnBatchRecipe::getPeakTemperature)
		).apply(instance, PitKilnBatchRecipe::new);
	});

	public static final StreamCodec<RegistryFriendlyByteBuf, PitKilnBatchRecipe> STREAM_CODEC = StreamCodec.composite(
			SizedIngredient.STREAM_CODEC, PitKilnBatchRecipe::getBedding,
			SizedIngredient.STREAM_CODEC, PitKilnBatchRecipe::getFuel,
			Ingredient.CONTENTS_STREAM_CODEC, PitKilnBatchRecipe::getIgniter,
			ByteBufCodecs.VAR_INT, PitKilnBatchRecipe::getDuration,
			ByteBufCodecs.VAR_INT, PitKilnBatchRecipe::getPeakTemperature,
			PitKilnBatchRecipe::new
	);

	/**
	 * 引用失效或配方类型不符时禁止开窑
	 */
	@Nullable
	public static PitKilnBatchRecipe find(Level level, ResourceLocation id) {
		RecipeHolder<?> holder = level.getRecipeManager().byKey(id).orElse(null);
		if (holder != null && holder.value() instanceof PitKilnBatchRecipe batch) {
			return batch;
		}
		return null;
	}

	/**
	 * 整窑装满后以点火工具匹配方案
	 */
	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return igniter.test(input.item());
	}

	/**
	 * 产物由各坯位的单件配方决定
	 */
	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
		return ItemStack.EMPTY;
	}

	/**
	 * 方案不能在合成栏使用
	 */
	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return false;
	}

	/**
	 * 不额外生成整窑产物
	 */
	@Override
	public ItemStack getResultItem(HolderLookup.Provider provider) {
		return ItemStack.EMPTY;
	}

	/**
	 * 公开材料与工具条件供配方完整性检查
	 */
	@Override
	public NonNullList<Ingredient> getIngredients() {
		return NonNullList.of(Ingredient.EMPTY, bedding.ingredient(), fuel.ingredient(), igniter);
	}

	/**
	 * 从原版配方书隐藏
	 */
	@Override
	public boolean isSpecial() {
		return true;
	}

	/**
	 * 获取整窑方案序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return EtRecipeTypes.PIT_KILN_BATCH.getSerializer();
	}

	/**
	 * 获取整窑方案类型
	 */
	@Override
	public RecipeType<?> getType() {
		return EtRecipeTypes.PIT_KILN_BATCH.getRecipeType();
	}
}