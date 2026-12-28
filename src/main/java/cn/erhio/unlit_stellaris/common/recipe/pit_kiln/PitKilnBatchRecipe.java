package cn.erhio.unlit_stellaris.common.recipe.pit_kiln;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * 同一批次的所有坯位共用燃料, 点火工具和烧制曲线
 */
@Getter
@AllArgsConstructor
public class PitKilnBatchRecipe {
	public static final int MAX_FUEL = 64;
	private final SizedIngredient bedding;
	private final SizedIngredient fuel;
	private final Ingredient igniter;
	private final int time;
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
				ExtraCodecs.POSITIVE_INT.fieldOf("time").forGetter(PitKilnBatchRecipe::getTime),
				ExtraCodecs.POSITIVE_INT.fieldOf("peak_temperature").forGetter(PitKilnBatchRecipe::getPeakTemperature)
		).apply(instance, PitKilnBatchRecipe::new);
	});

	public static final StreamCodec<RegistryFriendlyByteBuf, PitKilnBatchRecipe> STREAM_CODEC = StreamCodec.composite(
			SizedIngredient.STREAM_CODEC, PitKilnBatchRecipe::getBedding,
			SizedIngredient.STREAM_CODEC, PitKilnBatchRecipe::getFuel,
			Ingredient.CONTENTS_STREAM_CODEC, PitKilnBatchRecipe::getIgniter,
			ByteBufCodecs.VAR_INT, PitKilnBatchRecipe::getTime,
			ByteBufCodecs.VAR_INT, PitKilnBatchRecipe::getPeakTemperature,
			PitKilnBatchRecipe::new
	);

	/**
	 * 引用失效或配方类型不符时禁止开窑
	 */
	@Nullable
	public static PitKilnBatchRecipe find(Level level, ResourceLocation id) {
		RecipeHolder<?> holder = level.getRecipeManager().byKey(id).orElse(null);
		if (holder != null && holder.value() instanceof PitKilnRecipe recipe) {
			return recipe.getRules();
		}
		return null;
	}
}