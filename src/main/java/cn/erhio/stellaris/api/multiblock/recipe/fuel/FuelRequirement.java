package cn.erhio.stellaris.api.multiblock.recipe.fuel;

import cn.erhio.stellaris.api.StApis;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.howxu.mmcr.api.capability.status.BuiltinFailureReasons;
import cn.howxu.mmcr.api.capability.status.FailureReason;
import cn.howxu.mmcr.api.recipe.RecipeSyncCodec;
import cn.howxu.mmcr.api.recipe.modifier.RecipeModifier;
import cn.howxu.mmcr.api.recipe.requirement.MachineRequirement;
import cn.howxu.mmcr.api.recipe.requirement.RequirementType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;

@EqualsAndHashCode
public class FuelRequirement implements MachineRequirement {
	public static final ResourceLocation ID = StApis.loadResource("fuel");
	public static final FailureReason MISSING = new FailureReason(StApis.loadResource("missing_fuel"),
			StTranKeys.FAILURE_MISSING_FUEL, BuiltinFailureReasons.MISSING_ENERGY.priority());
	private static final MapCodec<FuelRequirement> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
		return instance.group(
				ResourceLocation.CODEC.fieldOf("type").forGetter(FuelRequirement::typeId),
				Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("burn_time_per_tick", 1).forGetter(FuelRequirement::getRate)
		).apply(instance, FuelRequirement::new);
	});
	public static final RequirementType<FuelRequirement> TYPE = new RequirementType.Definition<>(
			ID, CODEC, new FuelRequirementHandler(), RecipeSyncCodec.json(CODEC.codec()));

	@Getter
	private final int rate;

	public FuelRequirement(int rate) {
		if (rate < 1) {
			throw new IllegalArgumentException("Fuel rate must be positive");
		}
		this.rate = rate;
	}

	private FuelRequirement(ResourceLocation type, int rate) {
		this(rate);
		if (!ID.equals(type)) {
			throw new IllegalArgumentException("Unexpected fuel type " + type);
		}
	}

	private ResourceLocation typeId() {
		return ID;
	}

	@Override
	public RequirementType<FuelRequirement> type() {
		return TYPE;
	}

	@Override
	public RecipeModifier.IOType io() {
		return RecipeModifier.IOType.INPUT;
	}

	// 燃料由独立端口预检，不作为物品原料匹配
	@Override
	public boolean participatesInSearch() {
		return false;
	}

	@Override
	public boolean displaysIngredientSlot() {
		return false;
	}

	@Override
	public FailureReason shortageReason() {
		return MISSING;
	}
}