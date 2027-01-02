package cn.erhio.stellaris.common.register;

import cn.erhio.stellaris.UnlitStellaris;
import cn.erhio.stellaris.api.item.tool.capability.ThermalContainerFluidHandler;
import cn.erhio.stellaris.api.register.builder.port.PortEntry;
import cn.erhio.stellaris.common.multiblock.port.FuelInputPortBlockEntity;
import cn.erhio.stellaris.common.multiblock.port.StPortBlockEntity;
import cn.erhio.stellaris.common.register.item.StPotteryItems;
import cn.howxu.mmcr.registry.ModBlockEntities;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 方块物品处理能力的注册入口
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class StCapabilites {
	/**
	 * 为晾晒架, 石磨和模组机器端口注册物品处理能力
	 *
	 * @param event NeoForge 能力注册事件
	 */
	@SubscribeEvent
	public static void register(RegisterCapabilitiesEvent event) {
		addDryingRack(event);
		addStoneMill(event);
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, StBlockEntities.PIT_KILN.get(), (entity, direction) -> {
			return entity.getFluidHandler();
		});
		addWoodenTrough(event);
		addWoodenBarrel(event);
		addPorts(event);
		addThermalContainers(event);
		addBathBuckets(event);
	}

	/**
	 * NeoForge 默认只给原版 BucketItem 类绑定整桶装卸能力
	 */
	private static void addBathBuckets(RegisterCapabilitiesEvent event) {
		for (FluidEntry<?> bath : StFluids.BATHS) {
			event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> {
				return new FluidBucketWrapper(stack);
			}, bath.getSource().getBucket());
		}
	}

	/**
	 * 将温度受限的流体容器物品的流体处理器提供给自动化设备
	 *
	 * @param event NeoForge 能力注册事件
	 */
	private static void addThermalContainers(RegisterCapabilitiesEvent event) {
		event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> {
			return new ThermalContainerFluidHandler(stack);
		}, StPotteryItems.CERAMIC_POT.get(), StPotteryItems.GLAZED_POT.get());
	}

	/**
	 * 将晾晒架方块实体的物品处理器提供给自动化设备
	 *
	 * @param event NeoForge 能力注册事件
	 */
	private static void addDryingRack(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, StBlockEntities.DRYING_RACK.get(), (entity, direction) -> {
			return entity.getItemHandler();
		});
	}

	/**
	 * 将石磨方块实体的物品处理器提供给自动化设备
	 */
	private static void addStoneMill(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, StBlockEntities.STONE_MILL.get(), (entity, direction) -> {
			return entity;
		});
	}

	/**
	 * 将木槽方块实体的浴液处理器提供给自动化设备
	 *
	 * @param event NeoForge 能力注册事件
	 */
	private static void addWoodenTrough(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, StBlockEntities.WOODEN_TROUGH.get(), (entity, direction) -> {
			return entity.getFluidHandler();
		});
	}

	/**
     * 将木桶的浸泡液体能力交给自动化设备
     */
	private static void addWoodenBarrel(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, StBlockEntities.FERMENTATION_BARREL.get(), (entity, direction) -> {
			return entity.getFluidHandler();
		});
	}

	/**
	 * 按端口 ID 查找 MMCR 方块实体类型并暴露物品和流体处理器
	 *
	 * @param event NeoForge 能力注册事件
	 */
	private static void addPorts(RegisterCapabilitiesEvent event) {
		for (PortEntry entry : PortEntry.getAll()) {
			DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> holder = ModBlockEntities.BES.get(entry.getId());
			if (holder == null) {
				continue;
			}
			event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, holder.get(), (entity, direction) -> {
				if (entity instanceof FuelInputPortBlockEntity fuel) {
					return fuel.itemHandler();
				}
				if (entity instanceof StPortBlockEntity port) {
					return port.itemHandler();
				}
				return null;
			});
			event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, holder.get(), (entity, direction) -> {
				if (entity instanceof StPortBlockEntity port) {
					return port.nativeFluidHandler();
				}
				return null;
			});
		}
	}
}