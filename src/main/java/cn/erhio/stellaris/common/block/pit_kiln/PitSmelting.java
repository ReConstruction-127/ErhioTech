package cn.erhio.stellaris.common.block.pit_kiln;

import cn.erhio.stellaris.common.recipe.pit_kiln.PitSmeltingRecipe;
import cn.erhio.stellaris.common.register.StMaterials;
import cn.erhio.stellaris.event.FlintsMakeFire;
import cn.erhio.stellaris.event.StoneAgeEvent;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

@Getter
public class PitSmelting {
	private final List<ItemStack> contents = new ArrayList<>();
	private int bedding;
	private int fuel;
	private int fuelSize;
	private boolean crucible;
	private Direction pipe;
	private int burn;
	private int heat = 400;
	private int target;
	private int time;
	private int progress;
	private int freezing;
	private int volume;
	private String metal = "";
	private int air;
	private int cooldown;
	private static final VoxelShape[] BEDS = {
			Shapes.box(0, 0, 0, 1, 4.0 / 16.0, 1),
			Shapes.box(0, 0, 0, 1, 7.0 / 16.0, 1),
			Shapes.box(0, 0, 0, 1, 10.0 / 16.0, 1),
			Shapes.box(0, 0, 0, 1, 14.0 / 16.0, 1)
	};
	private static final VoxelShape POT = Shapes.box(0.125, 0.25, 0.125, 0.875, 1, 0.875);

	// 首件木炭决定开坑方式
	static boolean canStart(Level level, ItemStack held) {
		for (PitSmeltingRecipe recipe : PitSmeltingRecipe.all(level)) {
			if (recipe.getCharcoal().test(held)) {
				return true;
			}
		}
		return false;
	}

	public boolean isEmpty() {
		return contents.isEmpty();
	}

	public boolean isHot() {
		return burn > 0 || heat > 400;
	}

	public int temperature() {
		return heat / 20;
	}

	public boolean done() {
		return time > 0 && progress >= time;
	}

	public boolean molten() {
		return done() && temperature() >= freezing;
	}

	public FluidStack liquid() {
		if (!done()) {
			return FluidStack.EMPTY;
		}
		return new FluidStack(switch (metal) {
			case "tin" -> StMaterials.TIN.getMolten();
			case "bronze" -> StMaterials.BRONZE.getMolten();
			default -> StMaterials.COPPER.getMolten();
		}, volume);
	}

	public List<ItemStack> ores() {
		if (!crucible || done()) {
			return List.of();
		}
		return contents.subList(bedding + 1, contents.size() - fuel - (pipe == null ? 0 : 1));
	}

	// 检查已装入的所有材料, 混装时不允许退回单矿配方
	private boolean matches(PitSmeltingRecipe recipe, ItemStack extra, boolean exact) {
		if (bedding > recipe.getBedding() || fuel > recipe.getFuel()) {
			return false;
		}
		for (int i = 0; i < bedding; i++) {
			if (!recipe.getCharcoal().test(contents.get(i))) {
				return false;
			}
		}
		if (crucible && (bedding != recipe.getBedding() || !recipe.getCrucible().test(contents.get(bedding)))) {
			return false;
		}
		int end = contents.size() - (pipe == null ? 0 : 1);
		for (int i = end - fuel; i < end; i++) {
			if (!recipe.getCharcoal().test(contents.get(i))) {
				return false;
			}
		}
		if (pipe != null && !recipe.getTuyere().test(contents.getLast())) {
			return false;
		}
		int primary = 0;
		int secondary = 0;
		List<ItemStack> ores = ores();
		for (int i = 0; i < ores.size() + (extra.isEmpty() ? 0 : 1); i++) {
			ItemStack stack = i == ores.size() ? extra : ores.get(i);
			if (recipe.getPrimary().test(stack)) {
				primary++;
			} else if (recipe.getSecondary().test(stack)) {
				secondary++;
			} else {
				return false;
			}
		}
		if (exact) {
			return primary == recipe.getPrimaryCount() && secondary == recipe.getSecondaryCount();
		}
		return primary <= recipe.getPrimaryCount() && secondary <= recipe.getSecondaryCount();
	}

