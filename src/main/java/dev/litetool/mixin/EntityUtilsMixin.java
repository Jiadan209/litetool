package dev.litetool.mixin;

import dev.litetool.util.ToolItemHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 接管投影（Litematica）的“手持物品是否为工具物品”判定。
 *
 * 目标方法（intermediary 描述符）：
 *   fi.dy.masa.litematica.util.EntityUtils.hasToolItemInHand(Lnet/minecraft/class_1309;Lnet/minecraft/class_1268;)Z
 *
 * class_1309 = LivingEntity，class_1268 = Hand。
 * 这里用字符串目标 + remap = false，所以编译期不需要 litematica 的 jar；
 * 签名是照着 Litematica 1.21.8-0.23.7 的 jar 核对过的。
 */
@Mixin(targets = "fi.dy.masa.litematica.util.EntityUtils", remap = false)
public class EntityUtilsMixin
{
    @Inject(
            method = "hasToolItemInHand(Lnet/minecraft/class_1309;Lnet/minecraft/class_1268;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void litetool$overrideToolItem(LivingEntity entity, Hand hand, CallbackInfoReturnable<Boolean> cir)
    {
        Boolean result = ToolItemHelper.checkToolItem(entity, hand);

        if (result != null)
        {
            cir.setReturnValue(result);
        }
    }
}
