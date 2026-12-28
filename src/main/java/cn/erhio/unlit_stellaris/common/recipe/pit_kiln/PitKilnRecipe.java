package cn.erhio.unlit_stellaris.common.recipe.pit_kiln;

import cn.erhio.unlit_stellaris.api.StApis;
import cn.erhio.unlit_stellaris.common.register.StRecipeTypes;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * 坑窑的单件转化和整窑方案共用一种配方类型
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PitKilnRecipe implements Recipe<SingleRecipeInput> {
	// 保留原方案 ID, 已装填的坑窑仍可按存档中的 ID 查询
	public static final ResourceLocation DEFAULT_BATCH = StApis.loadResource("pit_kiln_batch/pottery");
	private final Ingredient ingredient;
	private final ItemStack result;
	private final ResourceLocation batchId;
	@Nullable
	private final PitKilnBatchRecipe rules;

	private static final MapCodec<PitKilnRecipe> SINGLE = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(PitKilnRecipe::getIngredient),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(PitKilnRecipe::getResult),
				ResourceLocation.CODEC.optionalFieldOf("batch_id", DEFAULT_BATCH).forGetter(PitKilnRecipe::getBatchId)
		).apply(instance, PitKilnRecipe::new);
	});

	public static final MapCodec<PitKilnRecipe> CODEC = Codec.mapEither(
			withBatchFlag(true, PitKilnBatchRecipe.CODEC), withBatchFlag(false, SINGLE)
	).xmap((entry) -> {
		return entry.map(PitKilnRecipe::new, Function.identity());
	}, (recipe) -> {
		return recipe.isBatch() ? Either.left(recipe.rules) : Either.right(recipe);
	});

	private static final StreamCodec<RegistryFriendlyByteBuf, PitKilnRecipe> SINGLE_STREAM = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, PitKilnRecipe::getIngredient,
			ItemStack.STREAM_CODEC, PitKilnRecipe::getResult,
			ResourceLocation.STREAM_CODEC, PitKilnRecipe::getBatchId,
			PitKilnRecipe::new
	);

	public static final StreamCodec<RegistryFriendlyByteBuf, PitKilnRecipe> STREAM_CODEC = StreamCodec.of(
			PitKilnRecipe::encode, PitKilnRecipe::decode
	);

	/**
	 * 单件配方仅保存输入, 产物和方案 ID
	 */
	public PitKilnRecipe(Ingredient ingredient, ItemStack result, ResourceLocation batchId) {
		this(ingredient, result, batchId, null);
	}

	/**
	 * 整窑方案只提供烧制条件, 不占用坯位
	 */
	public PitKilnRecipe(PitKilnBatchRecipe rules) {
		this(Ingredient.EMPTY, ItemStack.EMPTY, DEFAULT_BATCH, rules);
	}

	/**
	 * 缺省 batch 时只接受整窑字段, 单件必须显式写 false
	 */
	private static <T> MapCodec<T> withBatchFlag(boolean batch, MapCodec<T> fields) {
		MapCodec<Boolean> flag = Codec.BOOL.optionalFieldOf("batch", true).validate((value) -> {
			if (value != batch) {
				return DataResult.error(() -> {
					return "Expected batch=" + batch;
				});
			}
			return DataResult.success(value);
		});
		return Codec.mapPair(flag, fields).xmap(Pair::getSecond, (value) -> {
			return Pair.of(batch, value);
		});
	}

	/**
	 * 根据方案内容区分整窑和单件
	 */
	public boolean isBatch() {
		return rules != null;
	}

	/**
	 * 先同步类型标记, 再发送对应分支的字段
	 */
	private static void encode(RegistryFriendlyByteBuf buffer, PitKilnRecipe recipe) {
		buffer.writeBoolean(recipe.isBatch());
		if (recipe.rules != null) {
			PitKilnBatchRecipe.STREAM_CODEC.encode(buffer, recipe.rules);
		} else {
			SINGLE_STREAM.encode(buffer, recipe);
		}
	}

	/**
	 * 按服务端发送的标记读取配方
	 */
	private static PitKilnRecipe decode(RegistryFriendlyByteBuf buffer) {
		if (buffer.readBoolean()) {
			return new PitKilnRecipe(PitKilnBatchRecipe.STREAM_CODEC.decode(buffer));
		}
		return SINGLE_STREAM.decode(buffer);
	}

	/**
	 * 检查单个坯位是否匹配
	 */
	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return !isBatch() && ingredient.test(input.item());
	}

	/**
	 * 复制成品, 避免多个坯位共用物品栈
	 */
	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
		return result.copy();
	}

	/**
	 * 坑窑烧制玩法不受原版合成网格尺寸限制
	 *
	 * @param width  合成网格宽度
	 * @param height 合成网格高度
	 * @return 始终返回 {@code true}
	 */
	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	/**
	 * 提供界面展示用的配方产物
	 *
	 * @param provider 注册表查询入口
	 * @return 配方保存的原始产物堆叠
	 */
	@Override
	public ItemStack getResultItem(HolderLookup.Provider provider) {
		return result;
	}

	/**
	 * 公开单件输入或整窑材料和工具
	 *
	 * @return 供配方查看器等调用方读取的材料列表
	 */
	@Override
	public NonNullList<Ingredient> getIngredients() {
		if (rules != null) {
			return NonNullList.of(Ingredient.EMPTY, rules.getBedding().ingredient(), rules.getFuel().ingredient(), rules.getIgniter());
		}
		return NonNullList.of(Ingredient.EMPTY, ingredient);
	}

	/**
	 * 标记为特殊配方, 不在原版配方书中解锁
	 *
	 * @return 始终返回 {@code true}
	 */
	@Override
	public boolean isSpecial() {
		return true;
	}

	/**
	 * 获取注册的坑窑烧制配方序列化器
	 *
	 * @return 坑窑烧制配方序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return StRecipeTypes.PIT_KILN.getSerializer();
	}

	/**
	 * 获取注册的坑窑烧制配方类型
	 *
	 * @return 坑窑烧制配方类型
	 */
	@Override
	public RecipeType<?> getType() {
		return StRecipeTypes.PIT_KILN.getRecipeType();
	}
}