	// 只接受仍能组成一条配方的装填顺序
	private boolean insert(PitSmeltingRecipe recipe, ItemStack held, Direction side) {
		if (pipe != null || !matches(recipe, ItemStack.EMPTY, false)) {
			return false;
		}
		if (!crucible) {
			if (bedding < recipe.getBedding() && recipe.getCharcoal().test(held)) {
				bedding++;
			} else if (bedding == recipe.getBedding() && recipe.getCrucible().test(held)) {
				crucible = true;
			} else {
				return false;
			}
		} else if (fuel == 0 && matches(recipe, held, false)) {
			contents.add(held.copyWithCount(1));
			return true;
		} else if (!matches(recipe, ItemStack.EMPTY, true)) {
			return false;
		} else if (fuel < recipe.getFuel() && recipe.getCharcoal().test(held)) {
			fuel++;
			fuelSize = recipe.getFuel();
		} else if (fuel == recipe.getFuel() && recipe.getTuyere().test(held)) {
			pipe = side;
		} else {
			return false;
		}
		contents.add(held.copyWithCount(1));
		return true;
	}

	private void undo(Player player) {
		if (pipe != null) {
			pipe = null;
		} else if (fuel > 0) {
			fuel--;
		} else if (!crucible) {
			bedding--;
		} else if (ores().isEmpty()) {
			crucible = false;
		}
		StoneAgeEvent.give(player, contents.removeLast());
	}

	// 按点击位置选择最靠近的一面坑壁
	private Direction side(Vec3 hit) {
		if (Math.abs(hit.x) > Math.abs(hit.z)) {
			return hit.x > 0 ? Direction.EAST : Direction.WEST;
		}
		return hit.z > 0 ? Direction.SOUTH : Direction.NORTH;
	}

	void use(PitKilnBlockEntity kiln, Player player, InteractionHand hand, Vec3 hit) {
		ItemStack held = player.getItemInHand(hand);
		Vec3 local = hit.subtract(Vec3.atCenterOf(kiln.getBlockPos()));
		if (time > 0) {
			if (burn > 0 && !done() && held.isEmpty() && hand == InteractionHand.MAIN_HAND
					&& !player.isShiftKeyDown() && pipe != null && side(local) == pipe
					&& Math.max(Math.abs(local.x), Math.abs(local.z)) >= 0.375
					&& Math.min(Math.abs(local.x), Math.abs(local.z)) <= 0.125) {
				if (cooldown == 0) {
					player.causeFoodExhaustion(0.08F);
					cooldown = 20;
					kiln.sound(SoundEvents.FIRE_AMBIENT);
				}
				air = 6;
			}
			return;
		}
		if (held.isEmpty()) {
			if (player.isShiftKeyDown() && !isEmpty()) {
				undo(player);
			}
			return;
		}
		for (PitSmeltingRecipe recipe : PitSmeltingRecipe.all(player.level())) {
			if (pipe != null && fuel == recipe.getFuel() && recipe.getIgniter().test(held)
					&& matches(recipe, ItemStack.EMPTY, true)) {
				if (FlintsMakeFire.hasFlints(player)) {
					if (hand != InteractionHand.MAIN_HAND || !FlintsMakeFire.strike(player)) {
						return;
					}
				} else if (held.isDamageableItem()) {
					held.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
				} else {
					return;
				}
				burn = recipe.getBurnTime();
				time = recipe.getTime();
				target = recipe.getTemperature();
				freezing = recipe.getFreezingPoint();
				metal = recipe.getMetal();
				volume = recipe.getAmount();
				kiln.sound(SoundEvents.FLINTANDSTEEL_USE);
				return;
			}
			if (player.isShiftKeyDown() && insert(recipe, held, side(local))) {
				held.consume(1, player);
				kiln.sound(SoundEvents.STONE_PLACE);
				return;
			}
		}
	}

