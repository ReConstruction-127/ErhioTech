package cn.erhio.stellaris.common.recipe.pit_kiln;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class PitSmeltingSerializer implements RecipeSerializer<PitSmeltingRecipe> {
	@Override
	public MapCodec<PitSmeltingRecipe> codec() {
		return PitSmeltingRecipe.CODEC;
	}

	@Override
	public StreamCodec<RegistryFriendlyByteBuf, PitSmeltingRecipe> streamCodec() {
		return PitSmeltingRecipe.STREAM_CODEC;
	}
}