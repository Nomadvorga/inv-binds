package dev.invb.client.mixin;

import dev.invb.client.InvBindsClient;
import dev.invb.client.SlotNumberRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class SlotNumbersMixin {
    @Inject(method = "drawSlots", at = @At("TAIL"))
    private void invbinds$drawSlotNumbers(
            DrawContext context,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        if ((Object) this instanceof InventoryScreen && InvBindsClient.shouldShowSlotNumbers()) {
            context.createNewRootLayer();
            HandledScreen<?> screen = (HandledScreen<?>) (Object) this;
            SlotNumberRenderer.drawSlots(context, screen.getScreenHandler().slots);
        }
    }
}
