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

        // A client-only zoom. The original FOV is restored when the module is
        // disabled or when the player leaves a world/server.
        int[] previousFov = {-1};
        int[] targetFov = {30};

        MODULES.add(new TadaModule(
                "Zoom",
                "Narrows your field of view while enabled.",
                ModuleCategory.VISUAL,
                "Zoom FOV",
                targetFov[0],
                30,
                70,
                5,
                value -> targetFov[0] = value,
                minecraft -> {
                    if (minecraft.player == null) {
                        if (previousFov[0] >= 0) {
                            minecraft.options.fov().set(previousFov[0]);
                            previousFov[0] = -1;
                        }
                        return;
                    }
                    if (previousFov[0] < 0) {
                        previousFov[0] = minecraft.options.fov().get();
                    }
                    if (minecraft.options.fov().get() != targetFov[0]) {
                        minecraft.options.fov().set(targetFov[0]);
                    }
                },
                null,
                minecraft -> {
                    if (previousFov[0] >= 0) {
                        minecraft.options.fov().set(previousFov[0]);
                        previousFov[0] = -1;
                    }
                }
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
