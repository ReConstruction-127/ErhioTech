package cn.erhio.stellaris.api.multiblock.recipe.fuel;

import cn.howxu.mmcr.api.capability.CapabilityDirections;
import cn.howxu.mmcr.api.capability.CapabilityRequest;
import cn.howxu.mmcr.api.capability.CapabilityType;
import cn.howxu.mmcr.api.capability.CapabilityView;
import cn.howxu.mmcr.api.capability.MachineCapability;
import cn.howxu.mmcr.api.capability.facet.CapabilityFacet;
import cn.howxu.mmcr.api.capability.facet.OperationFacet;
import cn.howxu.mmcr.api.capability.facet.PersistenceFacet;
import cn.howxu.mmcr.api.capability.plan.CapabilityOperation;
import cn.howxu.mmcr.api.capability.plan.CapabilityRequests;
import cn.howxu.mmcr.api.capability.plan.CapabilityResult;
import cn.howxu.mmcr.api.capability.status.BuiltinFailureReasons;
import cn.howxu.mmcr.api.capability.status.ExecutionStatus;
import cn.howxu.mmcr.api.capability.status.FailureOccurrence;
import cn.howxu.mmcr.api.capability.status.FailurePhase;
import cn.howxu.mmcr.api.capability.status.FailureReason;
import cn.howxu.mmcr.internal.storage.LongItemStorage;
import cn.howxu.mmcr.util.IOType;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
public class FuelCapability implements MachineCapability, OperationFacet, PersistenceFacet {
	public static final CapabilityType TYPE = new CapabilityType(FuelRequirement.ID);
	public static final Set<Class<? extends CapabilityFacet>> FACETS = Set.of(OperationFacet.class, PersistenceFacet.class);
	private static final CapabilityView VIEW = new FuelCapabilityView();

	private final LongItemStorage storage;
	private final Runnable markChanged;
	private long remaining;

	// 按熔炉规则读取物品和 NeoForge 事件提供的燃烧时间
	public static int burnTime(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		return Math.max(0, stack.getBurnTime(RecipeType.SMELTING));
	}

	public long available() {
		return remaining + storage.amount(0) * burnTime(storage.resource(0));
	}

	// 先验证整次扣款，余量不足时才点燃下一件
	public boolean consume(long ticks) {
		if (ticks <= 0L) {
			return false;
		}
		if (remaining < ticks) {
			ItemStack fuel = storage.resource(0);
			int time = burnTime(fuel);
			if (time <= 0 || ticks - remaining > time * storage.amount(0)) {
				return false;
			}
			long count = Math.ceilDiv(ticks - remaining, time);
			ItemStack container = fuel.hasCraftingRemainingItem() ? fuel.getCraftingRemainingItem() : ItemStack.EMPTY;
			if (!container.isEmpty() && storage.amount(0) != 1L) {
				return false;
			}
			remaining += count * time;
			if (container.isEmpty()) {
				storage.forceExtract(0, count, false);
			} else {
				storage.setStackInSlot(0, container);
			}
		}
		remaining -= ticks;
		markChanged.run();
		return true;
	}

	@Override
	public CapabilityType type() {
		return TYPE;
	}

	@Override
	public CapabilityDirections directions() {
		return VIEW.directions();
	}

	@Override
	public CapabilityView view() {
		return VIEW;
	}

	@Override
	public CapabilityOperation prepare(CapabilityRequest request) {
		return prepareOperation(request);
	}

	@Override
	public CapabilityOperation prepareOperation(CapabilityRequest request) {
		return () -> {
			if (!(request instanceof CapabilityRequests.ValueRequest value) || !TYPE.equals(value.type()) || value.ioType() != IOType.INPUT || value.insert()) {
				return failure(BuiltinFailureReasons.UNSUPPORTED_REQUEST);
			}
			if (!consume(value.amount())) {
				return failure(FuelRequirement.MISSING);
			}
			return CapabilityResult.successful();
		};
	}

	private CapabilityResult failure(FailureReason reason) {
		FailureOccurrence occurrence = FailureOccurrence.at(reason, FuelRequirement.ID, FailurePhase.CAPABILITY_COMMIT, null, null, Map.of());
		return CapabilityResult.failure(ExecutionStatus.blocked(FuelRequirement.ID, FuelRequirement.ID, occurrence));
	}

	@Override
	public String stateKey() {
		return "fuel";
	}

	@Override
	public void save(CompoundTag tag, HolderLookup.Provider provider) {
		tag.putLong("remaining_time", remaining);
		ItemStack stack = storage.getStackInSlot(0);
		if (!stack.isEmpty()) {
			tag.put("item", stack.save(provider));
		}
	}

	@Override
	public void load(CompoundTag tag, HolderLookup.Provider provider) {
		remaining = Math.clamp(tag.getLong("remaining_time"), 0L, Integer.MAX_VALUE);
		storage.setStackInSlot(0, ItemStack.parseOptional(provider, tag.getCompound("item")));
	}
}