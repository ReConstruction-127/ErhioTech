package cn.erhio.stellaris.api.data.recipe.builder.multiblock;

import cn.erhio.stellaris.api.data.recipe.builder.IRecipeBuilderSugar;
import cn.erhio.stellaris.api.multiblock.recipe.fuel.FuelRequirement;
import cn.erhio.stellaris.api.register.builder.multiblock.MultiblockEntry;
import cn.howxu.mmcr.api.compat.ae2lt.LightningTier;
import cn.howxu.mmcr.api.recipe.CustomRecipeIo;
import cn.howxu.mmcr.api.recipe.MachineRecipe;
import cn.howxu.mmcr.api.recipe.MachineRecipeBuilder;
import cn.howxu.mmcr.api.recipe.MachineRecipeDefinition;
import cn.howxu.mmcr.api.recipe.component.DataComponentPredicateSet;
import cn.howxu.mmcr.api.recipe.requirement.LevelRequirement;
import cn.howxu.mmcr.api.recipe.requirement.MachineRequirement;
import cn.howxu.mmcr.api.recipe.requirement.SmartInterfaceRequirement;
import cn.howxu.mmcr.api.recipe.requirement.WeatherType;
import cn.howxu.mmcr.internal.registration.MachineRecipeConverter;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.List;
import java.util.Map;

/**
 * 多方块机器配方构建器
 */
public class MultiblockRecipeBuilder implements IRecipeBuilderSugar<MultiblockRecipeBuilder> {
	private final ResourceLocation id;
	private final MachineRecipeBuilder delegate;
	private ICondition condition;

	/**
	 * 绑定配方 ID 与 MMCR 的底层构建器
	 */
	private MultiblockRecipeBuilder(ResourceLocation id) {
		this.id = id;
		delegate = MachineRecipeBuilder.recipe(id);
	}

	/**
	 * 以配方 ID 创建构建器
	 */
	public static MultiblockRecipeBuilder create(ResourceLocation id) {
		return new MultiblockRecipeBuilder(id);
	}

	/**
	 * 指定机器配方池
	 */
	public MultiblockRecipeBuilder recipePool(ResourceLocation pool) {
		delegate.recipePool(pool);
		return this;
	}

	/**
     * 使用机器注册项指定配方池
     */
	public MultiblockRecipeBuilder recipePool(MultiblockEntry pool) {
		return recipePool(pool.getId());
	}

	/**
	 * 设置单次加工的耗时, 单位 tick
	 */
	public MultiblockRecipeBuilder duration(int duration) {
		delegate.duration(duration);
		return this;
	}

	public MultiblockRecipeBuilder durationSeconds(int seconds) {
		return duration(Math.multiplyExact(20, seconds));
	}

	/**
	 * 设置配方优先级
	 */
	public MultiblockRecipeBuilder priority(int priority) {
		delegate.priority(priority);
		return this;
	}

	/**
	 * 限制本配方可占用的线程数
	 */
	public MultiblockRecipeBuilder maxThreads(int maxThreads) {
		delegate.maxThreads(maxThreads);
		return this;
	}

	/**
	 * 设置逐 tick 执行失败时是否取消配方
	 */
	public MultiblockRecipeBuilder cancelIfPerTickFails(boolean value) {
		delegate.cancelIfPerTickFails(value);
		return this;
	}

	/**
	 * 设置是否按并行等级并行执行
	 */
	public MultiblockRecipeBuilder parallelized(boolean value) {
		delegate.parallelized(value);
		return this;
	}

	/**
	 * 设置是否允许部分产出
	 */
	public MultiblockRecipeBuilder allowPartialOutputs(boolean value) {
		delegate.allowPartialOutputs(value);
		return this;
	}

	/**
	 * 添加物品输入需求
	 */
	public MultiblockRecipeBuilder inputItem(Item item, int count) {
		delegate.inputItem(item, count);
		return this;
	}

	/**
	 * 添加按材料匹配的物品输入需求
	 */
	public MultiblockRecipeBuilder inputItem(Ingredient ingredient, int count) {
		delegate.inputItem(ingredient, count);
		return this;
	}

	/**
	 * 按物品标签添加输入需求
	 */
	public MultiblockRecipeBuilder inputItem(TagKey<Item> tag, int count) {
		delegate.inputItem(tag, count);
		return this;
	}

	/**
	 * 按物品标签添加输入需求
	 */
	public MultiblockRecipeBuilder inputItemTag(TagKey<Item> tag, int count) {
		delegate.inputItemTag(tag, count);
		return this;
	}

