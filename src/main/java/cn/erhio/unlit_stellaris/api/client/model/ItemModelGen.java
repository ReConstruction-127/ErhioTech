package cn.erhio.unlit_stellaris.api.client.model;

import cn.erhio.unlit_stellaris.api.StApis;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateItemModelProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;

public class ItemModelGen {
	// 手柄位于底层, 工具头覆盖连接处
	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> layeredTool(
			String handle,
			String head
	) {
		return (context, provider) -> {
			provider.handheld(context::getEntry, provider.modLoc(handle))
					.texture("layer1", provider.modLoc(head));
		};
	}

	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> generated(ResourceLocation texture) {
		return (context, provider) -> {
			provider.generated(context::getEntry, texture);
		};
	}

	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> generated(String texture) {
		return (context, provider) -> {
			provider.generated(context::getEntry, provider.modLoc(texture));
		};
	}

	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> handheld(ResourceLocation texture) {
		return (context, provider) -> {
			provider.handheld(context::getEntry, texture);
		};
	}

	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> handheld(String texture) {
		return (context, provider) -> {
			provider.handheld(context::getEntry, provider.modLoc(texture));
		};
	}

	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> customModel(ResourceLocation model) {
		return (context, provider) -> {
			provider.getBuilder(context.getName())
					.parent(provider.getExistingFile(model));
		};
	}

	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> customModel(String model) {
		return (context, provider) -> {
			provider.getBuilder(context.getName())
					.parent(provider.getExistingFile(provider.modLoc(model)));
		};
	}

	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> withModel(ResourceLocation model) {
		return (context, provider) -> {
			provider.withExistingParent(context.getName(), model);
		};
	}

	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> withModel(String model) {
		return (context, provider) -> {
			provider.withExistingParent(context.getName(), provider.modLoc(model));
		};
	}

	/**
	 * 使用材料目录下的同名贴图生成物品模型
	 *
	 * @return 材料模型生成器
	 */
	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> materialModel() {
		return (context, provider) -> {
			provider.generated(context::getEntry, provider.modLoc("item/material/" + provider.name(context::getEntry)));
		};
	}

	/**
	 * 生成碎块模型, 以地表石块的模型为底板替换贴图
	 *
	 * @param texture 石块贴图
	 * @return 物品模型生成器
	 */
	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> pieceModel(String texture) {
		return (context, provider) -> {
			provider.withExistingParent(provider.name(context::getEntry), provider.modLoc("block/loose_stone"))
					.texture("stone", texture);
		};
	}

	/**
	 * 生成碎块模型, 以地表石块的模型为底板替换贴图
	 *
	 * @param texture 石块贴图
	 * @return 物品模型生成器
	 */
	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> pieceModel(ResourceLocation texture) {
		return (context, provider) -> {
			provider.withExistingParent(provider.name(context::getEntry), provider.modLoc("block/loose_stone"))
					.texture("stone", texture);
		};
	}

	/**
	 * 生成动态流体桶模型, 流体取自桶物品自身
	 *
	 * @return 物品模型生成器
	 */
	public static <T extends BucketItem> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> fluidBucket() {
		return (context, provider) -> {
			provider.withExistingParent(context.getName(), StApis.loadNeoForge("item/bucket_drip"))
					.customLoader(DynamicFluidContainerModelBuilder::begin)
					.fluid(context.getEntry().content);
		};
	}

	/**
	 * 生成动态流体容器模型, 流体为占位显示
	 *
	 * @param fluid 占位流体
	 * @return 物品模型生成器
	 */
	public static <T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> fluidContainer(Fluid fluid) {
		return (context, provider) -> {
			provider.withExistingParent(context.getName(), StApis.loadNeoForge("item/bucket_drip"))
					.customLoader(DynamicFluidContainerModelBuilder::begin)
					.fluid(fluid);
		};
	}
}