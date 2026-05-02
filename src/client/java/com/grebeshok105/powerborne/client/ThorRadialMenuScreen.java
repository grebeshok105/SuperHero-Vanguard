package com.grebeshok105.powerborne.client;

import com.grebeshok105.powerborne.thor.ThorAbility;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ThorRadialMenuScreen extends Screen {
    private static final int RADIUS = 54;
    private static final int ICON_SIZE = 24;
    private ThorAbility selected = ThorAbility.THROW_MJOLNIR;

    public ThorRadialMenuScreen() {
        super(Text.translatable("screen.powerborne.thor_radial_menu"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int centerX = width / 2;
        int centerY = height / 2;
        selected = selectedFromMouse(mouseX - centerX, mouseY - centerY);

        context.fill(0, 0, width, height, 0x66000000);
        context.fill(centerX - 46, centerY - 6, centerX + 46, centerY + 6, 0xCC0C1624);
        context.fill(centerX - 44, centerY - 4, centerX + 44, centerY + 4, 0xFF2E7DFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Lightning"), centerX, centerY + 12, 0xFFBBD8FF);

        ThorAbility[] abilities = ThorAbility.values();
        for (int i = 0; i < abilities.length; i++) {
            ThorAbility ability = abilities[i];
            double angle = -Math.PI / 2.0D + (Math.PI * 2.0D * i) / abilities.length;
            int x = centerX + (int) Math.round(Math.cos(angle) * RADIUS) - ICON_SIZE / 2;
            int y = centerY + (int) Math.round(Math.sin(angle) * RADIUS) - ICON_SIZE / 2;
            boolean isSelected = ability == selected;
            context.fill(x - 3, y - 3, x + ICON_SIZE + 3, y + ICON_SIZE + 3, isSelected ? 0xDD4FA3FF : 0xAA111827);
            context.drawTexture(ability.icon(), x, y, 0.0F, 0.0F, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
        }

        context.drawCenteredTextWithShadow(textRenderer, Text.translatable(selected.translationKey()), centerX, centerY + RADIUS + 28, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void close() {
        sendSelectedAbility();
    }

    public void release() {
        sendSelectedAbility();
    }

    private void sendSelectedAbility() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen == this) {
            client.setScreen(null);
        }
        ThorClientNetworking.sendAbility(selected);
    }

    private ThorAbility selectedFromMouse(double dx, double dy) {
        ThorAbility[] abilities = ThorAbility.values();
        if ((dx * dx) + (dy * dy) < 100.0D) {
            return selected;
        }
        double angle = Math.atan2(dy, dx) + Math.PI / 2.0D;
        if (angle < 0.0D) {
            angle += Math.PI * 2.0D;
        }
        int index = (int) Math.round(angle / (Math.PI * 2.0D) * abilities.length) % abilities.length;
        return abilities[index];
    }
}