	/**
	 * 附加组件谓词的物品输入需求
	 */
	public MultiblockRecipeBuilder inputItem(Ingredient ingredient, int count, DataComponentPredicateSet components) {
		delegate.inputItem(ingredient, count, components);
		return this;
	}

	/**
	 * 附加组件谓词与消耗概率的物品输入需求
	 */
	public MultiblockRecipeBuilder inputItem(Ingredient ingredient, int count, DataComponentPredicateSet components, float consumeChance) {
		delegate.inputItem(ingredient, count, components, consumeChance);
		return this;
	}

	/**
	 * 添加流体输入需求
	 */
	public MultiblockRecipeBuilder inputFluid(Fluid fluid, int amount) {
		delegate.inputFluid(fluid, amount);
		return this;
	}

	/**
	 * 附加消耗概率的流体输入需求
	 */
	public MultiblockRecipeBuilder inputFluid(Fluid fluid, int amount, float consumeChance) {
		delegate.inputFluid(fluid, amount, consumeChance);
		return this;
	}

	/**
	 * 添加流体输出
	 */
	public MultiblockRecipeBuilder outputFluid(Fluid fluid, int amount) {
		delegate.outputFluid(fluid, amount);
		return this;
	}

	/**
	 * 添加化学品输入需求
	 */
	public MultiblockRecipeBuilder inputChemical(ResourceLocation chemical, long amount) {
		delegate.inputChemical(chemical, amount);
		return this;
	}

	/**
	 * 附加消耗概率的化学品输入需求
	 */
	public MultiblockRecipeBuilder inputChemical(ResourceLocation chemical, long amount, float consumeChance) {
		delegate.inputChemical(chemical, amount, consumeChance);
		return this;
	}

	/**
	 * 按标签添加化学品输入需求
	 */
	public MultiblockRecipeBuilder inputChemicalTag(ResourceLocation tag, long amount) {
		delegate.inputChemicalTag(tag, amount);
		return this;
	}

	/**
	 * 按标签添加带消耗概率的化学品输入需求
	 */
	public MultiblockRecipeBuilder inputChemicalTag(ResourceLocation tag, long amount, float consumeChance) {
		delegate.inputChemicalTag(tag, amount, consumeChance);
		return this;
	}

	/**
	 * 添加化学品输出
	 */
	public MultiblockRecipeBuilder outputChemical(ResourceLocation chemical, long amount) {
		delegate.outputChemical(chemical, amount);
		return this;
	}

	/**
	 * 附加概率的化学品输出
	 */
	public MultiblockRecipeBuilder outputChemical(ResourceLocation chemical, long amount, float chance) {
		delegate.outputChemical(chemical, amount, chance);
		return this;
	}

	/**
	 * 设置输入温度要求
	 */
	public MultiblockRecipeBuilder inputHeatTemperature(double temperature) {
		delegate.inputHeatTemperature(temperature);
		return this;
	}

	/**
	 * 添加热量输出
	 */
	public MultiblockRecipeBuilder outputHeat(double heat) {
		delegate.outputHeat(heat);
		return this;
	}

	/**
	 * 添加空气输入需求
	 */
	public MultiblockRecipeBuilder inputAir(long airPerTick, float minPressure) {
		delegate.inputAir(airPerTick, minPressure);
		return this;
	}

	/**
	 * 限定来源的空气输入需求
	 */
	public MultiblockRecipeBuilder inputAir(long airPerTick, float minPressure, List<String> tags) {
		delegate.inputAir(airPerTick, minPressure, tags);
		return this;
	}

	/**
	 * 附加消耗概率的空气输入需求
	 */
	public MultiblockRecipeBuilder inputAir(long airPerTick, float minPressure, float consumeChance) {
		delegate.inputAir(airPerTick, minPressure, consumeChance);
		return this;
	}

	/**
	 * 限定来源并附加消耗概率的空气输入需求
	 */
	public MultiblockRecipeBuilder inputAir(long airPerTick, float minPressure, float consumeChance, List<String> tags) {
		delegate.inputAir(airPerTick, minPressure, consumeChance, tags);
		return this;
	}

	/**
	 * 添加空气输出
	 */
	public MultiblockRecipeBuilder outputAir(long airPerTick) {
		delegate.outputAir(airPerTick);
		return this;
	}

	/**
	 * 限定来源的空气输出
	 */
	public MultiblockRecipeBuilder outputAir(long airPerTick, List<String> tags) {
		delegate.outputAir(airPerTick, tags);
		return this;
	}

	/**
	 * 附加概率的空气输出
	 */
	public MultiblockRecipeBuilder outputAir(long airPerTick, float chance) {
		delegate.outputAir(airPerTick, chance);
		return this;
	}

