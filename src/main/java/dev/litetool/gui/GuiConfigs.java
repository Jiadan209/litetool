package dev.litetool.gui;

import dev.litetool.LiteToolMod;
import dev.litetool.config.Configs;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;

/**
 * 配置界面，分「通用 / 快捷键」两个分类页。
 *
 * 做法照 MaLiLib 自己的 MaLiLibConfigGui：一个静态 tab 字段 + initGui 里画一排按钮，
 * getConfigs() 按当前 tab 返回不同的配置列表。
 */
public class GuiConfigs extends GuiConfigsBase
{
    private static ConfigGuiTab configGuiTab = ConfigGuiTab.GENERAL;

    /** MaLiLib 的模组下拉列表用的构造（没有父界面） */
    public GuiConfigs()
    {
        this(null);
    }

    /** Mod Menu / 其他界面进来时带上父界面，这样 ESC 能退回上一页 */
    public GuiConfigs(Screen parent)
    {
        super(10, 50, LiteToolMod.MOD_ID, parent, LiteToolMod.MOD_ID + ".gui.title.configs", LiteToolMod.MOD_VERSION);
    }

    @Override
    public void initGui()
    {
        super.initGui();

        this.clearOptions();

        int x = 10;
        int y = 26;

        for (ConfigGuiTab tab : ConfigGuiTab.values())
        {
            x += this.createButton(x, y, -1, tab) + 2;
        }
    }

    private int createButton(int x, int y, int width, ConfigGuiTab tab)
    {
        ButtonGeneric button = new ButtonGeneric(x, y, width, 20, tab.getDisplayName());

        // 当前页的按钮置灰，点了也没反应
        button.setEnabled(configGuiTab != tab);
        this.addButton(button, new ButtonListener(tab, this));

        return button.getWidth();
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs()
    {
        List<? extends IConfigBase> list = switch (configGuiTab)
        {
            case GENERAL -> Configs.GENERAL_OPTIONS;
            case HOTKEYS -> Configs.HOTKEY_OPTIONS;
        };

        return ConfigOptionWrapper.createFor(list);
    }

    private void switchTab(ConfigGuiTab tab)
    {
        configGuiTab = tab;

        // 列表内容要跟着 tab 换，重建列表再重新初始化一次界面
        this.clearOptions();
        this.reCreateListWidget();
        this.initGui();
    }

    private enum ConfigGuiTab
    {
        GENERAL("litetool.gui.tab.general"),
        HOTKEYS("litetool.gui.tab.hotkeys");

        private final String translationKey;

        ConfigGuiTab(String translationKey)
        {
            this.translationKey = translationKey;
        }

        public String getDisplayName()
        {
            return StringUtils.translate(this.translationKey);
        }
    }

    private static class ButtonListener implements IButtonActionListener
    {
        private final ConfigGuiTab tab;
        private final GuiConfigs parent;

        private ButtonListener(ConfigGuiTab tab, GuiConfigs parent)
        {
            this.tab = tab;
            this.parent = parent;
        }

        @Override
        public void actionPerformedWithButton(ButtonBase button, int mouseButton)
        {
            this.parent.switchTab(this.tab);
        }
    }
}
