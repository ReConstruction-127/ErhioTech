package cn.erhio.unlit_stellaris.api.register;

import cn.erhio.unlit_stellaris.api.block.architecture.ArchitectureBlock;
import cn.erhio.unlit_stellaris.api.item.BasicItem;
import cn.erhio.unlit_stellaris.api.register.builder.block.StBlockBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.block.architecture.ArchitectureBlockBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.block.ore.OreBlockBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.item.StItemBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.item.tool.ToolBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.item.tool.ToolHeadBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.item.tool.ToolType;
import cn.erhio.unlit_stellaris.api.register.builder.multiblock.MultiblockBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.port.PortBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.recipe.StRecipeBuilder;
import cn.erhio.unlit_stellaris.api.register.builder.recipe.StRecipeTypeBuilder;
import cn.erhio.unlit_stellaris.common.block.ore.OreBlock;
import cn.erhio.unlit_stellaris.common.block.ore.OreType;
import cn.erhio.unlit_stellaris.datagen.DataGenerators;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.nullness.NonNullBiFunction;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class StRegistrate extends AbstractRegistrate<StRegistrate> {
	/**
	 * 私有构造函数
	 */
	private StRegistrate(String modId) {
		super(modId);
	}

	public static StRegistrate create(String modId) {
		return new StRegistrate(modId);
	}

	@Override
	public StRegistrate registerEventListeners(IEventBus bus) {
		super.registerEventListeners(bus);
		return this;
	}

	@Override
	protected void onData(GatherDataEvent event) {
		// 先等注册表查询完, 避免 Registrate 标签提供者并发双跑
		event.getLookupProvider().join();
		DataGenerators.addRegistrateProviders(event);
		super.onData(event);
	}

	/**
	 * 创建矿石方块构建器
	 *
	 * @param name    矿石名称
	 * @param factory 方块工厂
	 * @return 矿石方块构建器
	 */
	public OreBlockBuilder oreBlock(String name, NonNullBiFunction<BlockBehaviour.Properties, OreType, OreBlock> factory) {
		return entry(name, (callback) -> {
			return new OreBlockBuilder(this, name, callback, factory);
		});
	}

	/**
	 * 创建建筑方块构建器
	 *
	 * @param name    方块前缀
	 * @param factory 方块工厂
	 * @return 建筑方块构建器
	 */
	public <T extends ArchitectureBlock> ArchitectureBlockBuilder<T> architecture(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
		return entry(name, (callback) -> {
			return new ArchitectureBlockBuilder(this, name, callback, factory);
		});
	}

	/**
	 * 创建多方块机器构建器
	 *
	 * @param name 机器名称
	 * @return 多方块机器构建器
	 */
	public MultiblockBuilder multiblock(String name) {
		return new MultiblockBuilder(name);
	}

	/**
	 * 创建输入输出总线构建器
	 *
	 * @param name 端口名称
	 * @return 输入输出总线构建器
	 */
	public PortBuilder port(String name) {
		return new PortBuilder(name);
	}

	// 创建独立的工具头
	public ToolHeadBuilder toolHead(String name, ToolType type) {
		return new ToolHeadBuilder(item(name, BasicItem::new), type);
	}

	public ToolBuilder<AxeItem> axe(String name, Tier tier) {
		return axe(name, tier, AxeItem::new);
	}

	// 斧允许传入带加工余物的实现
	public <T extends AxeItem> ToolBuilder<T> axe(String name, Tier tier, NonNullBiFunction<Tier, Item.Properties, T> factory) {
		return digger(name, ToolType.AXE, tier, factory, 7.0F, -3.2F);
	}

	public ToolBuilder<PickaxeItem> pickaxe(String name, Tier tier) {
		return digger(name, ToolType.PICKAXE, tier, PickaxeItem::new, 1.0F, -2.8F);
	}

	public ToolBuilder<ShovelItem> shovel(String name, Tier tier) {
		return digger(name, ToolType.SHOVEL, tier, ShovelItem::new, 1.5F, -3.0F);
	}

	public ToolBuilder<HoeItem> hoe(String name, Tier tier) {
		return digger(name, ToolType.HOE, tier, HoeItem::new, -tier.getAttackDamageBonus(), -2.0F);
	}

	public ToolBuilder<SwordItem> sword(String name, Tier tier) {
		return new ToolBuilder(item(name, (properties) -> {
			return new SwordItem(tier, properties.attributes(SwordItem.createAttributes(tier, 3, -2.4F)));
		}), ToolType.SWORD);
	}

	public ToolBuilder<DiggerItem> hammer(String name, int durability) {
		return new ToolBuilder(item(name, (properties) -> {
					return new DiggerItem(
							Tiers.STONE,
							BlockTags.MINEABLE_WITH_PICKAXE,
							properties.durability(durability).attributes(DiggerItem.createAttributes(Tiers.STONE, 7.0F, -3.5F))
					);
				}), ToolType.HAMMER);
	}

	// 采掘类工具共用等级和攻击属性配置
	public <T extends DiggerItem> ToolBuilder<T> digger(
			String name,
			ToolType type,
			Tier tier,
			NonNullBiFunction<Tier, Item.Properties, T> factory,
			float damage,
			float speed
	) {
		return new ToolBuilder(item(name, (properties) -> {
			return factory.apply(tier, properties.attributes(DiggerItem.createAttributes(tier, damage, speed)));
		}), type);
	}

	@Override
	public <T extends Item> @NotNull StItemBuilder<T, StRegistrate> item(@NotNull NonNullFunction<Item.Properties, T> factory) {
		return item(self(), factory);
	}

	@Override
	public <T extends Item> @NotNull StItemBuilder<T, StRegistrate> item(@NotNull String name, @NotNull NonNullFunction<Item.Properties, T> factory) {
		return item(self(), name, factory);
	}

	@Override
	public <T extends Item, P> @NotNull StItemBuilder<T, P> item(@NotNull P parent, @NotNull NonNullFunction<Item.Properties, T> factory) {
		return item(parent, currentName(), factory);
	}

	@Override
	public <T extends Item, P> @NotNull StItemBuilder<T, P> item(@NotNull P parent, @NotNull String name, @NotNull NonNullFunction<Item.Properties, T> factory) {
		return StItemBuilder.create(this, parent, name, this::accept, factory);
	}

	@Override
	public <T extends Block> @NotNull StBlockBuilder<T, StRegistrate> block(@NotNull NonNullFunction<BlockBehaviour.Properties, T> factory) {
		return block(self(), factory);
	}

	@Override
	public <T extends Block> @NotNull StBlockBuilder<T, StRegistrate> block(@NotNull String name, @NotNull NonNullFunction<BlockBehaviour.Properties, T> factory) {
		return block(self(), name, factory);
	}

	@Override
	public <T extends Block, P> @NotNull StBlockBuilder<T, P> block(@NotNull P parent, @NotNull NonNullFunction<BlockBehaviour.Properties, T> factory) {
		return block(parent, currentName(), factory);
	}

	@Override
	public <T extends Block, P> @NotNull StBlockBuilder<T, P> block(@NotNull P parent, @NotNull String name, @NotNull NonNullFunction<BlockBehaviour.Properties, T> factory) {
		return StBlockBuilder.create(this, parent, name, this::accept, factory);
	}

	public <T extends Recipe<?>> @NotNull StRecipeBuilder<T> recipe(@NotNull String name, @NotNull NonNullSupplier<? extends RecipeSerializer<T>> serializer) {
		return new StRecipeBuilder(this, name, serializer);
	}

	public <T extends Recipe<?>> @NotNull StRecipeTypeBuilder<T> recipeType(@NotNull String name, @NotNull NonNullSupplier<RecipeType<T>> factory, @NotNull Supplier<RecipeSerializer<T>> serializer) {
		return new StRecipeTypeBuilder(this, self(), name, this::accept, factory, serializer);
	}
}
