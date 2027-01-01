package com.backpackinv.mixin;

import net.minecraftforge.fml.ModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Only applies the Touhou Little Maid fan compatibility mixins when the fan addon
 * is actually installed. The mixin config targets classes from that addon.
 */
public class BackpackInvMixinPlugin implements IMixinConfigPlugin {
    private static final String FAN_ADDON_MOD_ID = "tlm_silent_blade";
    private Boolean fanAddonLoaded;

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (fanAddonLoaded == null) {
            try {
                fanAddonLoaded = ModList.get() != null && ModList.get().isLoaded(FAN_ADDON_MOD_ID);
            } catch (Throwable throwable) {
                fanAddonLoaded = false;
            }
        }
        return fanAddonLoaded;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
