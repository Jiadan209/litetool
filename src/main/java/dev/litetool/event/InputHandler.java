package dev.litetool.event;

import dev.litetool.config.Configs;
import dev.litetool.config.PresetSlot;
import dev.litetool.gui.GuiConfigs;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.IKeybind;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import fi.dy.masa.malilib.util.InfoUtils;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.util.List;

public class InputHandler implements IKeybindProvider
{
    private static final InputHandler INSTANCE = new InputHandler();

    public static InputHandler getInstance()
    {
        return INSTANCE;
    }

    private InputHandler()
    {
        Configs.OPEN_CONFIG_GUI.getKeybind().setCallback(this::onOpenConfigGui);
        Configs.SET_TOOL_ITEM_FROM_HAND.getKeybind().setCallback(this::onSetToolItemFromHand);
        Configs.TOGGLE_ENABLED.getKeybind().setCallback(this::onToggleEnabled);
        Configs.CYCLE_PRESET.getKeybind().setCallback(this::onCyclePreset);
    }

    private boolean onOpenConfigGui(KeyAction action, IKeybind keybind)
    {
        if (action == KeyAction.PRESS)
        {
            GuiBase.openGui(new GuiConfigs());
            return true;
        }

        return false;
    }

    private boolean onSetToolItemFromHand(KeyAction action, IKeybind keybind)
    {
        if (action != KeyAction.PRESS)
        {
            return false;
        }

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null)
        {
            return false;
        }

        ItemStack stack = mc.player.getMainHandStack();

        if (stack.isEmpty())
        {
            InfoUtils.printActionbarMessage(StringUtils.translate("litetool.message.hand_empty"));
            return true;
        }

        String id = Registries.ITEM.getId(stack.getItem()).toString();
        Configs.getActivePreset().setValueFromString(id);
        Configs.saveToFile();

        InfoUtils.printActionbarMessage(StringUtils.translate("litetool.message.tool_item_set", id));

        return true;
    }

    private boolean onToggleEnabled(KeyAction action, IKeybind keybind)
    {
        if (action != KeyAction.PRESS)
        {
            return false;
        }

        boolean next = !Configs.ENABLED.getBooleanValue();
        Configs.ENABLED.setBooleanValue(next);
        Configs.saveToFile();

        String key = next ? "litetool.message.toggle_on" : "litetool.message.toggle_off";
        InfoUtils.printActionbarMessage(StringUtils.translate(key));

        return true;
    }

    private boolean onCyclePreset(KeyAction action, IKeybind keybind)
    {
        if (action != KeyAction.PRESS)
        {
            return false;
        }

        PresetSlot next = Configs.getActivePresetSlot().cycle(true);
        Configs.ACTIVE_PRESET.setOptionListValue(next);
        Configs.saveToFile();

        InfoUtils.printActionbarMessage(StringUtils.translate("litetool.message.preset_switched", next.getDisplayName()));

        return true;
    }

    @Override
    public void addKeysToMap(IKeybindManager manager)
    {
        manager.addKeybindToMap(Configs.OPEN_CONFIG_GUI.getKeybind());
        manager.addKeybindToMap(Configs.SET_TOOL_ITEM_FROM_HAND.getKeybind());
        manager.addKeybindToMap(Configs.TOGGLE_ENABLED.getKeybind());
        manager.addKeybindToMap(Configs.CYCLE_PRESET.getKeybind());
    }

    @Override
    public void addHotkeys(IKeybindManager manager)
    {
        manager.addHotkeysForCategory("LiteTool", "litetool.hotkeys.category.generic",
                List.<IHotkey>copyOf(Configs.HOTKEYS));
    }
}
