package cn.erhio.stellaris.common.register.multiblock;

import cn.erhio.stellaris.api.multiblock.recipe.fuel.FuelRequirement;
import cn.howxu.mmcr.api.capability.status.FailureReasonRegistry;
import cn.howxu.mmcr.api.recipe.requirement.RequirementHandlerRegistry;
import cn.howxu.mmcr.internal.api.PublicApiBootstrap;

public class StRequirements {
	public static void init() {
		PublicApiBootstrap.begin();
		StPorts.registerFuelCapability();
		FailureReasonRegistry.register(FuelRequirement.MISSING);
		RequirementHandlerRegistry.register(FuelRequirement.TYPE);
	}
}