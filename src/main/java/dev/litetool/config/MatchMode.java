package dev.litetool.config;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;

/**
 * 工具物品的匹配模式：
 * ITEM_ONLY   —— 只看物品本身，忽略组件 / 耐久 / 附魔；
 * COMPONENTS  —— 物品 + 组件一致（忽略堆叠数量）；
 * EXACT       —— 整栈完全一致（含组件、数量、NBT 等）。
 */
public enum MatchMode implements IConfigOptionListEntry
{
    ITEM_ONLY("item_only"),
    COMPONENTS("components"),
    EXACT("exact");

    private final String id;

    MatchMode(String id)
    {
        this.id = id;
    }

    @Override
    public String getStringValue()
    {
        return this.id;
    }

    @Override
    public String getDisplayName()
    {
        return StringUtils.translate("litetool.config.generic.name.matchMode." + this.id);
    }

    @Override
    public MatchMode cycle(boolean forward)
    {
        MatchMode[] all = values();
        int index = this.ordinal() + (forward ? 1 : -1);

        if (index < 0)
        {
            index = all.length - 1;
        }
        else if (index >= all.length)
        {
            index = 0;
        }

        return all[index];
    }

    @Override
    public MatchMode fromString(String value)
    {
        for (MatchMode mode : values())
        {
            if (mode.id.equals(value))
            {
                return mode;
            }
        }

        return ITEM_ONLY;
    }
}
