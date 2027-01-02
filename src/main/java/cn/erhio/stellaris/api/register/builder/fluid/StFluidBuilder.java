package cn.erhio.stellaris.api.register.builder.fluid;

import cn.erhio.stellaris.api.client.fluid.StFluidTypeExtension;
import cn.erhio.stellaris.api.client.model.ItemModelGen;
import cn.erhio.stellaris.api.item.StFluidBucketItem;
import cn.erhio.stellaris.api.register.builder.block.StBlockBuilder;
import cn.erhio.stellaris.api.register.builder.item.StItemBuilder;
import cn.erhio.stellaris.common.register.StCreativeTabs;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.providers.*;
import com.tterrag.registrate.util.nullness.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import top.matcha.material_core.api.client.texture.FluidTexture;

import java.util.function.Supplier;

public class StFluidBuilder<T extends BaseFlowingFluid, P> extends FluidBuilder<T, P> {
	private final ResourceLocation stillTexture;
	private final ResourceLocation flowingTexture;

	protected StFluidBuilder(
			AbstractRegistrate<?> owner,
			P parent,
			String name,
			BuilderCallback callback,
			ResourceLocation stillTexture,
			ResourceLocation flowingTexture,
			FluidTypeFactory typeFactory,
			NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory
	) {
		super(owner, parent, name, callback, stillTexture, flowingTexture, typeFactory, fluidFactory);
		this.stillTexture = stillTexture;
		this.flowingTexture = flowingTexture;
	}

	protected StFluidBuilder(
			AbstractRegistrate<?> owner,
			P parent,
			String name,
			BuilderCallback callback,
			ResourceLocation stillTexture,
			ResourceLocation flowingTexture,
			NonNullSupplier<FluidType> fluidType,
			NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory
	) {
		super(owner, parent, name, callback, stillTexture, flowingTexture, fluidType, fluidFactory);
		this.stillTexture = stillTexture;
		this.flowingTexture = flowingTexture;
	}

	public static <T extends BaseFlowingFluid, P> StFluidBuilder<T, P> create(
			AbstractRegistrate<?> owner,
			P parent,
			String name,
			BuilderCallback callback,
			ResourceLocation stillTexture,
			ResourceLocation flowingTexture,
			FluidTypeFactory typeFactory,
			NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory
	) {
		StFluidBuilder<T, P> builder = new StFluidBuilder<>(owner, parent, name, callback, stillTexture, flowingTexture, typeFactory, fluidFactory);
		return configure(builder, stillTexture, flowingTexture);
	}

	public static <T extends BaseFlowingFluid, P> StFluidBuilder<T, P> create(
			AbstractRegistrate<?> owner,
			P parent,
			String name,
			BuilderCallback callback,
			ResourceLocation stillTexture,
			ResourceLocation flowingTexture,
			NonNullSupplier<FluidType> fluidType,
			NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory
	) {
		StFluidBuilder<T, P> builder = new StFluidBuilder<>(owner, parent, name, callback, stillTexture, flowingTexture, fluidType, fluidFactory);
		return configure(builder, stillTexture, flowingTexture);
	}

	public static <T extends BaseFlowingFluid, P> StFluidBuilder<T, P> create(
			AbstractRegistrate<?> owner,
			P parent,
			String name,
			BuilderCallback callback,
			FluidTexture texture,
			FluidTypeFactory typeFactory,
			NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory
	) {
		return create(owner, parent, name, callback, texture.getStill(), texture.getFlow(), typeFactory, fluidFactory);
	}

	public static <T extends BaseFlowingFluid, P> StFluidBuilder<T, P> create(
			AbstractRegistrate<?> owner,
			P parent,
			String name,
			BuilderCallback callback,
			FluidTexture texture,
			NonNullSupplier<FluidType> fluidType,
			NonNullFunction<BaseFlowingFluid.Properties, T> fluidFactory
	) {
		return create(owner, parent, name, callback, texture.getStill(), texture.getFlow(), fluidType, fluidFactory);
	}

	/**
	 * 补齐与原生流体构建器一致的默认数据
	 */
	private static <T extends BaseFlowingFluid, P> StFluidBuilder<T, P> configure(
			StFluidBuilder<T, P> builder,
			ResourceLocation stillTexture,
			ResourceLocation flowingTexture
	) {
		return builder.defaultLang()
				.defaultSource()
				.defaultBlock()
				.defaultBucket()
				.clientExtension(() -> {
					return () -> {
						return new StFluidTypeExtension(stillTexture, flowingTexture);
					};
				});
	}

