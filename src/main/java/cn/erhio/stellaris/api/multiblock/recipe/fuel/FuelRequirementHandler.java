package cn.erhio.stellaris.api.multiblock.recipe.fuel;

import cn.howxu.mmcr.api.capability.MachineCapability;
import cn.howxu.mmcr.api.capability.plan.CapabilityResult;
import cn.howxu.mmcr.api.capability.plan.PlanningContext;
import cn.howxu.mmcr.api.capability.plan.PlanningReservations;
import cn.howxu.mmcr.api.capability.plan.RequirementPlan;
import cn.howxu.mmcr.api.recipe.requirement.RequirementExecutionPolicy;
import cn.howxu.mmcr.api.recipe.requirement.RequirementHandler;
import cn.howxu.mmcr.api.recipe.requirement.RequirementHandlerSupport;

import java.util.List;
import java.util.Set;

public class FuelRequirementHandler implements RequirementHandler<FuelRequirement> {
	// 启动仅预检，运行时由 MMCR 逐刻提交
	@Override
	public RequirementExecutionPolicy execution(FuelRequirement requirement) {
		return RequirementExecutionPolicy.PREFLIGHT_INPUT;
	}

	@Override
	public CapabilityResult checkStart(FuelRequirement requirement, List<MachineCapability> ports, PlanningContext context) {
		RequirementPlan.OperationPlan check = planFixed(requirement, ports, context);
		if (check.failure() != null) {
			return CapabilityResult.failure(check.failure());
		}
		return CapabilityResult.successful();
	}

	@Override
	public RequirementPlan plan(FuelRequirement requirement, List<MachineCapability> ports, PlanningContext context) {
		long maximum = 0L;
		for (MachineCapability port : ports) {
			if (port instanceof FuelCapability fuel) {
				long available = context.reservations().nativeAmount(fuel, 0, fuel.available());
				maximum = Math.max(maximum, available / requirement.getRate());
			}
		}
		if (maximum == 0L) {
			return RequirementHandlerSupport.blockedPlan(requirement, context, FuelRequirement.MISSING);
		}
		return RequirementHandlerSupport.deferredPlan(context, Math.min(maximum, context.requestedParallelism()), (parallelism, reservations) -> {
			return allocate(requirement, ports, context, parallelism, reservations);
		});
	}

	@Override
	public RequirementPlan.OperationPlan planFixed(FuelRequirement requirement, List<MachineCapability> ports, PlanningContext context) {
		return allocate(requirement, ports, context, context.requestedParallelism(), context.reservations());
	}

	// 同一刻的燃料由同一个端口提供，模拟阶段只预留
	private RequirementPlan.OperationPlan allocate(FuelRequirement requirement, List<MachineCapability> ports, PlanningContext context,
			long parallelism, PlanningReservations reservations) {
		long amount = RequirementHandlerSupport.scaled(requirement.getRate(), parallelism);
		for (MachineCapability port : ports) {
			if (port instanceof FuelCapability fuel && reservations.reserveNativeExtract(fuel, 0, FuelRequirement.ID, FuelRequirement.ID, fuel.available(), amount)) {
				return new RequirementPlan.OperationPlan(List.of(() -> {
					if (fuel.consume(amount)) {
						return CapabilityResult.successful();
					}
					return CapabilityResult.failure(RequirementHandlerSupport.blocked(requirement, context, FuelRequirement.MISSING));
				}), null);
			}
		}
		return new RequirementPlan.OperationPlan(List.of(), RequirementHandlerSupport.blocked(requirement, context, FuelRequirement.MISSING));
	}

	@Override
	public List<ResourceWakeup> resourceWakeups(FuelRequirement requirement) {
		return List.of(new ResourceWakeup(Set.of(FuelRequirement.MISSING.id()), WakeupReason.INPUT_AVAILABLE, (resource) -> {
			return true;
		}));
	}
}