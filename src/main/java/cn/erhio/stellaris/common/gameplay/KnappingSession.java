package cn.erhio.stellaris.common.gameplay;

import cn.erhio.stellaris.UnlitStellaris;
import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.recipe.knapping.KnappingCatalyst;
import cn.erhio.stellaris.common.recipe.knapping.KnappingRecipe;
import cn.erhio.stellaris.event.StoneAgeEvent;
import cn.erhio.stellaris.network.KnappingPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.BitSet;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 在服务端管理玩家的石器打制会话
 */
@EventBusSubscriber(modid = UnlitStellaris.MODID)
public class KnappingSession {
	private static final Map<ServerPlayer, KnappingSession> ACTIVE = new WeakHashMap();

	private final int id;
	private final BlockPos pos;
	private final ResourceKey<Level> dimension;
	private final Block support;
	private RecipeHolder<KnappingRecipe> holder;
	private KnappingCatalyst catalyst;
	private BitSet mask;
	private int mistakes;

	/**
	 * 记录会话编号和玩家选中的岩面
	 *
	 * @param player 正在打制的玩家
	 * @param pos    用于打制的岩面坐标
	 */
	private KnappingSession(ServerPlayer player, BlockPos pos) {
		id = player.getRandom().nextInt();
		this.pos = pos.immutable();
		dimension = player.level().dimension();
		support = player.level().getBlockState(pos).getBlock();
	}

	/**
	 * 开启新的打制预览, 等到首次有效敲击再扣除材料
	 *
	 * @param player 正在打制的玩家
	 * @param pos    用于打制的岩面坐标
	 */
	public static void open(ServerPlayer player, BlockPos pos) {
		if (!player.isCreative() && !canStart(player)) {
			player.displayClientMessage(Component.translatable(StTranKeys.KNAPPING_NO_MATERIAL), true);
			return;
		}
		KnappingSession session = new KnappingSession(player, pos);
		ACTIVE.put(player, session);
		session.send(player, KnappingPayload.OPEN);
	}

	/**
	 * 主手工具有任一配方备料充足时允许预览, 此处不扣料
	 */
	private static boolean canStart(ServerPlayer player) {
		for (RecipeHolder<KnappingRecipe> recipe : KnappingRecipe.collect(player.level(), player.getMainHandItem())) {
			if (pick(player, recipe.value()) != null) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 移除离线玩家的打制会话
	 *
	 * @param event 玩家退出服务器的事件
	 */
	@SubscribeEvent
	public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			ACTIVE.remove(player);
		}
	}

