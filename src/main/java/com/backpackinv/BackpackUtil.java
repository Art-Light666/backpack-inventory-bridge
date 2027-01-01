package com.backpackinv;

import com.backpackinv.custom.CustomBackpackSupport;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class BackpackUtil {
    private BackpackUtil() {
    }

    public static boolean isBackpackItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) {
            return false;
        }
        String name = id.toString();
        return matchesConfiguredPrefix(name) || CustomBackpackSupport.contains(name);
    }

    public static boolean matchesConfiguredPrefix(String itemId) {
        for (String prefix : Config.BACKPACK_FILTERS.get()) {
            if (!prefix.isEmpty() && itemId.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * True for any item that exposes a usable Forge item handler, regardless of
     * whether it is currently in the backpack support list.
     */
    public static boolean exposesInventory(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        LazyOptional<IItemHandler> optional = stack.getCapability(ForgeCapabilities.ITEM_HANDLER);
        IItemHandler handler = optional.resolve().orElse(null);
        return handler instanceof IItemHandlerModifiable && handler.getSlots() > 0;
    }

    public static IItemHandlerModifiable getBackpackHandler(ItemStack stack) {
        if (!isBackpackItem(stack)) {
            return null;
        }
        LazyOptional<IItemHandler> optional = stack.getCapability(ForgeCapabilities.ITEM_HANDLER);
        IItemHandler handler = optional.resolve().orElse(null);
        if (handler instanceof IItemHandlerModifiable modifiable) {
            return modifiable;
        }
        return null;
    }

    /**
     * Collects the inventories of every configured backpack carried in the player's
     * main inventory, offhand, or Curios slots.
     */
    public static List<IItemHandlerModifiable> collectBackpackHandlers(Player player) {
        List<IItemHandlerModifiable> handlers = new ArrayList<>();

        Inventory inventory = player.getInventory();
        for (ItemStack stack : inventory.items) {
            addHandler(handlers, stack);
        }
        for (ItemStack stack : inventory.offhand) {
            addHandler(handlers, stack);
        }

        IItemHandler curios = CuriosCompat.getEquippedCurios(player);
        if (curios != null) {
            int slots = curios.getSlots();
            for (int i = 0; i < slots; i++) {
                addHandler(handlers, curios.getStackInSlot(i));
            }
        }
        return handlers;
    }

    private static void addHandler(List<IItemHandlerModifiable> handlers, ItemStack stack) {
        IItemHandlerModifiable handler = getBackpackHandler(stack);
        if (handler == null || handler.getSlots() <= 0) {
            return;
        }
        for (IItemHandlerModifiable existing : handlers) {
            if (existing == handler) {
                return;
            }
        }
        handlers.add(handler);
    }

    public static boolean isTotemItem(ItemStack stack) {
        return isConfiguredItem(stack, Config.TOTEM_ITEMS.get());
    }

    public static boolean isConfiguredItem(ItemStack stack, List<? extends String> ids) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) {
            return false;
        }
        String name = id.toString();
        for (String configured : ids) {
            if (configured.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}
