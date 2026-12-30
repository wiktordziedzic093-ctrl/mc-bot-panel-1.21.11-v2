package com.example.botpanel.gui;

import com.example.botpanel.state.BotManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class BotPanelScreen extends Screen {
    private final BotManager manager;
    private int tab = 0;
    private TextFieldWidget cooldownField;
    private TextFieldWidget newZoneField;

    public BotPanelScreen(BotManager manager) {
        super(Text.literal("Bot Panel"));
        this.manager = manager;
    }

    @Override
    protected void init() {
        int x = 16;
        int y = 16;

        addDrawableChild(ButtonWidget.builder(Text.literal("Boty & Terminal"), b -> { tab = 0; rebuildWidgets(); })
                .dimensions(x, y, 120, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Ustawienia"), b -> { tab = 1; rebuildWidgets(); })
                .dimensions(x + 126, y, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Obszary"), b -> { tab = 2; rebuildWidgets(); })
                .dimensions(x + 232, y, 100, 20).build());

        if (tab == 0) {
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(manager.isRunning() ? "STOP" : "START"),
                    b -> { manager.toggle(); rebuildWidgets(); }
            ).dimensions(x, y + 32, 90, 20).build());
        } else if (tab == 1) {
            cooldownField = new TextFieldWidget(textRenderer, x, y + 48, 120, 20, Text.literal("Cooldown"));
            cooldownField.setText(String.valueOf(manager.getConfig().rocketCooldownMs));
            addDrawableChild(cooldownField);

            addDrawableChild(ButtonWidget.builder(Text.literal("Zapisz JSON"), b -> {
                try {
                    manager.getConfig().rocketCooldownMs = Integer.parseInt(cooldownField.getText().trim());
                } catch (NumberFormatException ignored) {}
                manager.getConfig().save();
                manager.log("Zapisano konfiguracje.");
            }).dimensions(x + 130, y + 48, 100, 20).build());
        } else if (tab == 2) {
            newZoneField = new TextFieldWidget(textRenderer, x, y + 48, 180, 20, Text.literal("Nowy obszar"));
            addDrawableChild(newZoneField);

            addDrawableChild(ButtonWidget.builder(Text.literal("Dodaj"), b -> {
                String name = newZoneField.getText().trim();
                if (!name.isEmpty()) {
                    manager.getConfig().zones.add(name);
                    manager.getConfig().save();
                    newZoneField.setText("");
                }
            }).dimensions(x + 188, y + 48, 70, 20).build());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xCC0B0F17);
        super.render(context, mouseX, mouseY, delta);

        int x = 16;
        int y = 90;
        context.drawText(textRenderer, "Status: " + manager.getState().name(), x, 46, 0xFF38BDF8, false);

        if (tab == 0) {
            int lineY = y;
            for (String line : manager.getLogs()) {
                if (lineY > height - 20) break;
                context.drawText(textRenderer, line, x, lineY, 0xFFE2E8F0, false);
                lineY += 12;
            }
        } else if (tab == 2) {
            int lineY = y;
            for (String zone : manager.getConfig().zones) {
                if (lineY > height - 20) break;
                context.drawText(textRenderer, "- " + zone, x, lineY, 0xFFCBD5E1, false);
                lineY += 12;
            }
        }
    }
}
