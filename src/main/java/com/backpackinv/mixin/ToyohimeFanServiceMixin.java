package com.backpackinv.mixin;

import com.backpackinv.compat.ToyohimeFanCompat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Adds carried backpack soul charms to Toyohime's Fan's inventory scans. Soul
 * charms stay inside the backpack; the added charm slots are backed by the
 * backpack's item handler.
 */
@Mixin(targets = "com.luckgoose.tlmsilentblade.item.fan.ToyohimeFanService", remap = false)
public abstract class ToyohimeFanServiceMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "collectDeployableCharms", at = @At("RETURN"), require = 0, remap = false)
    private static void backpackinv$collectDeployableCharms(Player player, CallbackInfoReturnable callback) {
        Object result = callback.getReturnValue();
        if (result instanceof List list) {
            ToyohimeFanCompat.addBackpackDeployableCharms(player, list);
        }
    }

    @Inject(method = "findEmptyCharm", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private static void backpackinv$findEmptyCharm(Player player, CallbackInfoReturnable<Object> callback) {
        if (callback.getReturnValue() == null) {
            Object slot = ToyohimeFanCompat.findBackpackEmptyCharm(player);
            if (slot != null) {
                callback.setReturnValue(slot);
            }
        }
    }

    @Inject(method = "countEmptyCharms", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
    private static void backpackinv$countEmptyCharms(Player player, CallbackInfoReturnable<Integer> callback) {
        int extra = ToyohimeFanCompat.countBackpackEmptyCharms(player);
        if (extra > 0) {
            callback.setReturnValue(callback.getReturnValue() + extra);
        }
    }
}
