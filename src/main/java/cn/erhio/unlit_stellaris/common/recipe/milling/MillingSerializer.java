package cn.erhio.unlit_stellaris.common.recipe.milling;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 研磨配方序列化器
 */
public class MillingSerializer implements RecipeSerializer<MillingRecipe> {
	/**
	 * 供数据生成和数据包加载共用
	 */
	@Override
	public MapCodec<MillingRecipe> codec() {
		return MillingRecipe.CODEC;
	}

	/**
	 * 向客户端同步原料, 成品, 次数
	 */
	@Override
	public StreamCodec<RegistryFriendlyByteBuf, MillingRecipe> streamCodec() {
		return MillingRecipe.STREAM_CODEC;
	}
}