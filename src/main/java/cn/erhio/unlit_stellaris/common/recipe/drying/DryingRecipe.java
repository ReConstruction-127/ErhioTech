package cn.erhio.unlit_stellaris.common.recipe.drying;

import cn.erhio.unlit_stellaris.common.register.StRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 晾晒架的输入材料, 产物和晾晒时长
 */
@Getter
@AllArgsConstructor
public class DryingRecipe implements Recipe<SingleRecipeInput> {
	/**
	 * 可晾晒的输入材料
	 */
	private final Ingredient ingredient;
	/**
	 * 晾晒完成后替换到槽位中的产物
	 */
	private final ItemStack result;
	/**
	 * 完成晾晒所需的游戏刻数
	 */
	private final int time;

	/**
	 * JSON 产物只记录物品 ID, 读入后数量为 1
	 */
	private static final Codec<ItemStack> RESULT_CODEC = RecordCodecBuilder.create((instance) -> {
		return instance.group(
				BuiltInRegistries.ITEM.byNameCodec().fieldOf("id").forGetter(ItemStack::getItem)
		).apply(instance, ItemStack::new);
	});

	/**
	 * 数据包中的输入材料, 产物和非负晾晒时长
	 */
	public static final MapCodec<DryingRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				Ingredient.MAP_CODEC_NONEMPTY.fieldOf("ingredient").forGetter(DryingRecipe::getIngredient),
				RESULT_CODEC.fieldOf("result").forGetter(DryingRecipe::getResult),
				ExtraCodecs.NON_NEGATIVE_INT.fieldOf("time").forGetter(DryingRecipe::getTime)
		).apply(instance, DryingRecipe::new);
	});

	/**
	 * 向客户端同步材料, 产物和晾晒时长的编解码器
	 */
	public static final StreamCodec<RegistryFriendlyByteBuf, DryingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, DryingRecipe::getIngredient,
			ItemStack.STREAM_CODEC, DryingRecipe::getResult,
			ByteBufCodecs.VAR_INT, DryingRecipe::getTime,
			DryingRecipe::new
	);

	/**
	 * 检查物品能否作为本配方的输入
	 *
	 * @param stack 待匹配的物品堆叠
	 * @return 物品符合配方材料时返回 {@code true}
	 */
	public boolean test(ItemStack stack) {
		return ingredient.test(stack);
	}

	/**
	 * 读取全部晾晒配方并按配方 ID 排序
	 *
	 * @param level 用于查找配方的世界
	 * @return 排序后的配方条目列表
	 */
	public static List<RecipeHolder<DryingRecipe>> all(Level level) {
		RecipeManager manager = level.getRecipeManager();
		List<RecipeHolder<DryingRecipe>> list = new ArrayList(manager.getAllRecipesFor(StRecipeTypes.DRYING.getRecipeType()));
		list.sort(Comparator.comparing(RecipeHolder::id));
		return list;
	}

	/**
	 * 按配方 ID 的顺序取第一条匹配输入物品的晾晒配方
	 *
	 * @param level 用于查找配方的世界
	 * @param stack 待晾晒的物品堆叠
	 * @return 匹配的配方条目, 未找到时为 null
	 */
	public static RecipeHolder<DryingRecipe> find(Level level, ItemStack stack) {
		for (RecipeHolder<DryingRecipe> holder : all(level)) {
			if (holder.value().test(stack)) {
				return holder;
			}
		}
		return null;
	}

	/**
	 * 满足通用配方接口, 晾晒的实际匹配由晾晒架通过材料条件判断
	 *
	 * @param input 单物品配方输入
	 * @param level 当前世界
	 * @return 始终返回 {@code true}
	 */
	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		return true;
	}

	/**
	 * 复制配方配置的产物
	 *
	 * @param input      单物品配方输入
	 * @param registries 注册表查询入口
	 * @return 产物物品堆叠的副本
	 */
	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
		return result.copy();
	}

	/**
	 * 晾晒玩法不受原版合成网格尺寸限制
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
	 * 返回本配方唯一一种输入材料
	 *
	 * @return 供配方查看器等调用方读取的材料列表
	 */
	@Override
	public NonNullList<Ingredient> getIngredients() {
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
	 * 获取注册的晾晒配方序列化器
	 *
	 * @return 晾晒配方序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return StRecipeTypes.DRYING.getSerializer();
	}

	/**
	 * 获取注册的晾晒配方类型
	 *
	 * @return 晾晒配方类型
	 */
	@Override
	public RecipeType<?> getType() {
		return StRecipeTypes.DRYING.getRecipeType();
	}
}