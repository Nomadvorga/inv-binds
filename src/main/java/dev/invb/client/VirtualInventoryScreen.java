package dev.invb.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerEntity;

/**
 * A real player inventory screen with deliberately empty rendering.
 *
 * Keeping an InventoryScreen installed makes vanilla suppress movement and
 * gives inventory SWAP packets the exact same context as a manually opened
 * inventory, while the empty render method prevents a one-frame GUI flash.
 */
final class VirtualInventoryScreen extends InventoryScreen {
    VirtualInventoryScreen(PlayerEntity player) {
        super(player);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        // Intentionally invisible.
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        // Screen#renderWithTooltip calls this separately before render().
    }
}
