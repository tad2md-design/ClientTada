package dev.tada.clienttada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Central registry for Tada Client modules.
 * The unrelated HUD widgets (Coordinates, FPS, Day Counter and World Clock)
 * were removed as requested. Feature modules are registered here as they are
 * implemented; an empty registry is preferable to showing fake, non-working
 * toggles.
 */
public final class ModuleManager {
    private static final List<TadaModule> MODULES = new ArrayList<>();
    private static boolean initialized;

    private ModuleManager() {
    }

    public static void registerDefaults() {
        initialized = true;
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
