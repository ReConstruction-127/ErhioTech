package cn.erhio.stellaris.api.register;

import cn.erhio.stellaris.api.client.texture.FluidTexture;
import cn.erhio.stellaris.api.fluid.StFluidType;
import cn.erhio.stellaris.api.item.BasicItem;
import cn.erhio.stellaris.api.register.builder.block.StBlockBuilder;
import cn.erhio.stellaris.api.register.builder.block.architecture.ArchitectureBlockBuilder;
import cn.erhio.stellaris.api.register.builder.block.ore.OreBlockBuilder;
import cn.erhio.stellaris.api.register.builder.fluid.StFluidBuilder;
import cn.erhio.stellaris.api.register.builder.item.StItemBuilder;
import cn.erhio.stellaris.api.register.builder.item.tool.ToolBuilder;
import cn.erhio.stellaris.api.register.builder.item.tool.ToolHeadBuilder;
import cn.erhio.stellaris.api.register.builder.item.tool.ToolType;
import cn.erhio.stellaris.api.register.builder.multiblock.MultiblockBuilder;
import cn.erhio.stellaris.api.register.builder.port.PortBuilder;
import cn.erhio.stellaris.api.register.builder.recipe.StRecipeBuilder;
import cn.erhio.stellaris.api.register.builder.recipe.StRecipeTypeBuilder;
import cn.erhio.stellaris.common.block.ore.OreBlock;
import cn.erhio.stellaris.common.block.ore.OreType;
import cn.erhio.stellaris.datagen.DataGenerators;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.util.nullness.NonNullBiFunction;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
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
	public <T extends Block> ArchitectureBlockBuilder<T> architecture(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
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

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid() {
		return fluid(self());
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(self(), typeFactory);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(self(), fluidType);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture) {
		return fluid(self(), stillTexture, flowingTexture);
	}

	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull FluidTexture texture) {
		return fluid(self(), texture);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(self(), stillTexture, flowingTexture, typeFactory);
	}

	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull FluidTexture texture, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(self(), texture, typeFactory);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(self(), stillTexture, flowingTexture, fluidType);
	}

	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull FluidTexture texture, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(self(), texture, fluidType);
	}

	@Override
	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), stillTexture, flowingTexture, fluidFactory);
	}

	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull FluidTexture texture, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), texture, fluidFactory);
	}

	@Override
	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull FluidBuilder.FluidTypeFactory typeFactory, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), stillTexture, flowingTexture, typeFactory, fluidFactory);
	}

	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull FluidTexture texture, @NotNull FluidBuilder.FluidTypeFactory typeFactory, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), texture, typeFactory, fluidFactory);
	}

	@Override
	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullSupplier<FluidType> fluidType, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), stillTexture, flowingTexture, fluidType, fluidFactory);
	}

	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull FluidTexture texture, @NotNull NonNullSupplier<FluidType> fluidType, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), texture, fluidType, fluidFactory);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name) {
		return fluid(self(), name);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(self(), name, typeFactory);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(self(), name, fluidType);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture) {
		return fluid(self(), name, stillTexture, flowingTexture);
	}

	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name, @NotNull FluidTexture texture) {
		return fluid(self(), name, texture);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(self(), name, stillTexture, flowingTexture, typeFactory);
	}

	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name, @NotNull FluidTexture texture, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(self(), name, texture, typeFactory);
	}

	@Override
	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(self(), name, stillTexture, flowingTexture, fluidType);
	}

	public @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, StRegistrate> fluid(@NotNull String name, @NotNull FluidTexture texture, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(self(), name, texture, fluidType);
	}

	@Override
	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), name, stillTexture, flowingTexture, fluidFactory);
	}

	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull String name, @NotNull FluidTexture texture, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), name, texture, fluidFactory);
	}

	@Override
	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull FluidBuilder.FluidTypeFactory typeFactory, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), name, stillTexture, flowingTexture, typeFactory, fluidFactory);
	}

	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull String name, @NotNull FluidTexture texture, @NotNull FluidBuilder.FluidTypeFactory typeFactory, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), name, texture, typeFactory, fluidFactory);
	}

	@Override
	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullSupplier<FluidType> fluidType, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), name, stillTexture, flowingTexture, fluidType, fluidFactory);
	}

	public <T extends BaseFlowingFluid> @NotNull StFluidBuilder<T, StRegistrate> fluid(@NotNull String name, @NotNull FluidTexture texture, @NotNull NonNullSupplier<FluidType> fluidType, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(self(), name, texture, fluidType, fluidFactory);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent) {
		return fluid(parent, currentName());
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(parent, currentName(), typeFactory);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(parent, currentName(), fluidType);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture) {
		return fluid(parent, currentName(), stillTexture, flowingTexture);
	}

	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull FluidTexture texture) {
		return fluid(parent, currentName(), texture);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(parent, currentName(), stillTexture, flowingTexture, typeFactory);
	}

	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull FluidTexture texture, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(parent, currentName(), texture, typeFactory);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(parent, currentName(), stillTexture, flowingTexture, fluidType);
	}

	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull FluidTexture texture, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(parent, currentName(), texture, fluidType);
	}

	@Override
	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(parent, currentName(), stillTexture, flowingTexture, fluidFactory);
	}

	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull FluidTexture texture, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(parent, currentName(), texture, fluidFactory);
	}

	@Override
	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull FluidBuilder.FluidTypeFactory typeFactory, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(parent, currentName(), stillTexture, flowingTexture, typeFactory, fluidFactory);
	}

	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull FluidTexture texture, @NotNull FluidBuilder.FluidTypeFactory typeFactory, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(parent, currentName(), texture, typeFactory, fluidFactory);
	}

	@Override
	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullSupplier<FluidType> fluidType, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(parent, currentName(), stillTexture, flowingTexture, fluidType, fluidFactory);
	}

	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull FluidTexture texture, @NotNull NonNullSupplier<FluidType> fluidType, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return fluid(parent, currentName(), texture, fluidType, fluidFactory);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name) {
		return fluid(
				parent,
				name,
				ResourceLocation.fromNamespaceAndPath(getModid(), "block/" + currentName() + "_still"),
				ResourceLocation.fromNamespaceAndPath(getModid(), "block/" + currentName() + "_flow")
		);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return fluid(
				parent,
				name,
				ResourceLocation.fromNamespaceAndPath(getModid(), "block/" + currentName() + "_still"),
				ResourceLocation.fromNamespaceAndPath(getModid(), "block/" + currentName() + "_flow"),
				typeFactory
		);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name, @NotNull NonNullSupplier<FluidType> fluidType) {
		return fluid(
				parent,
				name,
				ResourceLocation.fromNamespaceAndPath(getModid(), "block/" + currentName() + "_still"),
				ResourceLocation.fromNamespaceAndPath(getModid(), "block/" + currentName() + "_flow"),
				fluidType
		);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture) {
		return StFluidBuilder.create(this, parent, name, this::accept, stillTexture, flowingTexture, StFluidType::create, BaseFlowingFluid.Flowing::new);
	}

	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name, @NotNull FluidTexture texture) {
		return StFluidBuilder.create(this, parent, name, this::accept, texture, StFluidType::create, BaseFlowingFluid.Flowing::new);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return StFluidBuilder.create(this, parent, name, this::accept, stillTexture, flowingTexture, typeFactory, BaseFlowingFluid.Flowing::new);
	}

	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name, @NotNull FluidTexture texture, @NotNull FluidBuilder.FluidTypeFactory typeFactory) {
		return StFluidBuilder.create(this, parent, name, this::accept, texture, typeFactory, BaseFlowingFluid.Flowing::new);
	}

	@Override
	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullSupplier<FluidType> fluidType) {
		return StFluidBuilder.create(this, parent, name, this::accept, stillTexture, flowingTexture, fluidType, BaseFlowingFluid.Flowing::new);
	}

	public <P> @NotNull StFluidBuilder<BaseFlowingFluid.Flowing, P> fluid(@NotNull P parent, @NotNull String name, @NotNull FluidTexture texture, @NotNull NonNullSupplier<FluidType> fluidType) {
		return StFluidBuilder.create(this, parent, name, this::accept, texture, fluidType, BaseFlowingFluid.Flowing::new);
	}

	@Override
	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return StFluidBuilder.create(this, parent, name, this::accept, stillTexture, flowingTexture, StFluidType::create, fluidFactory);
	}

	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull String name, @NotNull FluidTexture texture, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return StFluidBuilder.create(this, parent, name, this::accept, texture, StFluidType::create, fluidFactory);
	}

	@Override
	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull FluidBuilder.FluidTypeFactory typeFactory, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return StFluidBuilder.create(this, parent, name, this::accept, stillTexture, flowingTexture, typeFactory, fluidFactory);
	}

	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull String name, @NotNull FluidTexture texture, @NotNull FluidBuilder.FluidTypeFactory typeFactory, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return StFluidBuilder.create(this, parent, name, this::accept, texture, typeFactory, fluidFactory);
	}

	@Override
	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull String name, @NotNull ResourceLocation stillTexture, @NotNull ResourceLocation flowingTexture, @NotNull NonNullSupplier<FluidType> fluidType, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return StFluidBuilder.create(this, parent, name, this::accept, stillTexture, flowingTexture, fluidType, fluidFactory);
	}

	public <T extends BaseFlowingFluid, P> @NotNull StFluidBuilder<T, P> fluid(@NotNull P parent, @NotNull String name, @NotNull FluidTexture texture, @NotNull NonNullSupplier<FluidType> fluidType, @NotNull NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory) {
		return StFluidBuilder.create(this, parent, name, this::accept, texture, fluidType, fluidFactory);
	}

	public <T extends Recipe<?>> @NotNull StRecipeBuilder<T> recipe(@NotNull String name, @NotNull NonNullSupplier<? extends RecipeSerializer<T>> serializer) {
		return new StRecipeBuilder(this, name, serializer);
	}

	public <T extends Recipe<?>> @NotNull StRecipeTypeBuilder<T> recipeType(@NotNull String name, @NotNull NonNullSupplier<RecipeType<T>> factory, @NotNull Supplier<RecipeSerializer<T>> serializer) {
		return new StRecipeTypeBuilder(this, self(), name, this::accept, factory, serializer);
	}
}
