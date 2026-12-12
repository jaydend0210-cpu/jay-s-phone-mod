package dev.jay.phone.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jay.phone.JayPhone;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class JayPhoneClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        JayPhone.openPhone = () -> Minecraft.getInstance().setScreen(new HomeScreen());

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(JayPhone.MOD_ID, "phone"));
        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.jayphone.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.screen == null && client.player != null) {
                    JayPhone.openPhone.run();
                }
            }
        });
    }
}
