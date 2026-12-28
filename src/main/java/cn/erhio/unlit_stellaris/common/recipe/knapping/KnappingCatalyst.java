package cn.erhio.unlit_stellaris.common.recipe.knapping;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 打制工具或消耗品的匹配条件, 消耗量和容错次数
 */
@Getter
@AllArgsConstructor
public class KnappingCatalyst {
	/**
	 * 数据包编解码器, 默认消耗量为 1, 默认容错次数为 0
	 */
	public static final Codec<KnappingCatalyst> CODEC = RecordCodecBuilder.create((instance) -> {
		return instance.group(
				Ingredient.MAP_CODEC_NONEMPTY.forGetter(KnappingCatalyst::getIngredient),
				ExtraCodecs.POSITIVE_INT.optionalFieldOf("count", 1).forGetter(KnappingCatalyst::getCount),
				ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("tolerance", 0).forGetter(KnappingCatalyst::getTolerance)
		).apply(instance, KnappingCatalyst::new);
	});

	/**
	 * 网络同步使用的催化剂编解码器
	 */
	public static final StreamCodec<RegistryFriendlyByteBuf, KnappingCatalyst> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, KnappingCatalyst::getIngredient,
			ByteBufCodecs.VAR_INT, KnappingCatalyst::getCount,
			ByteBufCodecs.VAR_INT, KnappingCatalyst::getTolerance,
			KnappingCatalyst::new
	);

	/**
	 * 可作为催化剂的物品匹配条件
	 */
	private final Ingredient ingredient;

	/**
	 * 首次有效敲击消耗的耐久或物品数量
	 */
	private final int count;
	
	/**
	 * 石坯破碎前允许误击保留格的次数
	 */
	private final int tolerance;

	/**
	 * 检查物品是否满足催化剂的材料条件
	 *
	 * @param stack 待检查的手持物品
	 * @return 物品满足条件时返回 {@code true}
	 */
	public boolean test(ItemStack stack) {
		return ingredient.test(stack);
	}
}