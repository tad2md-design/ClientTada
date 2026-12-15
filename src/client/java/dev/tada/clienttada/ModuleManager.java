package dev.tada.clienttada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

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
                "Shows your current X, Y and Z coordinates.",
                ModuleCategory.HUD,
                false,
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
                "FPS Counter",
                "Shows the current Minecraft frame rate.",
                ModuleCategory.HUD,
                false,
                null,
                (minecraft, graphics) -> graphics.text(
                        minecraft.font,
                        "FPS: " + minecraft.getFps(),
                        8,
                        21,
                        0xFFFFFFFF,
                        true
                ),
                null
        ));

        MODULES.add(new TadaModule(
                "Day Counter",
                "Displays the current day number in the world.",
                ModuleCategory.HUD,
                false,
                null,
                (minecraft, graphics) -> {
                    if (minecraft.level != null) {
                        long day = Math.floorDiv(minecraft.level.getDayTime(), 24000L) + 1L;
                        graphics.text(minecraft.font, "Day: " + day, 8, 34, 0xFFFFFFFF, true);
                    }
                },
                null
        ));

        MODULES.add(new TadaModule(
                "World Clock",
                "Displays the in-game time as HH:MM.",
                ModuleCategory.HUD,
                false,
                null,
                (minecraft, graphics) -> {
                    if (minecraft.level != null) {
                        long time = Math.floorMod(minecraft.level.getDayTime(), 24000L);
                        long minutes = time * 60L / 1000L;
                        String clock = String.format(Locale.ROOT, "%02d:%02d",
                                (minutes / 60L) % 24L, minutes % 60L);
                        graphics.text(minecraft.font, "World time: " + clock, 8, 47, 0xFFFFFFFF, true);
                    }
                },
                null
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
