package dev.litetool;

import fi.dy.masa.malilib.event.InitializationHandler;
import net.fabricmc.api.ClientModInitializer;

/**
 * 投影工具物品（LiteTool）
 *
 * 用 MaLiLib 提供配置界面，把 Litematica 默认的“手持木棍”工具物品换成任意物品。
 */
public class LiteToolMod implements ClientModInitializer
{
    public static final String MOD_ID = "litetool";
    public static final String MOD_NAME = "LiteTool";
    public static final String MOD_VERSION = "1.0.0";

    /** 配置项的翻译前缀：litetool.config.generic.name.xxx / .comment.xxx */
    public static final String CONFIG_PREFIX = MOD_ID + ".config.generic";

    @Override
    public void onInitializeClient()
    {
        // 交给 MaLiLib 在游戏初始化阶段统一回调，避免过早访问注册表
        InitializationHandler.getInstance().registerInitializationHandler(new InitHandler());
    }
}
