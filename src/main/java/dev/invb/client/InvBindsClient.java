package dev.invb.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public final class InvBindsClient implements ClientModInitializer {
    private static final long OPEN_DELAY_NANOS = 50_000_000L;
    private static final long RESTORE_DELAY_NANOS = 200_000_000L;
    private static final KeyBinding[] USE_SLOT_KEYS = new KeyBinding[InvBindsConfig.BIND_COUNT];
    private static InvBindsConfig config;
    private static KeyBinding settingsKey;
    private static PendingUse pendingUse;
    private static boolean virtualInventoryOpen;

    @Override
    public void onInitializeClient() {
        config = InvBindsConfig.load();
        for (int i = 0; i < USE_SLOT_KEYS.length; i++) {
            USE_SLOT_KEYS[i] = VersionBridge.registerKeyBinding(
                    "key.invb.use_slot_" + (i + 1),
                    GLFW.GLFW_KEY_UNKNOWN
            );
        }
        settingsKey = VersionBridge.registerKeyBinding(
                "key.invb.open_settings",
                GLFW.GLFW_KEY_O
        );
        ClientTickEvents.END_CLIENT_TICK.register(InvBindsClient::tick);
    }

    public static boolean isVirtualInventoryOpen() {
        return virtualInventoryOpen;
    }

    public static boolean shouldShowSlotNumbers() {
        return config != null && config.showSlotNumbers();
    }

    static void applyConfig(InvBindsConfig updatedConfig) {
        config = updatedConfig;
    }

    private static void tick(MinecraftClient client) {
        if (virtualInventoryOpen) {
            hideCursor(client);
        }
        progressUse(client);

        while (settingsKey.wasPressed()) {
            if (pendingUse == null && client.currentScreen == null) {
                client.setScreen(new InvBindsScreen(null, config));
            }
        }

        if (pendingUse != null) {
            return;
        }

        for (int i = 0; i < USE_SLOT_KEYS.length; i++) {
            while (USE_SLOT_KEYS[i].wasPressed()) {
                beginUse(client, config.slot(i));
            }
        }
    }

    private static void beginUse(MinecraftClient client, int sourceScreenSlot) {
        ClientPlayerEntity player = client.player;
        if (sourceScreenSlot == InvBindsConfig.DISABLED_SLOT || player == null
                || client.interactionManager == null || client.world == null || client.currentScreen != null) {
            return;
        }

        if (sourceScreenSlot == 45) {
            ItemStack offhand = player.getOffHandStack();
            if (offhand.isEmpty()) {
                showEmptySlot(player, sourceScreenSlot);
                return;
            }
            client.interactionManager.interactItem(player, Hand.OFF_HAND);
            return;
        }

        if (sourceScreenSlot < InvBindsConfig.MIN_SLOT || sourceScreenSlot > 44) {
            return;
        }

        ItemStack source = player.playerScreenHandler.getSlot(sourceScreenSlot).getStack();
        if (source.isEmpty()) {
            showEmptySlot(player, sourceScreenSlot);
            return;
        }

        int selectedSlot = VersionBridge.getSelectedSlot(player);
        int selectedScreenSlot = 36 + selectedSlot;
        openVirtualInventory(client, player);
        pendingUse = new PendingUse(
                sourceScreenSlot == selectedScreenSlot ? -1 : sourceScreenSlot,
                selectedSlot,
                UsePhase.OPENING,
                System.nanoTime()
        );
    }

    private static void progressUse(MinecraftClient client) {
        if (pendingUse == null) {
            return;
        }
        switch (pendingUse.phase) {
            case OPENING -> swapWhenInventoryReady(client);
            case USED -> restoreWhenReady(client);
        }
    }

    private static void swapWhenInventoryReady(MinecraftClient client) {
        if (System.nanoTime() - pendingUse.phaseStartedAtNanos < OPEN_DELAY_NANOS) {
            return;
        }

        ClientPlayerEntity player = client.player;
        if (!isVirtualInventoryReady(client, player)) {
            cancelUse(client);
            return;
        }

        if (pendingUse.sourceScreenSlot >= 0) {
            client.interactionManager.clickSlot(
                    player.playerScreenHandler.syncId,
                    pendingUse.sourceScreenSlot,
                    pendingUse.hotbarSlot,
                    SlotActionType.SWAP,
                    player
            );
        }
        client.interactionManager.interactItem(player, Hand.MAIN_HAND);
        pendingUse = new PendingUse(
                pendingUse.sourceScreenSlot,
                pendingUse.hotbarSlot,
                UsePhase.USED,
                System.nanoTime()
        );
    }

    private static void restoreWhenReady(MinecraftClient client) {
        if (System.nanoTime() - pendingUse.phaseStartedAtNanos < RESTORE_DELAY_NANOS) {
            return;
        }

        ClientPlayerEntity player = client.player;
        if (!isVirtualInventoryReady(client, player)) {
            cancelUse(client);
            return;
        }

        if (pendingUse.sourceScreenSlot >= 0) {
            client.interactionManager.clickSlot(
                    player.playerScreenHandler.syncId,
                    pendingUse.sourceScreenSlot,
                    pendingUse.hotbarSlot,
                    SlotActionType.SWAP,
                    player
            );
        }
        pendingUse = null;
        closeVirtualInventory(client);
    }

    private static boolean isVirtualInventoryReady(MinecraftClient client, ClientPlayerEntity player) {
        return player != null && client.interactionManager != null && client.world != null
                && virtualInventoryOpen && client.currentScreen instanceof InventoryScreen;
    }

    private static void cancelUse(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (pendingUse != null && pendingUse.phase != UsePhase.OPENING
                && pendingUse.sourceScreenSlot >= 0 && player != null && client.interactionManager != null) {
            client.interactionManager.clickSlot(
                    player.playerScreenHandler.syncId,
                    pendingUse.sourceScreenSlot,
                    pendingUse.hotbarSlot,
                    SlotActionType.SWAP,
                    player
            );
        }
        pendingUse = null;
        closeVirtualInventory(client);
    }

    private static void openVirtualInventory(MinecraftClient client, ClientPlayerEntity player) {
        virtualInventoryOpen = true;
        client.setScreen(new VirtualInventoryScreen(player));
        hideCursor(client);
    }

    private static void closeVirtualInventory(MinecraftClient client) {
        if (virtualInventoryOpen && client.currentScreen instanceof InventoryScreen) {
            client.setScreen(null);
            client.mouse.lockCursor();
        }
        virtualInventoryOpen = false;
    }

    private static void hideCursor(MinecraftClient client) {
        GLFW.glfwSetInputMode(
                client.getWindow().getHandle(),
                GLFW.GLFW_CURSOR,
                GLFW.GLFW_CURSOR_HIDDEN
        );
    }

    private static void showEmptySlot(ClientPlayerEntity player, int slot) {
        player.sendMessage(Text.literal("InvBinds: слот " + slot + " пуст"), true);
    }

    private enum UsePhase {
        OPENING,
        USED
    }

    private record PendingUse(
            int sourceScreenSlot,
            int hotbarSlot,
            UsePhase phase,
            long phaseStartedAtNanos
    ) {
    }
}
