package dev.litetool.util;

import dev.litetool.config.Configs;
import dev.litetool.config.MatchMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 判断“手里的物品算不算投影工具物品”。
 *
 * 返回 null 表示本模组不插手，交还给投影（Litematica）自己的判定逻辑。
 *
 * 配置条目支持两种写法（逗号 / 分号 / 空格分隔）：
 *   minecraft:stick        —— 指定物品
 *   #minecraft:axes        —— 指定物品标签，标签下任意物品都算工具
 */
public class ToolItemHelper
{
    /** 一条工具条目：要么是物品，要么是标签。 */
    public record ToolEntry(Item item, TagKey<Item> tag)
    {
        public static ToolEntry ofItem(Item item)
        {
            return new ToolEntry(item, null);
        }

        public static ToolEntry ofTag(TagKey<Item> tag)
        {
            return new ToolEntry(null, tag);
        }

        public boolean isTag()
        {
            return this.tag != null;
        }
    }

    private static String cachedListString;
    private static List<ToolEntry> cachedEntries = Collections.emptyList();

    /**
     * 解析当前激活预设里的条目。字符串没变时走缓存；写错或不存在的 ID / 标签被忽略。
     */
    public static List<ToolEntry> getConfiguredEntries()
    {
        String raw = Configs.getActivePreset().getStringValue().trim();

        if (raw.isEmpty())
        {
            return Collections.emptyList();
        }

        if (raw.equals(cachedListString))
        {
            return cachedEntries;
        }

        List<ToolEntry> entries = new ArrayList<>();

        for (String part : raw.split("[,;\\s]+"))
        {
            String token = part.trim();

            if (token.isEmpty())
            {
                continue;
            }

            if (token.startsWith("#"))
            {
                Identifier tagId = Identifier.tryParse(token.substring(1));

                if (tagId != null)
                {
                    entries.add(ToolEntry.ofTag(TagKey.of(RegistryKeys.ITEM, tagId)));
                }
            }
            else
            {
                Identifier identifier = Identifier.tryParse(token);

                if (identifier == null)
                {
                    continue;
                }

                Item found = Registries.ITEM.get(identifier);

                if (found != Items.AIR)
                {
                    entries.add(ToolEntry.ofItem(found));
                }
            }
        }

        cachedListString = raw;
        cachedEntries = Collections.unmodifiableList(entries);

        return cachedEntries;
    }

    /**
     * 按当前匹配模式判断手持栈是否命中任意一条配置条目。
     */
    public static boolean matches(ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return false;
        }

        for (ToolEntry entry : getConfiguredEntries())
        {
            if (entryMatches(entry, stack))
            {
                return true;
            }
        }

        return false;
    }

    /** 判断指定条目是否命中手持栈。 */
    public static boolean entryMatches(ToolEntry entry, ItemStack stack)
    {
        if (stack == null || stack.isEmpty())
        {
            return false;
        }

        MatchMode mode = (MatchMode) Configs.MATCH_MODE.getOptionListValue();

        if (entry.isTag())
        {
            if (!stack.isIn(entry.tag()))
            {
                return false;
            }

            if (mode == MatchMode.ITEM_ONLY)
            {
                return true;
            }

            ItemStack reference = new ItemStack(stack.getItem());
            return mode == MatchMode.COMPONENTS
                    ? ItemStack.areItemsAndComponentsEqual(stack, reference)
                    : ItemStack.areEqual(stack, reference);
        }

        if (!stack.isOf(entry.item()))
        {
            return false;
        }

        if (mode == MatchMode.ITEM_ONLY)
        {
            return true;
        }

        ItemStack reference = new ItemStack(entry.item());
        return mode == MatchMode.COMPONENTS
                ? ItemStack.areItemsAndComponentsEqual(stack, reference)
                : ItemStack.areEqual(stack, reference);
    }

    /**
     * @return true / false 表示本模组的判定结果；null 表示本模组不接管
     */
    public static Boolean checkToolItem(LivingEntity entity, Hand hand)
    {
        if (entity == null || !Configs.ENABLED.getBooleanValue())
        {
            return null;
        }

        List<ToolEntry> entries = getConfiguredEntries();

        if (entries.isEmpty())
        {
            return null;
        }

        ItemStack stack = entity.getStackInHand(hand);

        if (matches(stack))
        {
            return Boolean.TRUE;
        }

        // 没拿自定义物品：
        // 保留投影原工具 -> 交还投影判定；纯替换模式 -> 一律不算工具
        return Configs.KEEP_LITEMATICA_TOOL.getBooleanValue() ? null : Boolean.FALSE;
    }
}
