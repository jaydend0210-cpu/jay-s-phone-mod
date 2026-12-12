package dev.jay.phone.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** The phone's home screen with its app icons. */
public class HomeScreen extends Screen {
    private static final int PHONE_WIDTH = 130;
    private static final int PHONE_HEIGHT = 224;
    private static final int ICON = 30;
    private static final int SPACING = 40;

    private record App(String name, String letter, int color, String url) {}

    private static final List<App> APPS = List.of(
            new App("YouTube", "Y", 0xFFD84343, "https://m.youtube.com"),
            new App("TikTok", "T", 0xFF26262E, "https://www.tiktok.com"),
            new App("Google", "G", 0xFF3F8F5A, "https://www.google.com"));

    private boolean browserMissing;

    public HomeScreen() {
        super(Component.literal("Jay's Phone"));
    }

    private int left() {
        return (width - PHONE_WIDTH) / 2;
    }

    private int top() {
        return (height - PHONE_HEIGHT) / 2;
    }

    private int iconX(int index) {
        return left() + 10 + (index % 3) * SPACING;
    }

    private int iconY(int index) {
        return top() + 34 + (index / 3) * (SPACING + 8);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = left();
        int top = top();
        // Body with cut corners, then the screen.
        graphics.fill(left - 5, top - 3, left + PHONE_WIDTH + 5, top + PHONE_HEIGHT + 3, 0xFF121216);
        graphics.fill(left - 3, top - 5, left + PHONE_WIDTH + 3, top + PHONE_HEIGHT + 5, 0xFF121216);
        graphics.fillGradient(left, top, left + PHONE_WIDTH, top + PHONE_HEIGHT, 0xFF3462A8, 0xFF1B2A4A);

        // Camera notch, clock and home bar.
        graphics.fill(width / 2 - 20, top, width / 2 + 20, top + 9, 0xFF121216);
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        graphics.drawString(font, time, left + 6, top + 6, 0xFFFFFFFF);
        graphics.fill(width / 2 - 24, top + PHONE_HEIGHT - 8, width / 2 + 24, top + PHONE_HEIGHT - 5, 0xFFE0E0E8);

        for (int i = 0; i < APPS.size(); i++) {
            App app = APPS.get(i);
            int x = iconX(i);
            int y = iconY(i);
            if (onIcon(i, mouseX, mouseY)) {
                graphics.fill(x - 2, y - 2, x + ICON + 2, y + ICON + 2, 0x88FFFFFF);
            }
            graphics.fill(x + 2, y, x + ICON - 2, y + ICON, app.color());
            graphics.fill(x, y + 2, x + ICON, y + ICON - 2, app.color());
            graphics.drawCenteredString(font, app.letter(), x + ICON / 2, y + ICON / 2 - 4, 0xFFFFFFFF);
            graphics.drawCenteredString(font, app.name(), x + ICON / 2, y + ICON + 4, 0xFFFFFFFF);
        }

        if (browserMissing) {
            graphics.drawCenteredString(font, "Install MCEF Modern", width / 2, top + PHONE_HEIGHT - 24, 0xFFFF9999);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private boolean onIcon(int index, double x, double y) {
        return x >= iconX(index) && x < iconX(index) + ICON && y >= iconY(index) && y < iconY(index) + ICON;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        for (int i = 0; i < APPS.size(); i++) {
            if (onIcon(i, event.x(), event.y())) {
                open(APPS.get(i).url());
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    private void open(String url) {
        if (FabricLoader.getInstance().isModLoaded("mcef-modern")) {
            minecraft.setScreen(new BrowserScreen(this, url));
        } else {
            browserMissing = true;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
