package com.backpackinv.compat;

import com.backpackinv.BackpackInvMod;
import com.backpackinv.BackpackUtil;
import com.backpackinv.Config;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Optional compatibility for the Touhou Little Maid addon {@code tlm_silent_blade}
 * (Toyohime's Fan of Mountains & Seas).
 * <p>
 * The addon only searches the player's own inventory for soul charms (smart slabs).
 * The mixins in {@code com.backpackinv.mixin} add backpack-backed "charm slots" to
 * its search results. Those slots use {@link BackpackShadowInventory}, so the fan
 * can summon/recall maids while every soul charm stays inside its backpack.
 */
public final class ToyohimeFanCompat {
    public static final String ADDON_MOD_ID = "tlm_silent_blade";

    private static final String HAS_MAID_ID = "touhou_little_maid:smart_slab_has_maid";
    private static final String INIT_ID = "touhou_little_maid:smart_slab_init";
    private static final String EMPTY_ID = "touhou_little_maid:smart_slab_empty";

    private static final String CHARM_SLOT_CLASS =
            "com.luckgoose.tlmsilentblade.item.fan.ToyohimeFanService$CharmSlot";

    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();
    private static volatile Constructor<?> charmSlotConstructor;

    private ToyohimeFanCompat() {
    }

    private static boolean enabled() {
        try {
            return Config.ENABLED.get() && Config.TOUHOU_LITTLE_MAID_FAN_COMPAT.get();
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Adds backpack-backed charm slots to the addon's collectDeployableCharms result.
     */
    public static void addBackpackDeployableCharms(Player player, List<Object> target) {
        if (!enabled() || target == null) {
            return;
        }
        try {
            addBackpackDeployableCharms(player, BackpackUtil.collectBackpackHandlers(player), target);
        } catch (Throwable throwable) {
            warnOnce("collect", throwable);
        }
    }

    static void addBackpackDeployableCharms(Player player, List<IItemHandlerModifiable> handlers,
            List<Object> target) throws ReflectiveOperationException {
        for (IItemHandlerModifiable handler : handlers) {
            BackpackShadowInventory shadow = null;
            int slots = handler.getSlots();
            for (int i = 0; i < slots; i++) {
                ItemStack stack = handler.getStackInSlot(i);
                if (stack == null || stack.isEmpty() || !isDeployableCharm(stack)) {
                    continue;
                }
                if (shadow == null) {
                    shadow = new BackpackShadowInventory(player, handler);
                }
                Object charmSlot = createCharmSlot(shadow, i);
                if (charmSlot != null) {
                    target.add(charmSlot);
                }
            }
        }
    }

    /**
     * Provides a backpack-backed empty charm slot when findEmptyCharm found none in
     * the player's inventory.
     */
    public static Object findBackpackEmptyCharm(Player player) {
        if (!enabled()) {
            return null;
        }
        try {
            return findBackpackEmptyCharm(player, BackpackUtil.collectBackpackHandlers(player));
        } catch (Throwable throwable) {
            warnOnce("findEmpty", throwable);
            return null;
        }
    }

    static Object findBackpackEmptyCharm(Player player, List<IItemHandlerModifiable> handlers)
            throws ReflectiveOperationException {
        for (IItemHandlerModifiable handler : handlers) {
            int slots = handler.getSlots();
            for (int i = 0; i < slots; i++) {
                ItemStack stack = handler.getStackInSlot(i);
                if (stack != null && !stack.isEmpty() && isId(stack, EMPTY_ID)) {
                    BackpackShadowInventory shadow = new BackpackShadowInventory(player, handler);
                    return createCharmSlot(shadow, i);
                }
            }
        }
        return null;
    }

    /**
     * Counts empty soul charms stored in carried backpacks.
     */
    public static int countBackpackEmptyCharms(Player player) {
        if (!enabled()) {
            return 0;
        }
        try {
            return countBackpackEmptyCharms(BackpackUtil.collectBackpackHandlers(player));
        } catch (Throwable throwable) {
            warnOnce("countEmpty", throwable);
            return 0;
        }
    }

    static int countBackpackEmptyCharms(List<IItemHandlerModifiable> handlers) {
        int count = 0;
        for (IItemHandlerModifiable handler : handlers) {
            int slots = handler.getSlots();
            for (int i = 0; i < slots; i++) {
                ItemStack stack = handler.getStackInSlot(i);
                if (stack != null && !stack.isEmpty() && isId(stack, EMPTY_ID)) {
                    count += stack.getCount();
                }
            }
        }
        return count;
    }

    /**
     * Replaces the CharmSnapshot#unchanged identity check for slots backed by a
     * backpack. The addon's original check requires slot.inv == player.getInventory(),
     * which is true only for real inventory slots.
     *
     * @return null when this is not a backpack-backed slot (let the original code run),
     * otherwise the replacement result
     */
    public static Boolean shadowSnapshotUnchanged(Object snapshot, ServerPlayer player) {
        if (!enabled() || snapshot == null) {
            return null;
        }
        try {
            Object charmSlot = component(snapshot, "slot");
            if (charmSlot == null) {
                return null;
            }
            Object inventory = component(charmSlot, "inv");
            if (!(inventory instanceof BackpackShadowInventory shadow)) {
                return null;
            }
            Object indexObject = component(charmSlot, "index");
            Object beforeObject = component(snapshot, "before");
            if (!(indexObject instanceof Integer index) || !(beforeObject instanceof ItemStack before)) {
                return null;
            }
            ItemStack current = shadow.getBackingStack(index);
            boolean same = !current.isEmpty() && ItemStack.isSameItemSameTags(current, before)
                    && current.getCount() == before.getCount();
            return same;
        } catch (Throwable throwable) {
            warnOnce("snapshot", throwable);
            return null;
        }
    }

    private static boolean isDeployableCharm(ItemStack stack) {
        return isId(stack, HAS_MAID_ID) || isId(stack, INIT_ID);
    }

    private static boolean isId(ItemStack stack, String id) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && id.equals(key.toString());
    }

    private static Object createCharmSlot(BackpackShadowInventory shadow, int index)
            throws ReflectiveOperationException {
        Constructor<?> constructor = charmSlotConstructor;
        if (constructor == null) {
            Class<?> type = Class.forName(CHARM_SLOT_CLASS);
            constructor = type.getDeclaredConstructor(Inventory.class, int.class, boolean.class);
            constructor.setAccessible(true);
            charmSlotConstructor = constructor;
        }
        return constructor.newInstance(shadow, index, false);
    }

    private static Object component(Object record, String name) throws ReflectiveOperationException {
        Method accessor = record.getClass().getDeclaredMethod(name);
        accessor.setAccessible(true);
        return accessor.invoke(record);
    }

    private static void warnOnce(String key, Throwable throwable) {
        if (WARNED.add(key)) {
            BackpackInvMod.LOGGER.warn("Toyohime's Fan backpack compatibility failed ({})", key, throwable);
        }
    }
}
