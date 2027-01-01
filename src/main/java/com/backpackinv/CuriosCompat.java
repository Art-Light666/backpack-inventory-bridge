package com.backpackinv;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Optional Curios integration through reflection so this mod does not need Curios at compile time.
 * Finds backpacks that are worn in a Curios slot (for example Sophisticated Backpacks' "back" slot).
 */
public final class CuriosCompat {
    private static boolean initialized;
    private static Object inventoryCapability;
    private static Method getEquippedCurios;

    private CuriosCompat() {
    }

    private static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            Class<?> capabilityClass = Class.forName("top.theillusivec4.curios.api.CuriosCapability");
            Field field = capabilityClass.getField("INVENTORY");
            inventoryCapability = field.get(null);
            Class<?> handlerClass = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
            getEquippedCurios = handlerClass.getMethod("getEquippedCurios");
        } catch (Throwable ignored) {
            inventoryCapability = null;
            getEquippedCurios = null;
        }
    }

    @SuppressWarnings("rawtypes")
    public static IItemHandler getEquippedCurios(Player player) {
        init();
        if (inventoryCapability == null || getEquippedCurios == null) {
            return null;
        }
        try {
            LazyOptional<?> optional = player.getCapability((Capability) inventoryCapability);
            Object curiosHandler = optional.resolve().orElse(null);
            if (curiosHandler == null) {
                return null;
            }
            Object equipped = getEquippedCurios.invoke(curiosHandler);
            if (equipped instanceof IItemHandler handler) {
                return handler;
            }
        } catch (Throwable ignored) {
            // Curios not present or API changed: silently skip.
        }
        return null;
    }
}
