package cn.erhio.unlit_stellaris.common.recipe.knapping;

import cn.erhio.unlit_stellaris.common.register.StRecipeTypes;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 石器打制的图样, 工具候选, 材料和产物
 */
@Getter
public class KnappingRecipe implements Recipe<SingleRecipeInput> {
	/**
	 * 按行保存的原始打制图样
	 */
	private final List<String> pattern;

	/**
	 * 允许使用的打制工具或消耗品列表
	 */
	private final List<KnappingCatalyst> catalysts;

	/**
	 * 彼此可替代的材料候选及所需数量
	 */
	private final List<SizedIngredient> materials;

	/**
	 * 打制完成后取得的物品
	 */
	private final ItemStack result;

	/**
	 * 图样中最长一行的宽度
	 */
	private final int width;

	/**
	 * 图样的总行数
	 */
	private final int height;

	/**
	 * 按行索引保存的保留格
	 */
	private final BitSet outline;

	/**
	 * 材料可写成一项或数组, 编码时统一写为数组
	 */
	private static final Codec<List<SizedIngredient>> MATERIAL_CODEC = Codec.either(SizedIngredient.FLAT_CODEC, SizedIngredient.FLAT_CODEC.listOf())
			.xmap((either) -> {
				List<SizedIngredient> list = new ArrayList();
				either.ifLeft(list::add);
				either.ifRight(list::addAll);
				return list;
			}, (list) -> {
				return Either.right(list);
			});

