package cn.erhio.stellaris.client.knapping;

import cn.erhio.stellaris.api.client.lang.StTranKeys;
import cn.erhio.stellaris.common.recipe.knapping.KnappingCatalyst;
import cn.erhio.stellaris.common.recipe.knapping.KnappingRecipe;
import cn.erhio.stellaris.network.KnappingPayload;
import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.rendering.GUIContext;
import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.BitSet;
import java.util.List;

/**
 * 石器打制界面, 负责选择图样并显示服务端确认的石坯进度
 */
public class KnappingScreen extends ModularUIScreen {
	private static final int WIDTH = 304;
	private static final int HEIGHT = 210;
	private static final int ROW = 22;
	private static final int VISIBLE = 6;
	private static final int BOARD_X = 10;
	private static final int BOARD_Y = 27;
	private static final int BOARD = 136;
	private static final int RIGHT_X = 151;
	private static final int RIGHT_WIDTH = 142;
	private static final int GOLD = 0xFFD5C8A9;
	private static final int INK = 0xFF292621;
	private static final int STONE_DARK = 0xFF252421;
	private static final int STONE_MID = 0xFF3A3833;
	private static final int WOOD = 0xFF3B2E25;
	private static final int WOOD_LIGHT = 0xFF79604A;
	private static final int PAPER = 0xFFAAA08D;

	private final int session;
	private final UIElement root;
	private final List<RecipeHolder<KnappingRecipe>> recipes;
	private RecipeHolder<KnappingRecipe> target;
	private UIElement panel;
	private KnappingGrid grid;
	private BitSet mask;
	private int mistakes;
	private int offset;
	private boolean waiting;
	private boolean finished;
	private String notice;

