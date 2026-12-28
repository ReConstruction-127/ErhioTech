package cn.erhio.unlit_stellaris.common.block.drying_rack.capability;

import cn.erhio.unlit_stellaris.common.block.drying_rack.DryingRackBlockEntity;
import lombok.AllArgsConstructor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 供自动化设备访问晾晒架槽位的物品处理器
 */
@AllArgsConstructor
public class DryingRackItemHandler implements IItemHandler {
	private final DryingRackBlockEntity entity;

	/**
	 * 获取当前层数开放的槽位数量
	 *
	 * @return 可访问的槽位总数
	 */
	@Override
	public int getSlots() {
		return entity.slotCount();
	}

	/**
	 * 读取指定槽位的物品
	 *
	 * @param slot 槽位下标
	 * @return 槽内物品, 槽位无效时返回空堆叠
	 */
	@Override
	public ItemStack getStackInSlot(int slot) {
		if (slot < 0 || slot >= getSlots()) {
			return ItemStack.EMPTY;
		}
		return entity.getStack(slot);
	}

	/**
	 * 向空槽放入一件匹配晾晒配方的物品
	 *
	 * @param slot     槽位下标
	 * @param stack    待放入的物品堆叠
	 * @param simulate 为 true 时仅试算放入结果
	 * @return 未放入的物品堆叠
	 */
	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (stack.isEmpty() || !entity.valid(slot, stack)) {
			return stack;
		}

		if (!simulate) {
			entity.insert(slot, stack);
		}
		return stack.copyWithCount(stack.getCount() - 1);
	}

	/**
	 * 从指定槽位取出已经晾晒完成的物品
	 *
	 * @param slot     槽位下标
	 * @param amount   请求取出的数量
	 * @param simulate 为 true 时仅返回可取物品的副本
	 * @return 取出的物品, 无法取出时返回空堆叠
	 */
	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (amount <= 0 || slot < 0 || slot >= getSlots() || !entity.isFinished(slot)) {
			return ItemStack.EMPTY;
		}

		if (simulate) {
			return entity.getStack(slot).copy();
		}
		return entity.take(slot);
	}

	/**
	 * 获取单个槽位的物品容量
	 *
	 * @param slot 槽位下标
	 * @return 每槽上限为 1 件
	 */
	@Override
	public int getSlotLimit(int slot) {
		return 1;
	}

	/**
	 * 检查槽位是否开放且为空, 并查找晾晒配方
	 *
	 * @param slot  槽位下标
	 * @param stack 待放入的物品堆叠
	 * @return 可以放入该物品时返回 {@code true}
	 */
	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return entity.valid(slot, stack);
	}
}