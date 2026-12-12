package dev.jay.phone.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The phone's home screen with its app buttons. */
public class HomeScreen extends Screen {
    private static final int PHONE_WIDTH = 140;
    private static final int PHONE_HEIGHT = 220;

    private boolean browserMissing;

    public HomeScreen() {
        super(Component.literal("Jay's Phone"));
    }

    @Override
    protected void init() {
        int x = (width - PHONE_WIDTH) / 2 + 15;
        int y = (height - PHONE_HEIGHT) / 2 + 50;
        addApp("▶ YouTube", "https://m.youtube.com", x, y);
        addApp("♪ TikTok", "https://www.tiktok.com", x, y + 30);
        addApp("G  Google", "https://www.google.com", x, y + 60);
    }

    private void addApp(String name, String url, int x, int y) {
        addRenderableWidget(Button.builder(Component.literal(name), button -> open(url))
                .bounds(x, y, PHONE_WIDTH - 30, 24)
                .build());
    }

    private void open(String url) {
        if (FabricLoader.getInstance().isModLoaded("mcef-modern")) {
            minecraft.setScreen(new BrowserScreen(this, url));
        } else {
            browserMissing = true;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = (width - PHONE_WIDTH) / 2;
        int top = (height - PHONE_HEIGHT) / 2;
        graphics.fill(left - 4, top - 4, left + PHONE_WIDTH + 4, top + PHONE_HEIGHT + 4, 0xFF101010);
        graphics.fill(left, top, left + PHONE_WIDTH, top + PHONE_HEIGHT, 0xFF243B55);
        graphics.drawCenteredString(font, title, width / 2, top + 20, 0xFFFFFFFF);
        if (browserMissing) {
            graphics.drawCenteredString(font, "Install MCEF Modern", width / 2, top + PHONE_HEIGHT - 30, 0xFFFF7777);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
