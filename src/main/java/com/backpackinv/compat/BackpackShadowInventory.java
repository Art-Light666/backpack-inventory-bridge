package com.backpackinv.compat;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemHandlerHelper;

import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.List;

/**
 * A player {@link Inventory} shaped view over a backpack's item handler.
 * <p>
 * The Touhou Little Maid fan addon works with {@link Inventory} instances and even
 * accesses the {@code items} NonNullList field directly. This class replaces that
 * list with a live view backed by the backpack handler, so the addon's existing
 * charm slot logic reads and writes the soul charms while they stay inside the
 * backpack.
 */
public class BackpackShadowInventory extends Inventory {
    private static final Field NONNULL_LIST_BACKING_FIELD = findNonNullListBackingField();
    private static final Field INVENTORY_ITEMS_FIELD = findInventoryItemsField();

    private final IItemHandlerModifiable handler;
    private final int slotCount;

    public BackpackShadowInventory(Player player, IItemHandlerModifiable handler) {
        super(player);
        this.handler = handler;
        this.slotCount = handler.getSlots();
        installItemView();
    }

    private static Field findNonNullListBackingField() {
        for (Field field : NonNullList.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new ExceptionInInitializerError("No backing List field found in NonNullList");
    }

    private static Field findInventoryItemsField() {
        for (String name : new String[]{"f_35974_", "items"}) {
            try {
                Field field = Inventory.class.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // try the next runtime name
            }
        }
        throw new ExceptionInInitializerError("No items field found in Inventory");
    }

    private void installItemView() {
        try {
            NonNullList<ItemStack> list = NonNullList.withSize(slotCount, ItemStack.EMPTY);
            NONNULL_LIST_BACKING_FIELD.set(list, new HandlerList(handler));
            INVENTORY_ITEMS_FIELD.set(this, list);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Unable to create backpack shadow inventory", e);
        }
    }

    /**
     * Reads through the same NonNullList field the fan addon reads.
     */
    public ItemStack getItemViaField(int index) {
        return safe(this.items.get(index));
    }

    public ItemStack getBackingStack(int index) {
        if (index < 0 || index >= slotCount) {
            return ItemStack.EMPTY;
        }
        return safe(handler.getStackInSlot(index));
    }

    @Override
    public int getContainerSize() {
        return slotCount;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < slotCount; i++) {
            if (!getBackingStack(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int index) {
        return getBackingStack(index);
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        if (index < 0 || index >= slotCount || count <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = getBackingStack(index);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = stack.split(count);
        setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        if (index < 0 || index >= slotCount) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = getBackingStack(index);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = stack.copy();
        handler.setStackInSlot(index, ItemStack.EMPTY);
        return removed;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        if (index >= 0 && index < slotCount) {
            handler.setStackInSlot(index, stack == null ? ItemStack.EMPTY : stack);
        }
    }

    @Override
    public int getFreeSlot() {
        for (int i = 0; i < slotCount; i++) {
            if (getBackingStack(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean add(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        // Insert a copy: handlers may store the passed stack object directly, and
        // Inventory.add semantics mutate the caller's stack down to the remainder.
        ItemStack toInsert = stack.copy();
        ItemStack remainder = ItemHandlerHelper.insertItem(handler, toInsert, false);
        int remaining = remainder == null ? 0 : remainder.getCount();
        stack.setCount(remaining);
        return remaining == 0;
    }

    /**
     * The fan addon sometimes mutates stacks in place (for example shrinking a
     * stack of empty charms) and then calls setChanged(). Writing every slot back
     * through the handler makes those in-place changes persist.
     */
    @Override
    public void setChanged() {
        for (int i = 0; i < slotCount; i++) {
            try {
                handler.setStackInSlot(i, getBackingStack(i));
            } catch (RuntimeException ignored) {
                // Never let a single broken slot break the fan action.
            }
        }
    }

    private static ItemStack safe(ItemStack stack) {
        return stack == null ? ItemStack.EMPTY : stack;
    }

    private static final class HandlerList extends AbstractList<ItemStack> {
        private final IItemHandlerModifiable handler;

        private HandlerList(IItemHandlerModifiable handler) {
            this.handler = handler;
        }

        @Override
        public ItemStack get(int index) {
            return safe(handler.getStackInSlot(index));
        }

        @Override
        public int size() {
            return handler.getSlots();
        }

        @Override
        public ItemStack set(int index, ItemStack element) {
            ItemStack previous = get(index);
            handler.setStackInSlot(index, element == null ? ItemStack.EMPTY : element);
            return previous;
        }
    }
}
