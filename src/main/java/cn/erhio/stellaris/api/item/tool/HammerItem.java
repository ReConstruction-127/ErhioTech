package cn.erhio.stellaris.api.item.tool;

import cn.erhio.stellaris.UnlitStellaris;
import cn.erhio.stellaris.mixin.vanilla.client.LevelRendererAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class HammerItem extends PickaxeItem {
	private static final Map<Player, BlockHitResult> TARGETS = new WeakHashMap<>();
	private static final Map<Player, BlockHitResult> CLIENT_TARGETS = new WeakHashMap<>();
	private static final Set<ServerPlayer> MINING = new HashSet<>();

	public HammerItem(Tier tier, Properties properties) {
		super(tier, properties);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return super.getDestroySpeed(stack, state) * 0.5F;
	}

	// 创造模式无视工具类型与生存破坏限制
	private static boolean canMine(Player player, BlockPos pos) {
		Level level = player.level();
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.getBlock() instanceof LiquidBlock
				|| !level.getWorldBorder().isWithinBounds(pos) || !level.mayInteract(player, pos)) {
			return false;
		}
		if (player.isCreative()) {
			return true;
		}
		return state.is(BlockTags.MINEABLE_WITH_PICKAXE)
				&& player.getMainHandItem().isCorrectToolForDrops(state)
				&& state.getDestroySpeed(level, pos) >= 0.0F;
	}

	// 固定命中面的法轴，其余两轴各延伸一格
	private static Iterable<BlockPos> area(BlockPos center, Direction face) {
		Direction.Axis axis = face.getAxis();
		int x = axis == Direction.Axis.X ? 0 : 1;
		int y = axis == Direction.Axis.Y ? 0 : 1;
		int z = axis == Direction.Axis.Z ? 0 : 1;
		return BlockPos.betweenClosed(center.offset(-x, -y, -z), center.offset(x, y, z));
	}

	// 挖掘结束包不一定携带最初命中的面
	@SubscribeEvent
	public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
		Player player = event.getEntity();
		Map<Player, BlockHitResult> targets = player instanceof ServerPlayer ? TARGETS : CLIENT_TARGETS;
		if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) {
			targets.remove(player);
			if (player.getMainHandItem().getItem() instanceof HammerItem && event.getFace() != null) {
				BlockPos pos = event.getPos();
				targets.put(player, new BlockHitResult(pos.getCenter(), event.getFace(), pos, false));
			}
		} else if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.ABORT) {
			targets.remove(player);
		}
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
		if (entity instanceof ServerPlayer player) {
			if (MINING.contains(player)) {
				return true;
			}
			BlockHitResult target = TARGETS.remove(player);
			if (target != null && pos.equals(target.getBlockPos()) && canMine(player, pos)) {
				if (player.pick(player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult hit
						&& hit.getType() == HitResult.Type.BLOCK && pos.equals(hit.getBlockPos())) {
					target = hit;
				}
				mineNeighbors(player, stack, target);
			}
		}
		return super.mineBlock(stack, level, state, pos, entity);
	}

	// 创造模式跳过物品挖掘回调，等中心方块移除后再处理
	@SubscribeEvent
	public static void onCreativeBreak(BlockEvent.BreakEvent event) {
		if (!(event.getPlayer() instanceof ServerPlayer player) || !player.isCreative() || MINING.contains(player)) {
			return;
		}
		BlockHitResult target = TARGETS.remove(player);
		ItemStack stack = player.getMainHandItem();
		if (target == null || !event.getPos().equals(target.getBlockPos())
				|| !(stack.getItem() instanceof HammerItem) || !canMine(player, event.getPos())) {
			return;
		}
		ServerLevel level = player.serverLevel();
		level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
			if (!event.isCanceled() && player.level() == level && player.isCreative()
					&& level.getBlockState(event.getPos()) != event.getState()) {
				mineNeighbors(player, stack, target);
			}
		}));
	}

	// 保留逐格破坏事件和掉落，仅中心格结算耐久
	private static void mineNeighbors(ServerPlayer player, ItemStack stack, BlockHitResult target) {
		MINING.add(player);
		try {
			for (BlockPos pos : area(target.getBlockPos(), target.getDirection())) {
				if (player.getMainHandItem() != stack || stack.isEmpty()) {
					break;
				}
				if (!pos.equals(target.getBlockPos()) && canMine(player, pos)) {
					player.gameMode.destroyBlock(pos.immutable());
				}
			}
		} finally {
			MINING.remove(player);
		}
	}

	// 邻格复用中心格进度绘制同步裂痕
	@OnlyIn(Dist.CLIENT)
	@SubscribeEvent
	public static void onCrackRender(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || player.isSpectator() || !(player.getMainHandItem().getItem() instanceof HammerItem)) {
			return;
		}
		BlockHitResult target = CLIENT_TARGETS.get(player);
		if (target == null) {
			return;
		}
		BlockPos center = target.getBlockPos();
		BlockDestructionProgress progress = ((LevelRendererAccessor) minecraft.levelRenderer).stellaris$destroyingBlocks().get(player.getId());
		if (progress == null || !progress.getPos().equals(center)) {
			return;
		}
		int stage = progress.getProgress();
		if (stage < 0 || stage >= ModelBakery.DESTROY_TYPES.size() || !canMine(player, center)) {
			return;
		}
		Level level = player.level();
		Vec3 camera = event.getCamera().getPosition();
		PoseStack poseStack = event.getPoseStack();
		VertexConsumer crumbling = minecraft.renderBuffers().crumblingBufferSource().getBuffer(ModelBakery.DESTROY_TYPES.get(stage));
		for (BlockPos pos : area(center, target.getDirection())) {
			if (pos.equals(center) || !canMine(player, pos)) {
				continue;
			}
			BlockState state = level.getBlockState(pos);
			poseStack.pushPose();
			poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
			VertexConsumer decal = new SheetedDecalTextureGenerator(crumbling, poseStack.last(), 1.0F);
			minecraft.getBlockRenderer().renderBreakingTexture(state, pos, level, poseStack, decal, level.getModelData(pos));
			poseStack.popPose();
		}
	}

	@OnlyIn(Dist.CLIENT)
	@SubscribeEvent
	public static void onHighlight(RenderHighlightEvent.Block event) {
		BlockHitResult target = event.getTarget();
		BlockPos center = target.getBlockPos();
		Camera camera = event.getCamera();
		Entity entity = camera.getEntity();

		if (!(entity instanceof Player player) || player.isSpectator()
				|| !(player.getMainHandItem().getItem() instanceof HammerItem) || !canMine(player, center)) {
			return;
		}

		Vec3 position = camera.getPosition();
		VertexConsumer lines = event.getMultiBufferSource().getBuffer(RenderType.lines());
		CollisionContext context = CollisionContext.of(player);
		Level level = player.level();

		for (BlockPos pos : area(center, target.getDirection())) {
			if (!pos.equals(center) && canMine(player, pos)) {
				LevelRenderer.renderVoxelShape(
						event.getPoseStack(),
						lines,
						level.getBlockState(pos).getShape(level, pos, context),
						pos.getX() - position.x,
						pos.getY() - position.y,
						pos.getZ() - position.z,
						0.0F,
						0.0F,
						0.0F,
						0.4F,
						false
				);
			}
		}
	}
}