	/**
	 * 限定来源并附加概率的空气输出
	 */
	public MultiblockRecipeBuilder outputAir(long airPerTick, float chance, List<String> tags) {
		delegate.outputAir(airPerTick, chance, tags);
		return this;
	}

	/**
	 * 添加应力输入需求
	 */
	public MultiblockRecipeBuilder inputStress(double stress, double minRpm) {
		delegate.inputStress(stress, minRpm);
		return this;
	}

	/**
	 * 限定来源的应力输入需求
	 */
	public MultiblockRecipeBuilder inputStress(double stress, double minRpm, List<String> tags) {
		delegate.inputStress(stress, minRpm, tags);
		return this;
	}

	/**
	 * 添加应力输出
	 */
	public MultiblockRecipeBuilder outputStress(double stress, double rpm) {
		delegate.outputStress(stress, rpm);
		return this;
	}

	/**
	 * 限定来源的应力输出
	 */
	public MultiblockRecipeBuilder outputStress(double stress, double rpm, List<String> tags) {
		delegate.outputStress(stress, rpm, tags);
		return this;
	}

	/**
	 * 每个加工刻消耗一刻燃烧时间
	 *
	 * @return
	 */
	public MultiblockRecipeBuilder fuel() {
		return fuel(1);
	}

	/**
	 * 指定每个加工刻消耗的燃烧时间
	 *
	 * @param burnTimePerTick
	 * @return
	 */
	public MultiblockRecipeBuilder fuel(int burnTimePerTick) {
		return requirement(new FuelRequirement(burnTimePerTick));
	}

	/**
	 * 添加能量输入需求
	 */
	public MultiblockRecipeBuilder inputEnergy(long fePerTick) {
		delegate.inputEnergy(fePerTick);
		return this;
	}

	/**
	 * 添加源力输入需求
	 */
	public MultiblockRecipeBuilder inputSource(long amount) {
		delegate.inputSource(amount);
		return this;
	}

	/**
	 * 附加消耗概率的源力输入需求
	 */
	public MultiblockRecipeBuilder inputSource(long amount, float consumeChance) {
		delegate.inputSource(amount, consumeChance);
		return this;
	}

	/**
	 * 添加魔力输入需求
	 */
	public MultiblockRecipeBuilder inputMana(long amount) {
		delegate.inputMana(amount);
		return this;
	}

	/**
	 * 附加消耗概率的魔力输入需求
	 */
	public MultiblockRecipeBuilder inputMana(long amount, float consumeChance) {
		delegate.inputMana(amount, consumeChance);
		return this;
	}

	/**
	 * 添加魔力输出
	 */
	public MultiblockRecipeBuilder outputMana(long amount) {
		delegate.outputMana(amount);
		return this;
	}

	/**
	 * 附加概率的魔力输出
	 */
	public MultiblockRecipeBuilder outputMana(long amount, float chance) {
		delegate.outputMana(amount, chance);
		return this;
	}

	/**
	 * 添加源力输出
	 */
	public MultiblockRecipeBuilder outputSource(long amount) {
		delegate.outputSource(amount);
		return this;
	}

	/**
	 * 附加概率的源力输出
	 */
	public MultiblockRecipeBuilder outputSource(long amount, float chance) {
		delegate.outputSource(amount, chance);
		return this;
	}

	/**
	 * 添加能量输出
	 */
	public MultiblockRecipeBuilder outputEnergy(long fePerTick) {
		delegate.outputEnergy(fePerTick);
		return this;
	}

	/**
	 * 添加闪电输入需求
	 */
	public MultiblockRecipeBuilder lightningInput(LightningTier tier, long amount) {
		delegate.lightningInput(tier, amount);
		return this;
	}

	/**
	 * 添加闪电输出
	 */
	public MultiblockRecipeBuilder lightningOutput(LightningTier tier, long amount) {
		delegate.lightningOutput(tier, amount);
		return this;
	}

	/**
	 * 附加概率的闪电输出
	 */
	public MultiblockRecipeBuilder lightningOutput(LightningTier tier, long amount, float chance) {
		delegate.lightningOutput(tier, amount, chance);
		return this;
	}

	/**
	 * 按每 tick 能量消耗添加输入需求
	 */
	public MultiblockRecipeBuilder iFEt(long fePerTick) {
		delegate.iFEt(fePerTick);
		return this;
	}

	/**
	 * 按每 tick 能量产出添加输出
	 */
	public MultiblockRecipeBuilder oFEt(long fePerTick) {
		delegate.oFEt(fePerTick);
		return this;
	}

	/**
	 * 按物品与数量添加输出
	 */
	public MultiblockRecipeBuilder outputItem(Item item, int count) {
		delegate.outputItem(item, count);
		return this;
	}

