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
    private static volatile boolean initialized;
    private static volatile Object inventoryCapability;
    private static volatile Method getEquippedCurios;

    private CuriosCompat() {
    }

    private static void init() {
        if (initialized) {
            return;
        }
        synchronized (CuriosCompat.class) {
            if (initialized) {
                return;
            }
            try {
                Class<?> capabilityClass = Class.forName("top.theillusivec4.curios.api.CuriosCapability");
                Field field = capabilityClass.getField("INVENTORY");
                Object capability = field.get(null);
                Class<?> handlerClass = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
                Method method = handlerClass.getMethod("getEquippedCurios");
                inventoryCapability = capability;
                getEquippedCurios = method;
            } catch (Throwable ignored) {
                inventoryCapability = null;
                getEquippedCurios = null;
            } finally {
                initialized = true;
            }
        }
    }

    @SuppressWarnings("rawtypes")
    public static IItemHandler getEquippedCurios(Player player) {
        if (!initialized) {
            init();
        }
        Object capability = inventoryCapability;
        Method method = getEquippedCurios;
        if (capability == null || method == null) {
            return null;
        }
        try {
            LazyOptional<?> optional = player.getCapability((Capability) capability);
            Object curiosHandler = optional.resolve().orElse(null);
            if (curiosHandler == null) {
                return null;
            }
            Object equipped = method.invoke(curiosHandler);
            if (equipped instanceof IItemHandler handler) {
                return handler;
            }
        } catch (Throwable ignored) {
            // Curios not present or API changed: silently skip.
        }
        return null;
    }
}
