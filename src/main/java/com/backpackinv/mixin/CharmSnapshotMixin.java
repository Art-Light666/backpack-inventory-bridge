package com.backpackinv.mixin;

import com.backpackinv.compat.ToyohimeFanCompat;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The fan addon's CharmSnapshot#unchanged requires the slot's inventory to be
 * the player's actual Inventory instance. Backpack-backed charm slots use a
 * shadow Inventory, so that check is replaced with a content comparison against
 * the backpack handler.
 */
@Mixin(targets = "com.luckgoose.tlmsilentblade.item.fan.ToyohimeFanService$CharmSnapshot", remap = false)
public abstract class CharmSnapshotMixin {
    @Inject(method = "unchanged", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void backpackinv$unchanged(ServerPlayer player, CallbackInfoReturnable<Boolean> callback) {
        Boolean result = ToyohimeFanCompat.shadowSnapshotUnchanged(this, player);
        if (result != null) {
            callback.setReturnValue(result);
        }
    }
}
