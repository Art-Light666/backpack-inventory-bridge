package com.backpackinv.client;

import com.backpackinv.BackpackInvMod;
import com.backpackinv.BackpackUtil;
import com.backpackinv.network.BackpackNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = BackpackInvMod.MODID,
        value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientKeyHandler {
    private ClientKeyHandler() {
    }

    @SubscribeEvent
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!KeyBindings.TOGGLE_CUSTOM_BACKPACK.isActiveAndMatches(
                InputConstants.Type.KEYSYM.getOrCreate(event.getKeyCode()))) {
            return;
        }
        handleScreen(event.getScreen());
    }

    private static void handleScreen(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) {
            message("message.backpackinv.toggle.hover_item");
            return;
        }
        Slot slot = containerScreen.getSlotUnderMouse();
        ItemStack stack = slot == null ? ItemStack.EMPTY : slot.getItem();
        if (stack.isEmpty()) {
            message("message.backpackinv.toggle.hover_item");
            return;
        }
        if (!BackpackUtil.exposesInventory(stack)) {
            message("message.backpackinv.toggle.not_container");
            return;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id != null) {
            BackpackNetwork.sendToggleToServer(id.toString());
        }
    }

    private static void message(String translationKey) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.translatable(translationKey), true);
        }
    }
}
