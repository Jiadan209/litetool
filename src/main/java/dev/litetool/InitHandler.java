package dev.litetool;

import dev.litetool.config.Configs;
import dev.litetool.event.InputHandler;
import dev.litetool.gui.GuiConfigs;
import dev.litetool.render.HudRenderer;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.interfaces.IInitializationHandler;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.data.ModInfo;

public class InitHandler implements IInitializationHandler
{
    @Override
    public void registerModHandlers()
    {
        // 读取配置文件
        Configs.loadFromFile();

        // 注册到 MaLiLib 的配置管理器（关闭游戏时 MaLiLib 会回调 save()）
        ConfigManager.getInstance().registerConfigHandler(LiteToolMod.MOD_ID, new Configs());

        // 让本模组出现在 MaLiLib 配置界面的模组下拉列表里
        Registry.CONFIG_SCREEN.registerConfigScreenFactory(
                new ModInfo(LiteToolMod.MOD_ID, LiteToolMod.MOD_NAME, GuiConfigs::new));

        // 注册快捷键
        InputEventHandler.getKeybindManager().registerKeybindProvider(InputHandler.getInstance());

        // 注册 HUD 渲染（状态面板 + 手持高亮）
        RenderEventHandler.getInstance().registerGameOverlayRenderer(new HudRenderer());
    }
}
