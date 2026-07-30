package dev.invb.client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

final class VersionBridge {
    private static final String CATEGORY = "key.category.invb";

    private VersionBridge() {
    }

    static KeyBinding registerKeyBinding(String translationKey, int defaultKey) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                defaultKey,
                CATEGORY
        ));
    }

    static int getSelectedSlot(ClientPlayerEntity player) {
        return player.getInventory().getSelectedSlot();
    }
}
