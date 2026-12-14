package dev.tada.clienttada;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.phys.HitResult;

public final class ModuleManager {
    private static final List<TadaModule> MODULES = new ArrayList<>();
    private static boolean initialized;

    private ModuleManager() {
    }

    public static void registerDefaults() {
        if (initialized) {
            return;
        }
        initialized = true;

        MODULES.add(new TadaModule(
                "Coordinates HUD",
                "Shows your XYZ coordinates in the top-left corner.",
                ModuleCategory.HUD,
                null,
                (minecraft, graphics) -> {
                    if (minecraft.player != null) {
                        String text = String.format(
                                Locale.ROOT,
                                "XYZ: %.1f  %.1f  %.1f",
                                minecraft.player.getX(),
                                minecraft.player.getY(),
                                minecraft.player.getZ()
                        );
                        graphics.text(minecraft.font, text, 8, 8, 0xFFFFFFFF, true);
                    }
                },
                null
        ));

        MODULES.add(new TadaModule(
                "FPS HUD",
                "Shows the current client FPS.",
                ModuleCategory.HUD,
                null,
                (minecraft, graphics) -> graphics.text(
                        minecraft.font,
                        "FPS: " + minecraft.getFps(),
                        8,
                        20,
                        0xFF7DE3FF,
                        true
                ),
                null
        ));

        MODULES.add(new TadaModule(
                "Clock HUD",
                "Shows your local computer time.",
                ModuleCategory.HUD,
                null,
                (minecraft, graphics) -> graphics.text(
                        minecraft.font,
                        LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                        8,
                        32,
                        0xFFFFD166,
                        true
                ),
                null
        ));

        MODULES.add(new TadaModule(
                "Sprint Assist",
                "Automatically keeps sprint enabled while moving forward.",
                ModuleCategory.MOVEMENT,
                minecraft -> {
                    if (minecraft.player != null
                            && minecraft.options.keyUp.isDown()
                            && !minecraft.player.isCrouching()) {
                        minecraft.player.setSprinting(true);
                    }
                },
                null,
                null
        ));

        MODULES.add(new TadaModule(
                "Auto Clicker",
                "Holds attack in an integrated singleplayer world only.",
                ModuleCategory.COMBAT,
                minecraft -> {
                    if (minecraft.player != null
                            && minecraft.hasSingleplayerServer()
                            && minecraft.gui.screen() == null) {
                        minecraft.options.keyAttack.setDown(true);
                    }
                },
                null,
                minecraft -> minecraft.options.keyAttack.setDown(false)
        ));

        MODULES.add(new TadaModule(
                "Auto Mine",
                "Holds attack only while targeting a block; singleplayer only.",
                ModuleCategory.WORLD,
                minecraft -> {
                    boolean shouldMine = minecraft.player != null
                            && minecraft.hasSingleplayerServer()
                            && minecraft.gui.screen() == null
                            && minecraft.hitResult != null
                            && minecraft.hitResult.getType() == HitResult.Type.BLOCK;

                    minecraft.options.keyAttack.setDown(shouldMine);
                },
                null,
                minecraft -> minecraft.options.keyAttack.setDown(false)
        ));
    }

    public static List<TadaModule> all() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<TadaModule> filtered(ModuleCategory category, String query) {
        String normalized = query == null ? "" : query.toLowerCase(Locale.ROOT).trim();

        return MODULES.stream()
                .filter(module -> category == null || module.category() == category)
                .filter(module -> normalized.isEmpty()
                        || module.name().toLowerCase(Locale.ROOT).contains(normalized)
                        || module.description().toLowerCase(Locale.ROOT).contains(normalized))
                .collect(Collectors.toList());
    }

    public static void tick(Minecraft minecraft) {
        for (TadaModule module : MODULES) {
            module.tick(minecraft);
        }
    }

    public static void render(Minecraft minecraft, GuiGraphicsExtractor graphics) {
        for (TadaModule module : MODULES) {
            module.render(minecraft, graphics);
        }
    }

    public static int implementedCount() {
        return MODULES.size();
    }
}
