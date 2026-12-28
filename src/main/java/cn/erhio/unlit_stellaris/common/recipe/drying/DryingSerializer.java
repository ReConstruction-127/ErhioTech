package cn.erhio.unlit_stellaris.common.recipe.drying;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 晾晒配方的数据包读取和网络同步入口
 */
public class DryingSerializer implements RecipeSerializer<DryingRecipe> {
	/**
	 * 提供从数据包读写晾晒配方的编解码器
	 *
	 * @return 配方 JSON 的映射编解码器
	 */
	@Override
	public MapCodec<DryingRecipe> codec() {
		return DryingRecipe.CODEC;
	}

	/**
	 * 提供网络同步晾晒配方的编解码器
	 *
	 * @return 用于服务器与客户端同步的流编解码器
	 */
	@Override
	public StreamCodec<RegistryFriendlyByteBuf, DryingRecipe> streamCodec() {
		return DryingRecipe.STREAM_CODEC;
	}
}