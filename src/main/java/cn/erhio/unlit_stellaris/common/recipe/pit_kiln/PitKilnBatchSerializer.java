package cn.erhio.unlit_stellaris.common.recipe.pit_kiln;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 整窑方案的数据包读取和网络同步入口
 */
public class PitKilnBatchSerializer implements RecipeSerializer<PitKilnBatchRecipe> {
	/**
	 * 提供从数据包读写整窑方案的编解码器
	 *
	 * @return 配方 JSON 的映射编解码器
	 */
	@Override
	public MapCodec<PitKilnBatchRecipe> codec() {
		return PitKilnBatchRecipe.CODEC;
	}

	/**
	 * 提供网络同步整窑方案的编解码器
	 *
	 * @return 用于服务器与客户端同步的流编解码器
	 */
	@Override
	public StreamCodec<RegistryFriendlyByteBuf, PitKilnBatchRecipe> streamCodec() {
		return PitKilnBatchRecipe.STREAM_CODEC;
	}
}