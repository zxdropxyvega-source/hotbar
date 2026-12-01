package com.ejemplo.autototemhotbar;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotemHotbarMod implements ClientModInitializer {

    private int lastWatchedSlot = -1;
    private boolean hadTotemInActiveSlot = false;
    private int cooldownTicks = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }

        if (client.player == null || client.interactionManager == null) {
            lastWatchedSlot = -1;
            hadTotemInActiveSlot = false;
            return;
        }

        if (client.currentScreen != null) {
            return;
        }

        int activeSlot = client.player.getInventory().selectedSlot;
        ItemStack activeStack = client.player.getInventory().getStack(activeSlot);
        boolean hasTotemNow = activeStack.isOf(Items.TOTEM_OF_UNDYING);

        // Si cambiaste de slot en la hotbar, sincronizamos el estado sin disparar intercambio
        if (activeSlot != lastWatchedSlot) {
            lastWatchedSlot = activeSlot;
            hadTotemInActiveSlot = hasTotemNow;
            return;
        }

        // El totem que estabas usando en tu mano activa acaba de consumirse
        if (hadTotemInActiveSlot && !hasTotemNow && cooldownTicks == 0) {
            int backupSlot = findHotbarTotemSlot(client, activeSlot);
            if (backupSlot != -1) {
                int containerSlotActive = 36 + activeSlot;
                client.interactionManager.clickSlot(
                    client.player.playerScreenHandler.syncId,
                    containerSlotActive,
                    backupSlot,
                    SlotActionType.SWAP,
                    client.player
                );
                cooldownTicks = 2;
            }
        }

        hadTotemInActiveSlot = client.player.getInventory().getStack(activeSlot).isOf(Items.TOTEM_OF_UNDYING);
    }

    private int findHotbarTotemSlot(MinecraftClient client, int excludeSlot) {
        for (int i = 0; i < 9; i++) {
            if (i == excludeSlot) {
                continue;
            }
            if (client.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                return i;
            }
        }
        return -1;
    }
}
