package cn.erhio.stellaris.common.recipe.barrel;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 木桶配方序列化器
 */
public class BarrelSerializer implements RecipeSerializer<BarrelRecipe> {
	/**
	 * 数据包读写
	 */
	@Override
	public MapCodec<BarrelRecipe> codec() {
		return BarrelRecipe.CODEC;
	}

	/**
	 * 同步木桶配方
	 */
	@Override
	public StreamCodec<RegistryFriendlyByteBuf, BarrelRecipe> streamCodec() {
		return BarrelRecipe.STREAM_CODEC;
	}
}