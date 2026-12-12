package dev.jay.phone.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2f;
import org.lwjgl.glfw.GLFW;

/** Shows a web page on the phone's screen. */
public class BrowserScreen extends Screen {
    /** Browser pixels per game GUI pixel. */
    private static final int SCALE = 2;
    private static final int BAR = 24;

    private final Screen parent;
    private final String url;
    private MCEFBrowser browser;
    private boolean wide;
    private boolean pressedOnPage;
    private int left;
    private int top;
    private int pageWidth;
    private int pageHeight;

    public BrowserScreen(Screen parent, String url) {
        super(Component.literal("Browser"));
        this.parent = parent;
        this.url = url;
        MCEFApi.initialize();
    }

    @Override
    protected void init() {
        pageHeight = height - BAR - 16;
        pageWidth = wide ? width - 20 : Math.min(width - 20, Math.max(180, pageHeight * 9 / 16));
        left = (width - pageWidth) / 2;
        top = 8;

        int y = top + pageHeight + 2;
        int x = width / 2 - 90;
        addButton("<", x, y, () -> { if (browser != null) browser.getCefBrowser().goBack(); });
        addButton("Reload", x + 46, y, () -> { if (browser != null) browser.getCefBrowser().reload(); });
        addButton("Rotate", x + 92, y, () -> { wide = !wide; rebuildWidgets(); });
        addButton("Home", x + 138, y, this::onClose);

        if (browser != null) {
            browser.resize(pageWidth * SCALE, pageHeight * SCALE);
        }
    }

    private void addButton(String label, int x, int y, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> action.run())
                .bounds(x, y, 42, 20)
                .build());
    }

    /** Starts the browser once it has finished loading, without freezing the game. */
    private void createBrowserWhenReady() {
        if (browser != null || !MCEFApi.initialize().getFuture().isDone()
                || MCEFApi.initialize().getFuture().isCompletedExceptionally()) {
            return;
        }
        browser = MCEFApi.getInstance().createBrowser(url, false);
        browser.resize(pageWidth * SCALE, pageHeight * SCALE);
        browser.setFocus(true);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        createBrowserWhenReady();
        graphics.fill(left - 4, top - 4, left + pageWidth + 4, top + pageHeight + 4, 0xFF101010);

        GpuTextureView texture = browser == null ? null : browser.getTextureView();
        if (texture != null) {
            graphics.guiRenderState.submitGuiElement(new BlitRenderState(
                    RenderPipelines.GUI_TEXTURED,
                    TextureSetup.singleTexture(texture, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)),
                    new Matrix3x2f(graphics.pose()),
                    left, top, left + pageWidth, top + pageHeight,
                    0.0F, 1.0F, 0.0F, 1.0F,
                    0xFFFFFFFF,
                    graphics.scissorStack.peek()));
            graphics.requestCursor(browser.getCursorType());
        } else {
            String status = MCEFApi.initialize().getFuture().isCompletedExceptionally()
                    ? "Browser failed to start" : "Loading browser...";
            graphics.drawCenteredString(font, status, width / 2, height / 2, 0xFFFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private boolean onPage(double x, double y) {
        return x >= left && x < left + pageWidth && y >= top && y < top + pageHeight;
    }

    private MouseButtonEvent toPage(MouseButtonEvent event) {
        return new MouseButtonEvent((event.x() - left) * SCALE, (event.y() - top) * SCALE, event.buttonInfo());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (browser != null && onPage(event.x(), event.y())) {
            pressedOnPage = true;
            browser.onMouseClicked(toPage(event), doubled);
            return true;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (browser != null && pressedOnPage) {
            pressedOnPage = false;
            browser.onMouseReleased(toPage(event));
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (browser != null) {
            browser.onMouseMoved((int) ((x - left) * SCALE), (int) ((y - top) * SCALE));
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (browser != null && onPage(x, y)) {
            browser.onMouseScrolled((int) ((x - left) * SCALE), (int) ((y - top) * SCALE), vertical);
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE || browser == null) {
            return super.keyPressed(event);
        }
        browser.onKeyPressed(event);
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (browser != null) {
            browser.onKeyReleased(event);
        }
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (browser != null) {
            browser.onCharTyped(event);
        }
        return true;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        if (browser != null) {
            browser.close();
            browser = null;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
