package cn.erhio.unlit_stellaris.common.recipe.knapping;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 石器打制配方的数据包读取和网络同步入口
 */
public class KnappingSerializer implements RecipeSerializer<KnappingRecipe> {
	/**
	 * 提供从数据包读写打制配方的编解码器
	 *
	 * @return 配方 JSON 的映射编解码器
	 */
	@Override
	public MapCodec<KnappingRecipe> codec() {
		return KnappingRecipe.CODEC;
	}

	/**
	 * 提供网络同步打制配方的编解码器
	 *
	 * @return 用于服务器与客户端同步的流编解码器
	 */
	@Override
	public StreamCodec<RegistryFriendlyByteBuf, KnappingRecipe> streamCodec() {
		return KnappingRecipe.STREAM_CODEC;
	}
}