	// 以二十分之一摄氏度计温, 避免逐刻取整误差
	boolean tick() {
		if (!isHot()) {
			return false;
		}
		if (cooldown > 0) {
			cooldown--;
		}
		boolean wasMolten = molten();
		int previousStage = modelStage();
		if (burn == 0) {
			heat = Math.max(400, heat - 10);
			return heat % 200 < 10 || wasMolten != molten();
		}
		burn--;
		if (air > 0) {
			air--;
			heat = Math.min(1150 * 20, heat + 50);
		} else if (heat > 850 * 20) {
			heat = Math.max(850 * 20, heat - 10);
		} else {
			heat = Math.min(850 * 20, heat + 25);
		}
		if (!done() && temperature() >= target && ++progress == time) {
			contents.subList(bedding + 1, contents.size() - fuel - 1).clear();
			air = 0;
			return true;
		}
		return burn % 20 == 0 || wasMolten != molten() || previousStage != modelStage();
	}

	void drop(Level level, BlockPos pos) {
		for (int i = 0; i < contents.size(); i++) {
			if (time == 0 || i >= bedding && (i < contents.size() - fuel - 1 || i == contents.size() - 1)) {
				Block.popResource(level, pos, contents.get(i));
			}
		}
		contents.clear();
	}

	// 铺底、三层填炭和高温炭层共五个阶段
	int modelStage() {
		if (burn > 0 && temperature() >= 850) {
			return 5;
		}
		if (fuel == 0) {
			return 1;
		}
		return 1 + Math.clamp(Math.ceilDiv(fuel * 3, Math.max(1, fuelSize)), 1, 3);
	}

	static VoxelShape bedShape(int stage) {
		return BEDS[Math.min(stage, BEDS.length) - 1];
	}

	VoxelShape shape() {
		VoxelShape bed = bedShape(modelStage());
		if (!crucible) {
			return bed;
		}
		if (pipe == null) {
			return Shapes.or(bed, POT);
		}
		VoxelShape mouth = switch (pipe) {
			case NORTH -> Block.box(6, 14, 0, 10, 16, 2);
			case SOUTH -> Block.box(6, 14, 14, 10, 16, 16);
			case EAST -> Block.box(14, 14, 6, 16, 16, 10);
			default -> Block.box(0, 14, 6, 2, 16, 10);
		};
		return Shapes.or(bed, POT, mouth);
	}

	// 点火时冻结配方参数, 区块重载不重新结算
	CompoundTag save(HolderLookup.Provider provider) {
		CompoundTag tag = new CompoundTag();
		ListTag stacks = new ListTag();
		for (ItemStack stack : contents) {
			stacks.add(stack.save(provider));
		}
		tag.put("contents", stacks);
		tag.putInt("bedding", bedding);
		tag.putInt("fuel", fuel);
		tag.putInt("fuel_size", fuelSize);
		tag.putBoolean("crucible", crucible);
		if (pipe != null) {
			tag.putInt("pipe", pipe.get2DDataValue());
		}
		tag.putInt("burn", burn);
		tag.putInt("heat", heat);
		tag.putInt("target", target);
		tag.putInt("time", time);
		tag.putInt("progress", progress);
		tag.putInt("freezing", freezing);
		tag.putInt("volume", volume);
		tag.putString("metal", metal);
		return tag;
	}

	static PitSmelting load(CompoundTag tag, HolderLookup.Provider provider) {
		PitSmelting pit = new PitSmelting();
		for (Tag entry : tag.getList("contents", Tag.TAG_COMPOUND)) {
			pit.contents.add(ItemStack.parseOptional(provider, (CompoundTag) entry));
		}
		pit.bedding = tag.getInt("bedding");
		pit.fuel = tag.getInt("fuel");
		pit.fuelSize = tag.getInt("fuel_size");
		pit.crucible = tag.getBoolean("crucible");
		pit.pipe = tag.contains("pipe") ? Direction.from2DDataValue(tag.getInt("pipe")) : null;
		pit.burn = tag.getInt("burn");
		pit.heat = tag.getInt("heat");
		pit.target = tag.getInt("target");
		pit.time = tag.getInt("time");
		pit.progress = tag.getInt("progress");
		pit.freezing = tag.getInt("freezing");
		pit.volume = tag.getInt("volume");
		pit.metal = tag.getString("metal");
		return pit;
	}
}