	/**
	 * 按会话编号打开打制界面或同步已有界面
	 *
	 * @param packet 服务端发来的打制数据包
	 */
	public static void receive(KnappingPayload packet) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return;
		}
		if (packet.getAction() == KnappingPayload.OPEN) {
			List<RecipeHolder<KnappingRecipe>> recipes = KnappingRecipe.collect(client.level, client.player.getMainHandItem());
			if (!recipes.isEmpty()) {
				client.setScreen(new KnappingScreen(new UIElement(), packet.getSession(), recipes));
			}
		} else if (client.screen instanceof KnappingScreen screen && screen.session == packet.getSession()) {
			screen.update(packet);
		}
	}

	/**
	 * 初始化打制会话的界面和默认图样
	 *
	 * @param root    随屏幕调整尺寸的根元素
	 * @param session 服务端分配的打制会话编号
	 * @param recipes 按主手工具筛选后的可选配方
	 */
	private KnappingScreen(UIElement root, int session, List<RecipeHolder<KnappingRecipe>> recipes) {
		super(ModularUI.of(UI.of(root, (size) -> {
			return size;
		})), text(StTranKeys.KNAPPING_TITLE));
		this.root = root;
		this.session = session;
		this.recipes = recipes;
		target = recipes.getFirst();
		mask = target.value().createMask();
	}

	/**
	 * 重建图样列表和打制网格, 保留当前石坯进度
	 */
	@Override
	public void init() {
		root.clearAllChildren();
		panel = new UIElement() {
			/**
			 * 按面板当前位置绘制背景与配方说明
			 *
			 * @param context LDLib2 界面绘制上下文
			 */
			@Override
			public void drawBackgroundTexture(GUIContext context) {
				drawPanel(context.graphics, (int) getPositionX(), (int) getPositionY());
			}
		};
		position(panel, (width - WIDTH) / 2, (height - HEIGHT) / 2, WIDTH, HEIGHT);
		root.addChild(panel);
		UIElement list = new UIElement();
		position(list, RIGHT_X, 31, RIGHT_WIDTH, VISIBLE * ROW);
		list.addEventListener(UIEvents.CLICK, (event) -> {
			int row = (int) Math.floor((event.y - list.getPositionY()) / ROW);
			int index = offset + row;
			if (event.button == 0 && row >= 0 && row < VISIBLE && index < recipes.size()) {
				select(recipes.get(index));
			}
		});
		panel.addEventListener(UIEvents.MOUSE_WHEEL, (event) -> {
			int left = (int) list.getPositionX();
			int top = (int) list.getPositionY();
			if (event.x >= left && event.x < left + RIGHT_WIDTH && event.y >= top && event.y < top + VISIBLE * ROW) {
				scroll(event.deltaY > 0 ? -1 : 1);
			}
		});
		panel.addChild(list);
		grid = createGrid();
		panel.addChild(grid);
		super.init();
	}

	/**
	 * 设置元素相对父容器的固定位置和尺寸
	 *
	 * @param element 要设置布局的界面元素
	 * @param x       元素左边位置
	 * @param y       元素顶部位置
	 * @param width   元素宽度
	 * @param height  元素高度
	 */
	private static void position(UIElement element, int x, int y, int width, int height) {
		element.layout((layout) -> {
			layout.positionType(TaffyPosition.ABSOLUTE);
			layout.left(x);
			layout.top(y);
			layout.width(width);
			layout.height(height);
		});
	}

	/**
	 * 在石坯区域内居中布置网格, 等待服务器确认后才允许下一次敲击
	 *
	 * @return 显示当前石坯状态的交互网格
	 */
	private KnappingGrid createGrid() {
		KnappingRecipe recipe = target.value();
		int span = Math.max(1, Math.max(recipe.getWidth(), recipe.getHeight()));
		int step = Math.clamp((BOARD - 3) / span, 1, 19);
		int x = BOARD_X + (BOARD - step * recipe.getWidth()) / 2;
		int y = BOARD_Y + (BOARD - step * recipe.getHeight()) / 2;
		KnappingGrid created = new KnappingGrid(recipe, step, x, y, (cell) -> {
			if (!waiting) {
				waiting = true;
				send(cell);
			}
		});
		created.update(recipe, mask);
		return created;
	}

	/**
	 * 切换图样后按新尺寸重建网格
	 */
	private void refreshGrid() {
		if (grid != null) {
			panel.removeChild(grid);
		}
		grid = createGrid();
		panel.addChild(grid);
	}

	/**
	 * 在尚未开工且没有待确认敲击时切换图样
	 *
	 * @param holder 玩家选中的配方条目
	 */
	private void select(RecipeHolder<KnappingRecipe> holder) {
		if (started() || waiting || holder == target) {
			return;
		}
		target = holder;
		mask = holder.value().createMask();
		refreshGrid();
		notice = null;
	}

	/**
	 * 更新图样列表的滚动偏移
	 *
	 * @param delta 滚动方向对应的行数
	 */
	private void scroll(int delta) {
		int max = Math.max(0, recipes.size() - VISIBLE);
		offset = Math.clamp(max, 0, offset + delta);
	}

	/**
	 * 绘制图样列表, 材料, 容错次数和待敲除格数
	 *
	 * @param graphics 界面绘制上下文
	 * @param x        面板左上角的横坐标
	 * @param y        面板左上角的纵坐标
	 */
	private void drawPanel(GuiGraphics graphics, int x, int y) {
		drawStonePanel(graphics, x, y);
		graphics.drawString(font, title, x + 14, y + 12, GOLD, false);
		KnappingRecipe recipe = target.value();
		graphics.drawString(font, text(StTranKeys.KNAPPING_LEFT, recipe.remaining(mask)), x + RIGHT_X, y + 12, GOLD, false);
		drawKnappingBoard(graphics, x, y);
		for (int row = 0; row < VISIBLE; row++) {
			int index = offset + row;
			if (index >= recipes.size()) {
				break;
			}
			ItemStack stack = recipes.get(index).value().getResult();
			int line = y + 31 + row * ROW;
			int color = recipes.get(index) == target ? 0xFF75634E : STONE_DARK;
			graphics.fill(x + RIGHT_X, line, x + RIGHT_X + RIGHT_WIDTH, line + ROW - 2, color);
			graphics.fill(x + RIGHT_X, line, x + RIGHT_X + 2, line + ROW - 2, recipes.get(index) == target ? GOLD : WOOD_LIGHT);
			graphics.fill(x + RIGHT_X + 2, line + ROW - 2, x + RIGHT_X + RIGHT_WIDTH, line + ROW - 1, 0xFF4D4941);
			graphics.renderItem(stack, x + RIGHT_X + 3, line + 2);
			graphics.drawString(font, font.substrByWidth(stack.getHoverName(), 111).getString(), x + RIGHT_X + 22, line + 6, PAPER, false);
		}
		drawMaterials(graphics, x, y, recipe);
		graphics.drawString(font, text(StTranKeys.KNAPPING_TOLERANCE, tolerance(recipe)), x + RIGHT_X, y + 162, 0xFFE4EBD9, false);
		graphics.drawString(font, text(StTranKeys.KNAPPING_HINT), x + 12, y + 178, 0xFFE4EBD9, false);
		String status = notice != null ? notice : started() ? StTranKeys.KNAPPING_EXIT : StTranKeys.KNAPPING_PREVIEW;
		graphics.drawString(font, text(status), x + 12, y + 191, notice == null ? GOLD : 0xFFFF9473, false);
	}

	/**
	 * 绘制石板底, 木框和装饰铆钉
	 *
	 * @param graphics 界面绘制上下文
	 * @param x        面板左上角横坐标
	 * @param y        面板左上角纵坐标
	 */
	private void drawStonePanel(GuiGraphics graphics, int x, int y) {
		graphics.fill(x, y, x + WIDTH, y + HEIGHT, WOOD);
		graphics.fill(x + 3, y + 3, x + WIDTH - 3, y + HEIGHT - 3, WOOD_LIGHT);
		graphics.fill(x + 6, y + 6, x + WIDTH - 6, y + HEIGHT - 6, STONE_DARK);
		graphics.fill(x + 8, y + 8, x + WIDTH - 8, y + HEIGHT - 8, STONE_MID);
		graphics.fill(x + 8, y + 25, x + WIDTH - 8, y + 26, 0xFF201F1C);
		graphics.fill(x + 150, y + 28, x + 151, y + HEIGHT - 12, 0xFF201F1C);
	}

	/**
	 * 绘制带木质边框的石坯工作面
	 *
	 * @param graphics 界面绘制上下文
	 * @param x        面板左上角横坐标
	 * @param y        面板左上角纵坐标
	 */
	private void drawKnappingBoard(GuiGraphics graphics, int x, int y) {
		int left = x + BOARD_X;
		int top = y + BOARD_Y;
		graphics.fill(left - 4, top - 4, left + BOARD + 4, top + BOARD + 4, WOOD);
		graphics.fill(left - 2, top - 2, left + BOARD + 2, top + BOARD + 2, 0xFF5E4A39);
		graphics.fill(left, top, left + BOARD, top + BOARD, 0xFF0B1719);
	}

	/**
	 * 为每组材料绘制一个代表物品和所需数量
	 *
	 * @param graphics 界面绘制上下文
	 * @param x        面板左上角的横坐标
	 * @param y        面板左上角的纵坐标
	 * @param recipe   当前打制配方
	 */
	private void drawMaterials(GuiGraphics graphics, int x, int y, KnappingRecipe recipe) {
		List<SizedIngredient> materials = recipe.getMaterials();
		for (int index = 0; index < materials.size(); index++) {
			int left = x + 12 + index * 44;
			if (left + 40 > x + 146) {
				break;
			}
			ItemStack[] items = materials.get(index).getItems();
			if (items.length == 0) {
				continue;
			}
			graphics.renderItem(items[0], left, y + 165);
			graphics.drawString(font, Component.literal("×" + materials.get(index).count()), left + 19, y + 169, GOLD, false);
		}
	}

	/**
	 * 根据主手工具和已误击次数计算剩余容错
	 *
	 * @param recipe 当前打制配方
	 * @return 剩余容错次数, 工具不匹配时为 0
	 */
	private int tolerance(KnappingRecipe recipe) {
		KnappingCatalyst catalyst = recipe.getCatalyst(minecraft.player.getMainHandItem());
		if (catalyst == null) {
			return 0;
		}
		return Math.max(0, catalyst.getTolerance() - mistakes);
	}

	/**
	 * 根据石坯缺格或误击记录判断是否已经开工
	 *
	 * @return 已敲除格子或已误击时返回 {@code true}
	 */
	private boolean started() {
		KnappingRecipe recipe = target.value();
		return mistakes > 0 || mask.cardinality() != recipe.getWidth() * recipe.getHeight();
	}

	/**
	 * 在界面的可选图样中查找服务端指定的配方
	 *
	 * @param name 配方 ID
	 * @return 匹配的配方条目, 未找到时为 null
	 */
	private RecipeHolder<KnappingRecipe> find(String name) {
		for (RecipeHolder<KnappingRecipe> holder : recipes) {
			if (holder.id().toString().equals(name)) {
				return holder;
			}
		}
		return null;
	}

	/**
	 * 同步服务端确认的石坯, 误击次数和会话状态
	 *
	 * @param packet 当前会话的服务端数据包
	 */
	private void update(KnappingPayload packet) {
		waiting = false;
		mask = packet.getMask();
		mistakes = packet.getMistakes();
		RecipeHolder<KnappingRecipe> locked = find(packet.getRecipe());
		if (locked != null && locked != target) {
			target = locked;
			refreshGrid();
		} else if (grid != null) {
			grid.update(target.value(), mask);
		}
		switch (packet.getAction()) {
			case KnappingPayload.SHORTAGE -> notice = StTranKeys.KNAPPING_SHORTAGE;
			case KnappingPayload.CRACK -> notice = StTranKeys.KNAPPING_CRACK;
			case KnappingPayload.DONE, KnappingPayload.BROKEN, KnappingPayload.CLOSE -> {
				finished = true;
				onClose();
				if (packet.getAction() == KnappingPayload.BROKEN) {
					minecraft.player.displayClientMessage(text(StTranKeys.KNAPPING_BROKEN), true);
				}
			}
			default -> notice = null;
		}
	}

	/**
	 * 将当前会话的敲击或关闭请求发给服务端
	 *
	 * @param action 敲击格子下标或会话控制值
	 */
	private void send(int action) {
		PacketDistributor.sendToServer(new KnappingPayload(session, action, target.id().toString(), mask, mistakes));
	}

	/**
	 * 界面退出时通知服务端关闭尚未结束的会话
	 */
	@Override
	public void removed() {
		if (!finished && minecraft.getConnection() != null) {
			send(KnappingPayload.CLOSE);
		}
		super.removed();
	}

	/**
	 * 创建打制界面与 JEI 共用的本地化文本
	 *
	 * @param key  完整的打制翻译键
	 * @param args 翻译文本的格式化参数
	 * @return 可翻译的文本组件
	 */
	public static Component text(String key, Object... args) {
		return Component.translatable(key, args);
	}
}