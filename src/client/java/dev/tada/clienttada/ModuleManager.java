package dev.tada.clienttada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.BlockItem;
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
                "Auto Eat",
                "Uses food in your main hand when hunger is low; singleplayer only.",
                ModuleCategory.PLAYER,
                minecraft -> {
                    boolean shouldEat = minecraft.player != null
                            && minecraft.hasSingleplayerServer()
                            && minecraft.gui.screen() == null
                            && minecraft.player.getFoodData().getFoodLevel() <= 16
                            && minecraft.player.getMainHandItem().get(DataComponents.FOOD) != null;

                    minecraft.options.keyUse.setDown(shouldEat);
                },
                null,
                minecraft -> minecraft.options.keyUse.setDown(false)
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

        MODULES.add(new TadaModule(
                "Fast Place",
                "Repeats block use while aiming at a block; singleplayer only.",
                ModuleCategory.WORLD,
                minecraft -> {
                    boolean holdingBlock = minecraft.player != null
                            && minecraft.player.getMainHandItem().getItem() instanceof BlockItem;

                    boolean shouldPlace = holdingBlock
                            && minecraft.hasSingleplayerServer()
                            && minecraft.gui.screen() == null
                            && minecraft.hitResult != null
                            && minecraft.hitResult.getType() == HitResult.Type.BLOCK;

                    minecraft.options.keyUse.setDown(shouldPlace);
                },
                null,
                minecraft -> minecraft.options.keyUse.setDown(false)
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
                "Coordinates HUD",
                "Displays your XYZ coordinates.",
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
