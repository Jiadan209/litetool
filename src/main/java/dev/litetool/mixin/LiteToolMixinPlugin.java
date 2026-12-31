package dev.litetool.mixin;

import java.util.List;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * 只有装了投影（litematica）时才应用本模组的 Mixin，
 * 这样即使投影缺失 / 未启用也不会导致游戏崩溃。
 *
 * 注意：这里把 IMixinConfigPlugin 的方法全部显式实现了一遍，不能省略。
 * 新版 Mixin（0.8.7 起）给这些方法加了 default 实现，只写两三个也能编译通过，
 * 但旧版 Mixin 的接口里它们是抽象方法，运行时就会抛 AbstractMethodError
 * （例如 “does not define ... getRefMapperConfig()”）。
 */
public class LiteToolMixinPlugin implements IMixinConfigPlugin
{
    private boolean litematicaLoaded;

    @Override
    public void onLoad(String mixinPackage)
    {
        boolean loaded = false;

        try
        {
            loaded = FabricLoader.getInstance().isModLoaded("litematica");
        }
        catch (Throwable ignored)
        {
            loaded = false;
        }

        this.litematicaLoaded = loaded;
    }

    @Override
    public String getRefMapperConfig()
    {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        return this.litematicaLoaded;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets)
    {
    }

    @Override
    public List<String> getMixins()
    {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {
    }
}
