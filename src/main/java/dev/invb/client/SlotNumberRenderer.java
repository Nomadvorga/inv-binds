package dev.invb.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.slot.Slot;

public final class SlotNumberRenderer {
    private SlotNumberRenderer() {
    }

    public static void draw(DrawContext context, Slot slot) {
        if (!InvBindsClient.shouldShowSlotNumbers()) {
            return;
        }

        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        String number = Integer.toString(slot.id);
        int textWidth = textRenderer.getWidth(number);
        int textX = slot.x + 8 - textWidth / 2;
        int textY = slot.y + 4;

        context.fill(textX - 1, textY - 1, textX + textWidth + 1, textY + 9, 0xA0000000);
        context.drawTextWithShadow(textRenderer, number, textX, textY, 0xFFFFFFFF);
    }

    public static void drawSlots(DrawContext context, Iterable<Slot> slots) {
        if (!InvBindsClient.shouldShowSlotNumbers()) {
            return;
        }

        for (Slot slot : slots) {
            if (slot.isEnabled()) {
                draw(context, slot);
            }
        }
    }
}
