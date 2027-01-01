package com.backpackinv.network;

import com.backpackinv.BackpackInvMod;
import com.backpackinv.BackpackUtil;
import com.backpackinv.custom.CustomBackpackSavedData;
import com.backpackinv.custom.CustomBackpackSupport;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Updates the custom backpack container support list from the in-game keybind and
 * keeps connected clients in sync with the server's world data.
 */
public final class BackpackNetwork {
    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(BackpackInvMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);
    private static boolean registered;

    private BackpackNetwork() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CHANNEL.registerMessage(0, ToggleBackpackSupportMessage.class,
                ToggleBackpackSupportMessage::encode,
                ToggleBackpackSupportMessage::decode,
                ToggleBackpackSupportMessage::handle);
        CHANNEL.registerMessage(1, SyncBackpackSupportMessage.class,
                SyncBackpackSupportMessage::encode,
                SyncBackpackSupportMessage::decode,
                SyncBackpackSupportMessage::handle);
    }

    public static void sendToggleToServer(String itemId) {
        CHANNEL.sendToServer(new ToggleBackpackSupportMessage(itemId));
    }

    public static void syncToPlayer(ServerPlayer player, List<String> ids) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncBackpackSupportMessage(ids));
    }

    public static void syncToAll(List<String> ids) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new SyncBackpackSupportMessage(ids));
    }

    private static void handleToggle(ServerPlayer player, String rawItemId) {
        ResourceLocation id = ResourceLocation.tryParse(rawItemId);
        if (id == null) {
            return;
        }
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null) {
            return;
        }
        String canonical = id.toString();
        if (BackpackUtil.matchesConfiguredPrefix(canonical)) {
            player.displayClientMessage(
                    Component.translatable("message.backpackinv.toggle.already_supported"), true);
            return;
        }

        CustomBackpackSavedData data = CustomBackpackSavedData.get(player.serverLevel());
        boolean added;
        if (data.contains(canonical)) {
            data.remove(canonical);
            added = false;
        } else {
            if (!data.add(canonical)) {
                player.displayClientMessage(
                        Component.translatable("message.backpackinv.toggle.limit"), true);
                return;
            }
            added = true;
        }

        data.setDirty();
        CustomBackpackSupport.replaceAll(data.getIds());
        syncToAll(data.getIds());

        Component itemName = new ItemStack(item).getHoverName();
        player.displayClientMessage(Component.translatable(
                added ? "message.backpackinv.toggle.added" : "message.backpackinv.toggle.removed",
                itemName), true);
    }

    public record ToggleBackpackSupportMessage(String itemId) {
        public static void encode(ToggleBackpackSupportMessage message, FriendlyByteBuf buffer) {
            buffer.writeUtf(message.itemId(), 256);
        }

        public static ToggleBackpackSupportMessage decode(FriendlyByteBuf buffer) {
            return new ToggleBackpackSupportMessage(buffer.readUtf(256));
        }

        public static void handle(ToggleBackpackSupportMessage message,
                Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            if (context.getDirection().getReceptionSide().isServer()) {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    context.enqueueWork(() -> handleToggle(player, message.itemId()));
                }
            }
            context.setPacketHandled(true);
        }
    }

    public record SyncBackpackSupportMessage(List<String> itemIds) {
        public static void encode(SyncBackpackSupportMessage message, FriendlyByteBuf buffer) {
            List<String> ids = message.itemIds();
            buffer.writeInt(ids.size());
            for (String id : ids) {
                buffer.writeUtf(id, 256);
            }
        }

        public static SyncBackpackSupportMessage decode(FriendlyByteBuf buffer) {
            int count = buffer.readInt();
            int toRead = Math.min(Math.max(count, 0), CustomBackpackSavedData.MAX_ENTRIES);
            List<String> ids = new ArrayList<>(toRead);
            for (int i = 0; i < toRead; i++) {
                ids.add(buffer.readUtf(256));
            }
            return new SyncBackpackSupportMessage(ids);
        }

        public static void handle(SyncBackpackSupportMessage message,
                Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            if (context.getDirection().getReceptionSide().isClient()) {
                context.enqueueWork(() -> CustomBackpackSupport.replaceAll(message.itemIds()));
            }
            context.setPacketHandled(true);
        }
    }
}
