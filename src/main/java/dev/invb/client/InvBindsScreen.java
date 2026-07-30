package dev.invb.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

final class InvBindsScreen extends Screen {
    private final Screen parent;
    private final InvBindsConfig config;
    private final TextFieldWidget[] slotFields = new TextFieldWidget[InvBindsConfig.BIND_COUNT];
    private ButtonWidget slotNumbersButton;

    InvBindsScreen(Screen parent, InvBindsConfig config) {
        super(Text.translatable("screen.invb.title"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int firstY = height / 2 - 72;

        for (int i = 0; i < slotFields.length; i++) {
            int column = i / 5;
            int row = i % 5;
            int left = width / 2 - 105 + column * 130;
            TextFieldWidget field = new TextFieldWidget(textRenderer, left, firstY + row * 23, 80, 20,
                    Text.translatable("screen.invb.slot"));
            field.setText(Integer.toString(config.slot(i)));
            field.setMaxLength(3);
            slotFields[i] = addDrawableChild(field);
        }

        slotNumbersButton = addDrawableChild(ButtonWidget.builder(
                slotNumbersText(),
                button -> {
                    config.setShowSlotNumbers(!config.showSlotNumbers());
                    button.setMessage(slotNumbersText());
                }
        ).dimensions(width / 2 - 105, firstY + 119, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.invb.done"),
                button -> close()
        ).dimensions(width / 2 - 50, firstY + 143, 100, 20).build());
    }

    @Override
    public void render(DrawContext graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);

        int firstY = height / 2 - 72;
        graphics.drawCenteredTextWithShadow(textRenderer, title, width / 2, firstY - 24, 0xFFFFFF);
        for (int i = 0; i < slotFields.length; i++) {
            int column = i / 5;
            int row = i % 5;
            int labelX = width / 2 - 124 + column * 130;
            graphics.drawTextWithShadow(textRenderer, (i + 1) + ".", labelX, firstY + row * 23 + 6, 0xE0E0E0);
        }
        graphics.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.invb.slot_hint"),
                width / 2, firstY + 168, 0xA0A0A0);
        graphics.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.invb.keys_hint"),
                width / 2, firstY + 180, 0xA0A0A0);
    }

    @Override
    public void close() {
        for (int i = 0; i < slotFields.length; i++) {
            try {
                config.setSlot(i, Integer.parseInt(slotFields[i].getText().trim()));
            } catch (NumberFormatException ignored) {
                config.setSlot(i, InvBindsConfig.DISABLED_SLOT);
            }
        }
        config.save();
        InvBindsClient.applyConfig(config);
        MinecraftClient.getInstance().setScreen(parent);
    }

    private Text slotNumbersText() {
        return Text.translatable(config.showSlotNumbers()
                ? "screen.invb.slot_numbers_on"
                : "screen.invb.slot_numbers_off");
    }
}
