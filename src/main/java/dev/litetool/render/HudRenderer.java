package dev.litetool.render;

import dev.litetool.config.Configs;
import dev.litetool.util.ToolItemHelper;
import dev.litetool.util.ToolItemHelper.ToolEntry;
import fi.dy.masa.malilib.interfaces.IRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Hand;

import java.util.List;

/**
 * 游戏内视觉提示：
 * 1) 左上角常驻面板，列出当前激活预设里的工具物品 / 标签；手里拿着的那一项高亮；
 * 2) 手持工具物品时，给快捷栏当前槽位描一圈彩色边框。
 *
 * 只接管 HUD 渲染，不改变投影的判定逻辑。
 */
public class HudRenderer implements IRenderer
{
    private static final int COLOR_FRAME = 0xFF00E5FF;
    private static final int COLOR_BG_HELD = 0x6600E5FF;
    private static final int COLOR_TEXT_HELD = 0xFF55FF55;
    private static final int COLOR_TEXT_DIM = 0xFFAAAAAA;

    @Override
    public void onRenderGameOverlayPost(DrawContext context)
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || !Configs.ENABLED.getBooleanValue())
        {
            return;
        }

        List<ToolEntry> entries = ToolItemHelper.getConfiguredEntries();

        if (entries.isEmpty())
        {
            return;
        }

        ItemStack mainHand = mc.player.getMainHandStack();
        ItemStack offHand = mc.player.getStackInHand(Hand.OFF_HAND);

        if (Configs.SHOW_HUD_STATUS.getBooleanValue())
        {
            this.renderStatusPanel(context, entries, mainHand, offHand);
        }

        if (Configs.HIGHLIGHT_HELD_TOOL.getBooleanValue())
        {
            this.renderHotbarHighlight(context, mainHand);
        }
    }

    /** 左上角工具条目面板：物品画图标，标签画文字；手持的一项高亮。 */
    private void renderStatusPanel(DrawContext context, List<ToolEntry> entries, ItemStack mainHand, ItemStack offHand)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer textRenderer = mc.textRenderer;

        int x = 4;
        int y = 4;
        int rowHeight = 18;

        for (ToolEntry entry : entries)
        {
            boolean held = ToolItemHelper.entryMatches(entry, mainHand)
                    || ToolItemHelper.entryMatches(entry, offHand);
            String label;

            if (entry.isTag())
            {
                label = "#" + entry.tag().id().toString();
            }
            else
            {
                label = Registries.ITEM.getId(entry.item()).toString();
            }

            if (held)
            {
                context.fill(x, y, x + 16, y + 16, COLOR_BG_HELD);
            }

            if (!entry.isTag())
            {
                context.drawItem(new ItemStack(entry.item()), x, y);
            }

            int color = held ? COLOR_TEXT_HELD : COLOR_TEXT_DIM;
            context.drawTextWithShadow(textRenderer, label, x + 20, y + 4, color);

            y += rowHeight;
        }
    }

    /** 手持工具物品时，给快捷栏当前选中槽位描边。 */
    private void renderHotbarHighlight(DrawContext context, ItemStack mainHand)
    {
        if (!ToolItemHelper.matches(mainHand))
        {
            return;
        }

        int slot = findHotbarSlot();

        if (slot < 0)
        {
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        int centerX = context.getScaledWindowWidth() / 2;
        int hotbarTop = context.getScaledWindowHeight() - 22;

        int x0 = centerX - 91 + slot * 20;
        int y0 = hotbarTop;
        int x1 = x0 + 20;
        int y1 = y0 + 20;

        // 上、下边框
        context.fill(x0, y0, x1, y0 + 1, COLOR_FRAME);
        context.fill(x0, y1 - 1, x1, y1, COLOR_FRAME);
        // 左、右边框
        context.fill(x0, y0, x0 + 1, y1, COLOR_FRAME);
        context.fill(x1 - 1, y0, x1, y1, COLOR_FRAME);
    }

    /**
     * 跨版本定位主手物品所在的快捷栏槽位（0~8）。
     *
     * 不读 selectedSlot 字段 / getSelectedSlot() 方法：这两者名字在 1.21.1~1.21.11 之间来回变，
     * 而且打包重映射后运行时的名字是 field_xxx / method_xxx，用字符串反射必然失效。
     * 改为在快捷栏 0~8 格里找与主手同一个 ItemStack 实例的那一格。
     *
     * @return 槽位下标；找不到返回 -1（调用方跳过描边）
     */
    private static int findHotbarSlot()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null)
        {
            return -1;
        }

        ItemStack mainHand = mc.player.getMainHandStack();

        if (mainHand.isEmpty())
        {
            return -1;
        }

        PlayerInventory inventory = mc.player.getInventory();

        for (int i = 0; i < 9; i++)
        {
            if (inventory.getStack(i) == mainHand)
            {
                return i;
            }
        }

        return -1;
    }
}
