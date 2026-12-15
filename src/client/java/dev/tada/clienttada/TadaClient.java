package dev.tada.clienttada;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class TadaClient implements ClientModInitializer {
    public static final String MOD_ID = "clienttada";

    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main")
    );

    private static KeyMapping openGuiRightShift;
    private static KeyMapping openGuiLeftShift;

    @Override
    public void onInitializeClient() {
        ModuleManager.registerDefaults();

        openGuiRightShift = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.clienttada.open_gui",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT,
                KEY_CATEGORY
        ));
        openGuiLeftShift = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.clienttada.open_gui_left",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_LSHIFT,
                KEY_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean rightPressed = openGuiRightShift.consumeClick();
            boolean leftPressed = openGuiLeftShift.consumeClick();
            if ((rightPressed || leftPressed) && client.gui.screen() == null) {
                client.gui.setScreen(new ClickGuiScreen());
            }
            ModuleManager.tick(client);
        });
    }
}
