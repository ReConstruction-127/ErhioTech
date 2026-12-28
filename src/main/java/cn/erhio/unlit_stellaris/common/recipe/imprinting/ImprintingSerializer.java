package cn.erhio.unlit_stellaris.common.recipe.imprinting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 压印配方只记录样件和产物, 通用模坯由配方补入
 */
public class ImprintingSerializer implements RecipeSerializer<ImprintingRecipe> {
	private static final MapCodec<ImprintingRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("sample").forGetter(ImprintingRecipe::getSample),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ImprintingRecipe::getResult)
		).apply(instance, ImprintingRecipe::new);
	});

	private static final StreamCodec<RegistryFriendlyByteBuf, ImprintingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, ImprintingRecipe::getSample,
			ItemStack.STREAM_CODEC, ImprintingRecipe::getResult,
			ImprintingRecipe::new
	);

	/**
	 * 提供数据包读写规则
	 *
	 * @return 压印配方的映射编解码器
	 */
	@Override
	public MapCodec<ImprintingRecipe> codec() {
		return CODEC;
	}

	/**
	 * 提供服务端配方同步规则
	 *
	 * @return 压印配方的流编解码器
	 */
	@Override
	public StreamCodec<RegistryFriendlyByteBuf, ImprintingRecipe> streamCodec() {
		return STREAM_CODEC;
	}
}