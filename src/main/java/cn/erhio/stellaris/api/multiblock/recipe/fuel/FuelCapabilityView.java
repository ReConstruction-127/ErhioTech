package cn.erhio.stellaris.api.multiblock.recipe.fuel;

import cn.howxu.mmcr.api.capability.CapabilityDirections;
import cn.howxu.mmcr.api.capability.CapabilityType;
import cn.howxu.mmcr.api.capability.CapabilityView;
import cn.howxu.mmcr.api.capability.facet.CapabilityFacet;

import java.util.Set;

public class FuelCapabilityView implements CapabilityView {
	@Override
	public CapabilityType type() {
		return FuelCapability.TYPE;
	}

	@Override
	public CapabilityDirections directions() {
		return CapabilityDirections.input();
	}

	@Override
	public Set<Class<? extends CapabilityFacet>> facets() {
		return FuelCapability.FACETS;
	}
}