	/**
	 * 数据包中的图样, 催化剂, 材料和产物
	 */
	public static final MapCodec<KnappingRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				Codec.STRING.listOf().fieldOf("pattern").forGetter(KnappingRecipe::getPattern),
				KnappingCatalyst.CODEC.listOf().fieldOf("catalyst").forGetter(KnappingRecipe::getCatalysts),
				MATERIAL_CODEC.fieldOf("material").forGetter(KnappingRecipe::getMaterials),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(KnappingRecipe::getResult)
		).apply(instance, KnappingRecipe::new);
	});

	/**
	 * 向客户端同步打制配方的编解码器
	 */
	public static final StreamCodec<RegistryFriendlyByteBuf, KnappingRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), KnappingRecipe::getPattern,
			KnappingCatalyst.STREAM_CODEC.apply(ByteBufCodecs.list()), KnappingRecipe::getCatalysts,
			SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), KnappingRecipe::getMaterials,
			ItemStack.STREAM_CODEC, KnappingRecipe::getResult,
			KnappingRecipe::new
	);

	/**
	 * 根据图样的最长行和行数确定网格尺寸, 将井号记为保留格
	 *
	 * @param pattern   按行定义的打制图样
	 * @param catalysts 可用的打制工具或消耗品
	 * @param materials 可替代使用的材料及各自所需数量
	 * @param result    打制完成后的产物
	 */
	public KnappingRecipe(List<String> pattern, List<KnappingCatalyst> catalysts, List<SizedIngredient> materials, ItemStack result) {
		this.pattern = List.copyOf(pattern);
		this.catalysts = List.copyOf(catalysts);
		this.materials = List.copyOf(materials);
		this.result = result;

		width = pattern.stream().mapToInt(String::length).max().orElse(0);
		height = pattern.size();
		outline = new BitSet(width * height);

		for (int row = 0; row < pattern.size(); row++) {
			String line = pattern.get(row);
			for (int column = 0; column < line.length(); column++) {
				if (line.charAt(column) == '#') {
					outline.set(row * width + column);
				}
			}
		}
	}

	/**
	 * 创建还未敲除任何格子的石坯状态
	 *
	 * @return 所有格子均存在的位集
	 */
	public BitSet createMask() {
		BitSet mask = new BitSet(width * height);
		mask.set(0, width * height);
		return mask;
	}

	/**
	 * 检查格子是否仍存在且处于外沿或与缺口四向相邻
	 *
	 * @param mask  当前尚未敲除的格子
	 * @param index 要检查的格子下标
	 * @return 格子已暴露时返回 {@code true}
	 */
	public boolean exposed(BitSet mask, int index) {
		if (!mask.get(index)) {
			return false;
		}

		int row = index / width;
		int column = index % width;

		if (row == 0 || row == height - 1 || column == 0 || column == width - 1) {
			return true;
		}
		return !mask.get(index - 1) || !mask.get(index + 1) || !mask.get(index - width) || !mask.get(index + width);
	}

	/**
	 * 统计尚未敲除且不属于保留轮廓的格子
	 *
	 * @param mask 当前尚未敲除的格子
	 * @return 仍需敲除的格子数
	 */
	public int remaining(BitSet mask) {
		BitSet left = new BitSet();
		left.or(mask);
		left.andNot(outline);
		return left.cardinality();
	}

	/**
	 * 按配方顺序取首个匹配手持物品的催化剂
	 *
	 * @param tool 用于打制的手持物品
	 * @return 匹配的催化剂, 未找到时为 null
	 */
	public KnappingCatalyst getCatalyst(ItemStack tool) {
		for (KnappingCatalyst catalyst : catalysts) {
			if (catalyst.test(tool)) {
				return catalyst;
			}
		}
		return null;
	}

	/**
	 * 读取全部打制配方并按配方 ID 排序
	 *
	 * @param level 用于查找配方的世界
	 * @return 排序后的配方条目列表
	 */
	public static List<RecipeHolder<KnappingRecipe>> all(Level level) {
		RecipeManager manager = level.getRecipeManager();
		List<RecipeHolder<KnappingRecipe>> list = new ArrayList(manager.getAllRecipesFor(StRecipeTypes.KNAPPING.getRecipeType()));
		list.sort(Comparator.comparing(RecipeHolder::id));
		return list;
	}

	/**
	 * 按完整配方 ID 查找石器打制配方
	 *
	 * @param level 用于查找配方的世界
	 * @param id    带命名空间的配方 ID
	 * @return 匹配的打制配方条目, 未找到或类型不符时为 null
	 */
	public static RecipeHolder<KnappingRecipe> find(Level level, ResourceLocation id) {
		Optional<RecipeHolder<?>> holder = level.getRecipeManager().byKey(id);

		if (holder.isEmpty() || !(holder.get().value() instanceof KnappingRecipe recipe)) {
			return null;
		}
		return new RecipeHolder(holder.get().id(), recipe);
	}

	/**
	 * 筛出指定工具可用的打制配方
	 *
	 * @param level 用于查找配方的世界
	 * @param tool  用于筛选的手持物品
	 * @return 按配方 ID 排序的匹配条目
	 */
	public static List<RecipeHolder<KnappingRecipe>> collect(Level level, ItemStack tool) {
		List<RecipeHolder<KnappingRecipe>> list = new ArrayList();

		for (RecipeHolder<KnappingRecipe> holder : all(level)) {
			if (holder.value().getCatalyst(tool) != null) {
				list.add(holder);
			}
		}
		return list;
	}

	/**
	 * 满足通用配方接口, 打制的实际匹配由会话校验工具与材料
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
	 * 打制玩法不受原版合成网格尺寸限制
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
	 * 提取各材料候选的匹配条件, 数量仍由带数量的材料单独保存
	 *
	 * @return 供配方查看器等调用方读取的材料列表
	 */
	@Override
	public NonNullList<Ingredient> getIngredients() {
		NonNullList<Ingredient> list = NonNullList.create();
		for (SizedIngredient material : materials) {
			list.add(material.ingredient());
		}
		return list;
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
	 * 获取注册的打制配方序列化器
	 *
	 * @return 打制配方序列化器
	 */
	@Override
	public RecipeSerializer<?> getSerializer() {
		return StRecipeTypes.KNAPPING.getSerializer();
	}

	/**
	 * 获取注册的打制配方类型
	 *
	 * @return 打制配方类型
	 */
	@Override
	public RecipeType<?> getType() {
		return StRecipeTypes.KNAPPING.getRecipeType();
	}
}