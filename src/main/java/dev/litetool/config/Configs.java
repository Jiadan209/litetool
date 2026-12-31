package dev.litetool.config;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.litetool.LiteToolMod;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.config.options.ConfigOptionList;
import fi.dy.masa.malilib.config.options.ConfigString;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.JsonUtils;

import java.nio.file.Files;
import java.nio.file.Path;

public class Configs implements IConfigHandler
{
    private static final String CONFIG_FILE_NAME = LiteToolMod.MOD_ID + ".json";
    private static final String KEY_GENERIC = "Generic";

    public static final ConfigBoolean ENABLED = new ConfigBoolean("enabled", true,
            LiteToolMod.CONFIG_PREFIX + ".comment.enabled").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigBoolean KEEP_LITEMATICA_TOOL = new ConfigBoolean("keepLitematicaTool", true,
            LiteToolMod.CONFIG_PREFIX + ".comment.keepLitematicaTool").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigBoolean SHOW_HUD_STATUS = new ConfigBoolean("showHudStatus", true,
            LiteToolMod.CONFIG_PREFIX + ".comment.showHudStatus").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigBoolean HIGHLIGHT_HELD_TOOL = new ConfigBoolean("highlightHeldTool", true,
            LiteToolMod.CONFIG_PREFIX + ".comment.highlightHeldTool").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigOptionList MATCH_MODE = new ConfigOptionList("matchMode", MatchMode.ITEM_ONLY,
            LiteToolMod.CONFIG_PREFIX + ".comment.matchMode").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigOptionList ACTIVE_PRESET = new ConfigOptionList("activePreset", PresetSlot.PRESET_1,
            LiteToolMod.CONFIG_PREFIX + ".comment.activePreset").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigString PRESET_1 = new ConfigString("preset1", "minecraft:stick",
            LiteToolMod.CONFIG_PREFIX + ".comment.preset1").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigString PRESET_2 = new ConfigString("preset2", "minecraft:blaze_rod",
            LiteToolMod.CONFIG_PREFIX + ".comment.preset2").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigString PRESET_3 = new ConfigString("preset3", "minecraft:carrot_on_a_stick",
            LiteToolMod.CONFIG_PREFIX + ".comment.preset3").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigHotkey OPEN_CONFIG_GUI = new ConfigHotkey("openConfigGui", "M,G",
            LiteToolMod.CONFIG_PREFIX + ".comment.openConfigGui").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigHotkey SET_TOOL_ITEM_FROM_HAND = new ConfigHotkey("setToolItemFromHand", "",
            LiteToolMod.CONFIG_PREFIX + ".comment.setToolItemFromHand").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigHotkey TOGGLE_ENABLED = new ConfigHotkey("toggleEnabled", "",
            LiteToolMod.CONFIG_PREFIX + ".comment.toggleEnabled").apply(LiteToolMod.CONFIG_PREFIX);

    public static final ConfigHotkey CYCLE_PRESET = new ConfigHotkey("cyclePreset", "",
            LiteToolMod.CONFIG_PREFIX + ".comment.cyclePreset").apply(LiteToolMod.CONFIG_PREFIX);

    /** 界面上显示的配置项（含快捷键） */
    public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
            ENABLED,
            KEEP_LITEMATICA_TOOL,
            SHOW_HUD_STATUS,
            HIGHLIGHT_HELD_TOOL,
            MATCH_MODE,
            ACTIVE_PRESET,
            PRESET_1,
            PRESET_2,
            PRESET_3,
            OPEN_CONFIG_GUI,
            SET_TOOL_ITEM_FROM_HAND,
            TOGGLE_ENABLED,
            CYCLE_PRESET
    );

    /** 「通用」页 */
    public static final ImmutableList<IConfigBase> GENERAL_OPTIONS = ImmutableList.of(
            ENABLED,
            KEEP_LITEMATICA_TOOL,
            SHOW_HUD_STATUS,
            HIGHLIGHT_HELD_TOOL,
            MATCH_MODE,
            ACTIVE_PRESET,
            PRESET_1,
            PRESET_2,
            PRESET_3
    );

    /** 「快捷键」页 */
    public static final ImmutableList<IConfigBase> HOTKEY_OPTIONS = ImmutableList.of(
            OPEN_CONFIG_GUI,
            SET_TOOL_ITEM_FROM_HAND,
            TOGGLE_ENABLED,
            CYCLE_PRESET
    );

    public static final ImmutableList<IHotkey> HOTKEYS = ImmutableList.of(
            OPEN_CONFIG_GUI,
            SET_TOOL_ITEM_FROM_HAND,
            TOGGLE_ENABLED,
            CYCLE_PRESET
    );

    /** 当前激活的预设对应的物品列表配置项。 */
    public static ConfigString getActivePreset()
    {
        return ((PresetSlot) ACTIVE_PRESET.getOptionListValue()).getConfig();
    }

    public static PresetSlot getActivePresetSlot()
    {
        return (PresetSlot) ACTIVE_PRESET.getOptionListValue();
    }

    public static Path getConfigFilePath()
    {
        return FileUtils.getConfigDirectoryAsPath().resolve(CONFIG_FILE_NAME);
    }

    public static void loadFromFile()
    {
        Path file = getConfigFilePath();

        if (!Files.exists(file) || !Files.isReadable(file))
        {
            return;
        }

        JsonElement element = JsonUtils.parseJsonFileAsPath(file);

        if (element == null || !element.isJsonObject())
        {
            return;
        }

        JsonObject root = element.getAsJsonObject();
        ConfigUtils.readConfigBase(root, KEY_GENERIC, OPTIONS);
    }

    public static void saveToFile()
    {
        JsonObject root = new JsonObject();
        ConfigUtils.writeConfigBase(root, KEY_GENERIC, OPTIONS);
        JsonUtils.writeJsonToFileAsPath(root, getConfigFilePath());
    }

    @Override
    public void load()
    {
        loadFromFile();
    }

    @Override
    public void save()
    {
        saveToFile();
    }
}
