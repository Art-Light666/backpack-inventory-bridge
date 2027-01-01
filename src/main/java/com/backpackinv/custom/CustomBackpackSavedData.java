package com.backpackinv.custom;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * World-saved list of container item IDs added through the in-game keybind.
 */
public class CustomBackpackSavedData extends SavedData {
    private static final String TAG_IDS = "CustomBackpackIds";
    private static final String DATA_NAME = "backpackinv_custom_backpacks";
    public static final int MAX_ENTRIES = 256;
    private static final int MAX_ID_LENGTH = 256;

    private final Set<String> itemIds = new LinkedHashSet<>();

    public static CustomBackpackSavedData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                CustomBackpackSavedData::load, CustomBackpackSavedData::new, DATA_NAME);
    }

    public static CustomBackpackSavedData load(CompoundTag tag) {
        CustomBackpackSavedData data = new CustomBackpackSavedData();
        ListTag list = tag.getList(TAG_IDS, Tag.TAG_STRING);
        for (int i = 0; i < list.size() && data.itemIds.size() < MAX_ENTRIES; i++) {
            String id = list.getString(i);
            if (isValidId(id)) {
                data.itemIds.add(id);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String id : itemIds) {
            list.add(StringTag.valueOf(id));
        }
        tag.put(TAG_IDS, list);
        return tag;
    }

    private static boolean isValidId(String id) {
        return id != null && !id.isEmpty() && id.length() <= MAX_ID_LENGTH
                && ResourceLocation.tryParse(id) != null;
    }

    public boolean contains(String id) {
        return itemIds.contains(id);
    }

    public boolean add(String id) {
        return itemIds.size() < MAX_ENTRIES && itemIds.add(id);
    }

    public boolean remove(String id) {
        return itemIds.remove(id);
    }

    public List<String> getIds() {
        return List.copyOf(itemIds);
    }
}