	/**
	 * 配置为浴液, 按注册贴图着色, 不生成流体方块且桶禁止倾倒
	 */
	public StFluidBuilder<T, P> bath(String name, int tint) {
		clientExtension(() -> {
			return () -> {
				return new StFluidTypeExtension(stillTexture, flowingTexture, tint);
			};
		});
		lang(name);
		source(BaseFlowingFluid.Source::new);
		noBlock();
		bucket(StFluidBucketItem::new)
				.lang(name + " Bucket")
				.model(ItemModelGen.fluidBucket())
				.color(() -> {
					return DynamicFluidContainerModel.Colors::new;
				})
				.tab(StCreativeTabs.MAIN.getKey())
				.build();
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> clientExtension(@NotNull NonNullSupplier<Supplier<IClientFluidTypeExtensions>> clientExtension) {
		super.clientExtension(clientExtension);
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> properties(@NotNull NonNullConsumer<FluidType.Properties> cons) {
		super.properties(cons);
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> fluidProperties(@NotNull NonNullConsumer<BaseFlowingFluid.Properties> cons) {
		super.fluidProperties(cons);
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> defaultLang() {
		super.defaultLang();
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> lang(@NotNull String name) {
		super.lang(name);
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> renderType(@NotNull Supplier<Supplier<RenderType>> layer) {
		super.renderType(layer);
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> defaultSource() {
		super.defaultSource();
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> source(@NotNull NonNullFunction<BaseFlowingFluid.Properties, ? extends BaseFlowingFluid> factory) {
		super.source(factory);
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> defaultBlock() {
		super.defaultBlock();
		return this;
	}

	@Override
	public @NotNull StBlockBuilder<LiquidBlock, FluidBuilder<T, P>> block() {
		return (StBlockBuilder<LiquidBlock, FluidBuilder<T, P>>) super.block();
	}

	@Override
	public <B extends LiquidBlock> @NotNull StBlockBuilder<B, FluidBuilder<T, P>> block(@NotNull NonNullBiFunction<T, BlockBehaviour.Properties, ? extends B> factory) {
		return (StBlockBuilder<B, FluidBuilder<T, P>>) super.block(factory);
	}

	@Override
	public @NotNull StFluidBuilder<T, P> noBlock() {
		super.noBlock();
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> defaultBucket() {
		super.defaultBucket();
		return this;
	}

	@Override
	public @NotNull StItemBuilder<BucketItem, FluidBuilder<T, P>> bucket() {
		return (StItemBuilder<BucketItem, FluidBuilder<T, P>>) super.bucket();
	}

	@Override
	public <I extends BucketItem> @NotNull StItemBuilder<I, FluidBuilder<T, P>> bucket(@NotNull NonNullBiFunction<BaseFlowingFluid, Item.Properties, ? extends I> factory) {
		return (StItemBuilder<I, FluidBuilder<T, P>>) super.bucket(factory);
	}

	@Override
	public @NotNull StFluidBuilder<T, P> noBucket() {
		super.noBucket();
		return this;
	}

	@Override
	public @NotNull StFluidBuilder<T, P> onRegister(@NotNull NonNullConsumer<? super T> cons) {
		super.onRegister(cons);
		return this;
	}

	@Override
	public <OR> @NotNull StFluidBuilder<T, P> onRegisterAfter(@NotNull ResourceKey<? extends Registry<OR>> registry, @NotNull NonNullConsumer<? super T> cons) {
		super.onRegisterAfter(registry, cons);
		return this;
	}

	@Override
	public <D extends RegistrateProvider> @NotNull StFluidBuilder<T, P> setData(@NotNull ProviderType<? extends D> type, @NotNull NonNullBiConsumer<DataGenContext<Fluid, T>, D> cons) {
		super.setData(type, cons);
		return this;
	}

	@Override
	public <D extends RegistrateProvider> @NotNull StFluidBuilder<T, P> addMiscData(@NotNull ProviderType<? extends D> type, @NotNull NonNullConsumer<? extends D> cons) {
		super.addMiscData(type, cons);
		return this;
	}
}