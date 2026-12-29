package cn.erhio.stellaris.common.multiblock.port;

import cn.erhio.stellaris.api.multiblock.recipe.fuel.FuelCapability;
import cn.erhio.stellaris.common.register.multiblock.StPorts;
import cn.howxu.mmcr.api.capability.CapabilitySnapshot;
import cn.howxu.mmcr.internal.port.IOPortKind;
import cn.howxu.mmcr.internal.storage.LongItemStorage;
import cn.howxu.mmcr.internal.tile.ItemBusBlockEntity;
import cn.howxu.mmcr.util.IOType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class FuelInputPortBlockEntity extends ItemBusBlockEntity {
	private final LongItemStorage fuel = new LongItemStorage(1, 64L, this::fuelChanged) {
		@Override
		public boolean isItemValid(int slot, ItemStack stack) {
			return super.isItemValid(slot, stack) && FuelCapability.burnTime(stack) > 0;
		}

		// 带容器的燃料一次只放一件，原位退回容器
		@Override
		public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
			if (stack.isEmpty() || !stack.hasCraftingRemainingItem()) {
				return super.insertItem(slot, stack, simulate);
			}
			if (amount(slot) > 0L || !super.insertItem(slot, stack.copyWithCount(1), simulate).isEmpty()) {
				return stack;
			}
			return stack.copyWithCount(stack.getCount() - 1);
		}
	};

	private CapabilitySnapshot snapshot;

	public FuelInputPortBlockEntity(BlockPos pos, BlockState state) {
		super(typeForKind(StPorts.FUEL_INPUT_PORT.getKind()), pos, state, 1, 64L);
	}

	private void fuelChanged() {
		markAutoIOCacheDirty();
		notifyStorageChanged();
		notifyControllerOfInputChange();
	}

	@Override
	public IOType ioType() {
		return IOType.INPUT;
	}

	@Override
	public IOPortKind kind() {
		return StPorts.FUEL_INPUT_PORT.getKind();
	}

	@Override
	public LongItemStorage nativeItemHandler() {
		return fuel;
	}

	@Override
	public LongItemStorage itemHandler() {
		return fuel;
	}

	// 只向机器提供燃料能力，隔离普通配方输入
	@Override
	public CapabilitySnapshot capabilitySnapshot() {
		if (snapshot == null) {
			snapshot = new CapabilitySnapshot(List.of(createCapability(FuelCapability.TYPE)));
		}
		return snapshot;
	}

	@Override
	public void dropContents() {
		if (level != null && !level.isClientSide()) {
			while (fuel.amount(0) > 0L) {
				Block.popResource(level, worldPosition, fuel.extractItem(0, 64, false));
			}
		}
	}
}