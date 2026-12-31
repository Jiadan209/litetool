package dev.litetool.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.litetool.gui.GuiConfigs;

/**
 * 让 Mod Menu 的模组列表里出现「配置」按钮。
 *
 * 这个类只有在装了 Mod Menu 时才会被它的入口点加载，
 * 没装 Mod Menu 时不会有人碰它，所以不会出现 NoClassDefFoundError。
 */
public class ModMenuIntegration implements ModMenuApi
{
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory()
    {
        return GuiConfigs::new;
    }
}
