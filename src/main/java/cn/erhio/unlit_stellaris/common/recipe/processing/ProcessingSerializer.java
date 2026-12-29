package cn.erhio.unlit_stellaris.common.recipe.processing;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 加工配方序列化器
 */
public class ProcessingSerializer implements RecipeSerializer<ProcessingRecipe> {
	/**
	 * 供数据生成和数据包加载共用
	 */
	@Override
	public MapCodec<ProcessingRecipe> codec() {
		return ProcessingRecipe.CODEC;
	}

	/**
	 * 向客户端同步材料, 产物与工艺参数
	 */
	@Override
	public StreamCodec<RegistryFriendlyByteBuf, ProcessingRecipe> streamCodec() {
		return ProcessingRecipe.STREAM_CODEC;
	}
}