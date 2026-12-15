package dev.tada.clienttada;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class TadaClient implements ClientModInitializer {
    public static final String MOD_ID = "clienttada";

    private boolean shiftWasDown;

    @Override
    public void onInitializeClient() {
        ModuleManager.registerDefaults();

        // Poll both Shift keys directly to avoid key-mapping conflicts.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean shiftDown = GLFW.glfwGetKey(
                    client.getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT
            ) == GLFW.GLFW_PRESS || GLFW.glfwGetKey(
                    client.getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT
            ) == GLFW.GLFW_PRESS;

            if (shiftDown && !shiftWasDown && client.screen == null) {
                client.gui.setScreen(new ClickGuiScreen());
            }
            shiftWasDown = shiftDown;

            ModuleManager.tick(client);
        });
    }
}
