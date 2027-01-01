package com.backpackinv;

import com.backpackinv.custom.CustomBackpackSavedData;
import com.backpackinv.custom.CustomBackpackSupport;
import com.backpackinv.network.BackpackNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class BackpackEvents {
    private static final Set<String> WARNED_ITEMS = ConcurrentHashMap.newKeySet();

    /**
     * Production (SRG) name first, official/dev name second. 1.20.1 Forge.
     */
    private static final String[] INVENTORY_TICK_NAMES = {"m_6883_", "inventoryTick"};
    private static final String[] TOTEM_CHECK_NAMES = {"m_21262_", "checkTotemDeathProtection"};

    /**
     * Cached per item class instead of a ConcurrentHashMap lookup on every tick.
     */
    private static final ClassValue<Boolean> TICK_OVERRIDE_CACHE = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> clazz) {
            for (String name : INVENTORY_TICK_NAMES) {
                try {
                    Method method = clazz.getMethod(name, ItemStack.class, Level.class, Entity.class,
                            int.class, boolean.class);
                    return method.getDeclaringClass() != Item.class;
                } catch (NoSuchMethodException ignored) {
                    // try the next runtime mapping name
                } catch (RuntimeException e) {
                    return true;
                }
            }
            return true;
        }
    };

    private static volatile boolean totemCheckResolved;
    private static volatile Method totemCheckMethod;

    private BackpackEvents() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        CustomBackpackSavedData data = CustomBackpackSavedData.get(event.getServer().overworld());
        CustomBackpackSupport.replaceAll(data.getIds());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        CustomBackpackSavedData data = CustomBackpackSavedData.get(player.serverLevel());
        CustomBackpackSupport.replaceAll(data.getIds());
        BackpackNetwork.syncToPlayer(player, data.getIds());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        boolean clientSide = player.level().isClientSide;
        if (!Config.ENABLED.get()) {
            return;
        }
        if (clientSide && !Config.TICK_ON_CLIENT.get()) {
            return;
        }
        if (player.isDeadOrDying() || player.isSpectator()) {
            return;
        }

        if (Config.TICK_CONTENTS.get()) {
            tickBackpackContents(player);
        }
    }

    private static void tickBackpackContents(Player player) {
        Level level = player.level();
        for (IItemHandlerModifiable handler : BackpackUtil.collectBackpackHandlers(player)) {
            int slots = handler.getSlots();
            for (int i = 0; i < slots; i++) {
                ItemStack stack;
                try {
                    stack = handler.getStackInSlot(i);
                } catch (RuntimeException e) {
                    break;
                }
                if (stack.isEmpty() || BackpackUtil.isBackpackItem(stack)) {
                    continue;
                }
                if (!overridesInventoryTick(stack.getItem())) {
                    continue;
                }

                boolean changed;
                try {
                    changed = tickItemStack(stack, level, player);
                } catch (RuntimeException e) {
                    warnOnce(stack, e);
                    continue;
                }
                if (changed) {
                    handler.setStackInSlot(i, stack.isEmpty() ? ItemStack.EMPTY : stack);
                }
            }
        }
    }

    /**
     * Ticks one item stack and reports whether its item, count or NBT changed.
     * Only NBT that actually exists is snapshotted; untagged items do not need
     * a full ItemStack copy just to compare state after the tick.
     */
    static boolean tickItemStack(ItemStack stack, Level level, Player player) {
        Item beforeItem = stack.getItem();
        int beforeCount = stack.getCount();
        CompoundTag beforeTag = stack.getTag();
        if (beforeTag != null) {
            beforeTag = beforeTag.copy();
        }

        stack.inventoryTick(level, player, 0, false);

        boolean changed = stack.getItem() != beforeItem || stack.getCount() != beforeCount;
        if (!changed) {
            CompoundTag afterTag = stack.getTag();
            if (beforeTag == null) {
                changed = afterTag != null;
            } else {
                changed = !beforeTag.equals(afterTag);
            }
        }
        return changed;
    }

    private static boolean overridesInventoryTick(Item item) {
        return TICK_OVERRIDE_CACHE.get(item.getClass());
    }

    private static void warnOnce(ItemStack stack, Throwable throwable) {
        String name = String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem()));
        if (WARNED_ITEMS.add(name)) {
            BackpackInvMod.LOGGER.warn("Failed to tick backpack item {}; it will be skipped", name, throwable);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide) {
            return;
        }
        if (!Config.ENABLED.get() || !Config.TOTEM_FROM_BACKPACK.get()) {
            return;
        }
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }

        for (IItemHandlerModifiable handler : BackpackUtil.collectBackpackHandlers(player)) {
            int slots = handler.getSlots();
            for (int i = 0; i < slots; i++) {
                ItemStack stack = handler.getStackInSlot(i);
                if (stack.isEmpty() || !BackpackUtil.isTotemItem(stack)) {
                    continue;
                }

                boolean usedByGame = tryGameTotemCheck(player, event.getSource(), stack);
                try {
                    consumeOneTotem(player, handler, i);
                } catch (RuntimeException e) {
                    BackpackInvMod.LOGGER.warn("Failed to consume a totem from a backpack", e);
                    if (usedByGame) {
                        event.setCanceled(true);
                    }
                    return;
                }
                if (!usedByGame) {
                    reviveWithVanillaTotemEffects(player);
                }
                event.setCanceled(true);
                return;
            }
        }
    }

    /**
     * Temporarily puts one copy of the totem in the player's main hand and invokes
     * LivingEntity#checkTotemDeathProtection so any mod that modifies or expands the
     * vanilla totem logic (for example Better Totem of Undying) handles it with its
     * own effects and consumption rules. The previous main hand item is restored.
     */
    private static boolean tryGameTotemCheck(Player player, DamageSource source, ItemStack totemStack) {
        Method method = resolveTotemCheckMethod();
        if (method == null) {
            return false;
        }
        ItemStack previous = player.getMainHandItem().copy();
        ItemStack single = totemStack.copy();
        single.setCount(1);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, single);
            Object result = method.invoke(player, source);
            return result instanceof Boolean used && used;
        } catch (Throwable throwable) {
            return false;
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, previous);
        }
    }

    private static Method resolveTotemCheckMethod() {
        if (!totemCheckResolved) {
            synchronized (BackpackEvents.class) {
                if (!totemCheckResolved) {
                    for (String name : TOTEM_CHECK_NAMES) {
                        try {
                            Method method = LivingEntity.class.getDeclaredMethod(name, DamageSource.class);
                            method.setAccessible(true);
                            totemCheckMethod = method;
                            break;
                        } catch (ReflectiveOperationException | RuntimeException ignored) {
                            // try next name
                        }
                    }
                    totemCheckResolved = true;
                }
            }
        }
        return totemCheckMethod;
    }

    private static void consumeOneTotem(Player player, IItemHandlerModifiable handler, int slot) {
        ItemStack stack = handler.getStackInSlot(slot);
        if (stack.isEmpty()) {
            return;
        }
        ItemStack working = stack.copy();
        if (working.isDamageableItem()) {
            working.hurtAndBreak(1, player, p -> {
            });
        } else {
            working.shrink(1);
        }
        handler.setStackInSlot(slot, working.isEmpty() ? ItemStack.EMPTY : working);
    }

    private static void reviveWithVanillaTotemEffects(Player player) {
        player.setHealth(1.0F);
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        player.level().broadcastEntityEvent(player, (byte) 35);
        player.playSound(SoundEvents.TOTEM_USE, 1.0F, 1.0F);
    }
}
