package dev.litetool.config;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.config.options.ConfigString;
import fi.dy.masa.malilib.util.StringUtils;

/**
 * 三组可切换的工具物品预设。当前激活的那一组在判定时使用。
 */
public enum PresetSlot implements IConfigOptionListEntry
{
    PRESET_1("preset1"),
    PRESET_2("preset2"),
    PRESET_3("preset3");

    private final String id;

    PresetSlot(String id)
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
        return StringUtils.translate("litetool.config.generic.name.activePreset." + this.id);
    }

    @Override
    public PresetSlot cycle(boolean forward)
    {
        PresetSlot[] all = values();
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
    public PresetSlot fromString(String value)
    {
        for (PresetSlot slot : values())
        {
            if (slot.id.equals(value))
            {
                return slot;
            }
        }

        return PRESET_1;
    }

    public ConfigString getConfig()
    {
        return switch (this)
        {
            case PRESET_1 -> Configs.PRESET_1;
            case PRESET_2 -> Configs.PRESET_2;
            case PRESET_3 -> Configs.PRESET_3;
        };
    }
}
