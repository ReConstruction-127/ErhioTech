package cn.erhio.unlit_stellaris.api.client.lang;

import cn.erhio.unlit_stellaris.api.register.builder.multiblock.MultiblockEntry;
import com.tterrag.registrate.util.entry.FluidEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Optional;

public interface ILangSugar {
	void add(String key, String value);

	default void addItem(Item item, String name) {
		add(item.getDescriptionId(), name);
	}

	default void addItem(NonNullSupplier<? extends Item> item, String name) {
		addItem(item.get(), name);
	}

	default void addBlock(Block block, String name) {
		add(block.getDescriptionId(), name);
	}

	default void addBlock(NonNullSupplier<? extends Block> block, String name) {
		addBlock(block.get(), name);
	}

	default void addFluid(Fluid fluid, String name) {
		add(fluid.getFluidType().getDescriptionId(), name);
	}

	default void addFluid(NonNullSupplier<? extends Fluid> fluid, String name) {
		addFluid(fluid.get(), name);
	}

	default void addFluid(FluidEntry<?> fluid, String fluidName, String bucketName) {
		addFluid(fluid.get(), fluidName);
		Optional<Item> bucket = fluid.getBucket();

		bucket.ifPresent((item) -> {
			addItem(item, bucketName);
		});
	}

	default void addCreativeTab(CreativeModeTab tab, String name) {
		add(tab.getDisplayName().getString(), name);
	}

	default void addCreativeTab(DeferredHolder<CreativeModeTab, CreativeModeTab> tab, String name) {
		add(tab.get().getDisplayName().getString(), name);
	}

	default void addMultiblock(MultiblockEntry multiblock, String name) {
		// 获取 namespace:multiblock 后将 ":" 替换成 "." 从而实现 type.namespace.multiblock
		String key = multiblock.getId().toString().replace(':', '.');

		addBlock(multiblock.getController(), name);
		add("machine.%s".formatted(key), name);
		add("recipe_pool.%s".formatted(key), name);
	}
}