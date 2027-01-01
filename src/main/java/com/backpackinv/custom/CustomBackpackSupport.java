package com.backpackinv.custom;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Runtime view of the custom backpack container IDs for the current world / server.
 * The server updates it from world data; clients receive the same list over the network.
 */
public final class CustomBackpackSupport {
    private static volatile Set<String> supportedIds = Collections.emptySet();

    private CustomBackpackSupport() {
    }

    public static void replaceAll(Collection<String> ids) {
        supportedIds = Collections.unmodifiableSet(new LinkedHashSet<>(ids));
    }

    public static boolean contains(String itemId) {
        return itemId != null && supportedIds.contains(itemId);
    }

    public static boolean contains(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && supportedIds.contains(id.toString());
    }
}