	/**
	 * 在玩家刻更新结束时关闭失效的打制会话
	 *
	 * @param event 玩家刻更新结束事件
	 */
	@SubscribeEvent
	public static void tick(PlayerTickEvent.Post event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			KnappingSession session = ACTIVE.get(player);
			if (session != null && !session.valid(player)) {
				session.finish(player, KnappingPayload.CLOSE);
			}
		}
	}

	/**
	 * 检查玩家状态, 维度, 交互距离和岩面是否符合要求
	 *
	 * @param player 正在打制的玩家
	 * @return 会话仍可继续时返回 {@code true}
	 */
	private boolean valid(ServerPlayer player) {
		return player.isAlive() && !player.isSpectator() && player.mayBuild()
				&& player.level().dimension() == dimension && player.canInteractWithBlock(pos, 0.0)
				&& player.level().getBlockState(pos).is(support);
	}

	/**
	 * 处理客户端的敲击或关闭请求, 已锁定后只处理同一配方
	 *
	 * @param player 正在打制的玩家
	 * @param id     客户端发来的会话编号
	 * @param action 敲击格子下标或关闭操作
	 * @param name   客户端选中的配方 ID
	 */
	public static void handle(ServerPlayer player, int id, int action, String name) {
		KnappingSession session = ACTIVE.get(player);
		if (session == null || session.id != id) {
			return;
		}
		if (action == KnappingPayload.CLOSE || !session.valid(player)) {
			session.finish(player, KnappingPayload.CLOSE);
			return;
		}
		if (session.holder != null) {
			if (session.holder.id().toString().equals(name)) {
				session.strike(player, session.holder, action);
			}
			return;
		}
		ResourceLocation key = ResourceLocation.tryParse(name);
		if (key == null) {
			return;
		}
		RecipeHolder<KnappingRecipe> target = KnappingRecipe.find(player.level(), key);
		if (target != null) {
			session.strike(player, target, action);
		}
	}

	/**
	 * 按配方顺序查找背包中数量足够的材料
	 *
	 * @param player 正在打制的玩家
	 * @param recipe 当前打制配方
	 * @return 第一个满足数量要求的材料, 无匹配时为 null
	 */
	private static SizedIngredient pick(ServerPlayer player, KnappingRecipe recipe) {
		for (SizedIngredient material : recipe.getMaterials()) {
			if (total(player, material) >= material.count()) {
				return material;
			}
		}
		return null;
	}

	/**
	 * 统计背包主物品栏内匹配材料的物品总数
	 *
	 * @param player   正在打制的玩家
	 * @param material 配方所需的材料及数量
	 * @return 匹配物品的总数
	 */
	private static int total(ServerPlayer player, SizedIngredient material) {
		int total = 0;
		for (ItemStack stack : player.getInventory().items) {
			if (material.ingredient().test(stack)) {
				total += stack.getCount();
			}
		}
		return total;
	}

	/**
	 * 从背包主物品栏扣除指定数量的材料
	 *
	 * @param player   正在打制的玩家
	 * @param material 配方所需的材料及数量
	 */
	private void consume(ServerPlayer player, SizedIngredient material) {
		int left = material.count();
		for (ItemStack stack : player.getInventory().items) {
			if (left == 0) {
				break;
			}
			if (material.ingredient().test(stack)) {
				int amount = Math.min(left, stack.getCount());
				stack.shrink(amount);
				left -= amount;
			}
		}
	}

	/**
	 * 校验主手工具并结算首击的材料和工具消耗
	 *
	 * @param player  正在打制的玩家
	 * @param recipe  当前打制配方
	 * @param matched 配方中匹配主手物品的催化剂
	 * @return 可以开始打制时返回 {@code true}, 创造模式免扣材料和工具
	 */
	private boolean pay(ServerPlayer player, KnappingRecipe recipe, KnappingCatalyst matched) {
		ItemStack tool = player.getMainHandItem();
		if (!matched.test(tool)) {
			return false;
		}
		if (player.isCreative()) {
			return true;
		}
		SizedIngredient material = pick(player, recipe);
		if (material == null) {
			return false;
		}
		consume(player, material);
		if (tool.isDamageableItem()) {
			tool.hurtAndBreak(matched.getCount(), player, EquipmentSlot.MAINHAND);
		} else {
			tool.shrink(matched.getCount());
		}
		player.getInventory().setChanged();
		return true;
	}

	/**
	 * 校验落点, 首击时锁定配方, 后续按落点结算误击或移除格子
	 *
	 * @param player 正在打制的玩家
	 * @param target 本次敲击针对的配方条目
	 * @param index  被敲击的格子下标
	 */
	private void strike(ServerPlayer player, RecipeHolder<KnappingRecipe> target, int index) {
		KnappingRecipe recipe = target.value();
		BitSet current = mask == null ? recipe.createMask() : mask;
		if (index < 0 || index >= recipe.getWidth() * recipe.getHeight() || !recipe.exposed(current, index)) {
			return;
		}
		if (holder == null) {
			KnappingCatalyst matched = recipe.getCatalyst(player.getMainHandItem());
			if (matched == null || !pay(player, recipe, matched)) {
				send(player, KnappingPayload.SHORTAGE);
				return;
			}
			holder = target;
			catalyst = matched;
			mask = recipe.createMask();
		}
		player.serverLevel().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, player.level().getBlockState(pos)),
				pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 4, 0.15, 0.02, 0.15, 0.04);
		if (recipe.getOutline().get(index)) {
			player.level().playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.7F, 0.8F);
			if (mistakes < catalyst.getTolerance()) {
				mistakes++;
				send(player, KnappingPayload.CRACK);
			} else {
				finish(player, KnappingPayload.BROKEN);
			}
			return;
		}
		mask.clear(index);
		player.level().playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.6F, 1.2F);
		if (recipe.remaining(mask) == 0) {
			finish(player, KnappingPayload.DONE);
			StoneAgeEvent.give(player, recipe.getResult().copy());
		} else {
			send(player, index);
		}
	}

	/**
	 * 移除当前会话并将结束状态发送给客户端
	 *
	 * @param player 正在打制的玩家
	 * @param action 关闭, 完成或破碎的状态值
	 */
	private void finish(ServerPlayer player, int action) {
		ACTIVE.remove(player);
		send(player, action);
	}

	/**
	 * 同步会话编号, 当前配方, 石坯和误击次数
	 *
	 * @param player 正在打制的玩家
	 * @param action 打制状态或要同步的敲击格子下标
	 */
	private void send(ServerPlayer player, int action) {
		String name = holder == null ? "" : holder.id().toString();
		BitSet state = mask == null ? new BitSet() : BitSet.valueOf(mask.toLongArray());

		PacketDistributor.sendToPlayer(player, new KnappingPayload(id, action, name, state, mistakes));
	}
}