	/**
	 * 按物品堆叠添加输出
	 */
	public MultiblockRecipeBuilder outputItem(ItemStack stack) {
		delegate.outputItem(stack);
		return this;
	}

	/**
	 * 附加组件谓词的物品输出
	 */
	public MultiblockRecipeBuilder outputItem(ItemStack stack, DataComponentPredicateSet components) {
		delegate.outputItem(stack, components);
		return this;
	}

	/**
	 * 按概率添加物品输出
	 */
	public MultiblockRecipeBuilder outputChance(ItemStack stack, float chance) {
		delegate.outputChance(stack, chance);
		return this;
	}

	/**
	 * 附加组件谓词的概率物品输出
	 */
	public MultiblockRecipeBuilder outputChance(ItemStack stack, float chance, DataComponentPredicateSet components) {
		delegate.outputChance(stack, chance, components);
		return this;
	}

	/**
	 * 添加机器等级需求
	 */
	public MultiblockRecipeBuilder levelRequirement(ResourceLocation typeId, ResourceLocation levelId) {
		delegate.levelRequirement(typeId, levelId);
		return this;
	}

	/**
	 * 添加发展阶段需求
	 */
	public MultiblockRecipeBuilder stageRequirement(int minStage) {
		delegate.stageRequirement(minStage);
		return this;
	}

	/**
	 * 添加维度需求
	 */
	public MultiblockRecipeBuilder dimensionRequirement(ResourceLocation dimension) {
		delegate.dimensionRequirement(dimension);
		return this;
	}

	/**
	 * 添加生物群系需求
	 */
	public MultiblockRecipeBuilder biomeRequirement(ResourceLocation biome) {
		delegate.biomeRequirement(biome);
		return this;
	}

	/**
	 * 按 x, y, z 坐标范围添加位置需求
	 */
	public MultiblockRecipeBuilder positionRequirement(String x, String y, String z) {
		delegate.positionRequirement(x, y, z);
		return this;
	}

	/**
	 * 添加天气需求
	 */
	public MultiblockRecipeBuilder weatherRequirement(WeatherType... weathers) {
		delegate.weatherRequirement(weathers);
		return this;
	}

	/**
	 * 添加时间段需求
	 */
	public MultiblockRecipeBuilder timeRequirement(String... periods) {
		delegate.timeRequirement(periods);
		return this;
	}

	/**
	 * 指定所需的宿主机器
	 */
	public MultiblockRecipeBuilder requiredHost(ResourceLocation hostId) {
		delegate.requiredHost(hostId);
		return this;
	}

	/**
	 * 添加任意自定义需求
	 */
	public MultiblockRecipeBuilder requirement(MachineRequirement requirement) {
		delegate.requirement(requirement);
		return this;
	}

	/**
	 * 添加自定义配方输入输出
	 */
	public MultiblockRecipeBuilder custom(CustomRecipeIo io) {
		delegate.custom(io);
		return this;
	}

	/**
	 * 添加智能接口需求
	 */
	public MultiblockRecipeBuilder smartInterface(SmartInterfaceRequirement requirement) {
		delegate.smartInterface(requirement);
		return this;
	}

	/**
	 * 添加配方修正器
	 */
	public MultiblockRecipeBuilder modifier(ResourceLocation modifierId) {
		delegate.modifier(modifierId);
		return this;
	}

	/**
	 * 附加数据包加载条件
	 */
	@Override
	public MultiblockRecipeBuilder withCondition(ICondition condition) {
		this.condition = condition;
		return this;
	}

	/**
	 * 校验参数并将配方交给数据生成器
	 */
	@Override
	public void save(RecipeOutput output, ResourceLocation id) {
		if (!this.id.equals(id)) {
			throw new IllegalArgumentException("Multiblock recipe id mismatch: " + id);
		}
		MachineRecipeDefinition definition = delegate.build();
		if (!definition.modifierIds().isEmpty()) {
			throw new IllegalStateException("Modifiers cannot be resolved at datagen: " + id);
		}
		for (MachineRequirement requirement : definition.requirements()) {
			if (requirement instanceof LevelRequirement) {
				throw new IllegalStateException("Level requirements cannot be resolved at datagen: " + id);
			}
		}
		MachineRecipe recipe = MachineRecipeConverter.toRecipe(definition, Map.of(), Map.of());
		if (condition != null) {
			output.accept(id, recipe, null, condition);
		} else {
			output.accept(id, recipe, null);
		}
	}

	/**
	 * 按创建时指定的 ID 写出配方
	 */
	public void save(RecipeOutput output) {
		save(output, id);
	}
}