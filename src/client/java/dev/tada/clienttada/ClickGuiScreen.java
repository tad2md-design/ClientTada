package dev.tada.clienttada;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 620;
    private static final int PANEL_HEIGHT = 360;
    private static final int SIDEBAR_WIDTH = 142;
    private ModuleCategory selectedCategory = ModuleCategory.HUD;
    private String search = "";

    public ClickGuiScreen() {
        super(Component.literal("Tada Client"));
    }

    private int panelX() {
        return Math.max(8, (this.width - PANEL_WIDTH) / 2);
    }

    private int panelY() {
        return Math.max(8, (this.height - PANEL_HEIGHT) / 2);
    }

    private List<TadaModule> visibleModules() {
        return ModuleManager.filtered(selectedCategory, search);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int x = panelX();
        int y = panelY();

        graphics.fill(0, 0, this.width, this.height, 0x99050A12);
        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xFF101827);
        graphics.fill(x, y, x + PANEL_WIDTH, y + 44, 0xFF19263A);
        graphics.text(this.font, "TADA CLIENT", x + 18, y + 14, 0xFFFFFFFF, true);
        graphics.text(this.font, "Right Shift / Esc to close", x + 430, y + 16, 0xFF9FB2CC, true);

        graphics.fill(x + SIDEBAR_WIDTH + 12, y + 56, x + PANEL_WIDTH - 16, y + 82, 0xFF09111E);
        String searchLabel = search.isEmpty() ? "Search modules..." : "Search: " + search;
        graphics.text(this.font, searchLabel, x + SIDEBAR_WIDTH + 22, y + 65, 0xFFB8C7DB, false);

        graphics.text(this.font, "CATEGORIES", x + 16, y + 54, 0xFF7D91AE, true);
        ModuleCategory[] categories = ModuleCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int rowY = y + 76 + i * 32;
            boolean selected = categories[i] == selectedCategory;
            graphics.fill(x + 10, rowY, x + SIDEBAR_WIDTH, rowY + 27,
                    selected ? 0xFF24446B : 0xFF162235);
            graphics.text(this.font, categories[i].label(), x + 20, rowY + 8,
                    selected ? 0xFFFFFFFF : 0xFFB8C7DB, true);
        }

        graphics.text(this.font, selectedCategory.label() + " MODULES",
                x + SIDEBAR_WIDTH + 22, y + 94, 0xFF7D91AE, true);

        List<TadaModule> modules = visibleModules();
        if (modules.isEmpty()) {
            graphics.text(this.font, "No modules match this search.", x + SIDEBAR_WIDTH + 22,
                    y + 126, 0xFFB8C7DB, false);
        }

        int visibleRows = Math.min(modules.size(), 6);
        for (int i = 0; i < visibleRows; i++) {
            TadaModule module = modules.get(i);
            int rowY = y + 116 + i * 36;
            graphics.fill(x + SIDEBAR_WIDTH + 16, rowY, x + PANEL_WIDTH - 18, rowY + 31,
                    0xFF182438);
            graphics.text(this.font, module.name(), x + SIDEBAR_WIDTH + 27, rowY + 5,
                    0xFFFFFFFF, true);
            graphics.text(this.font, module.description(), x + SIDEBAR_WIDTH + 27, rowY + 18,
                    0xFF9FB2CC, false);
            graphics.fill(x + PANEL_WIDTH - 76, rowY + 8, x + PANEL_WIDTH - 32, rowY + 23,
                    module.isEnabled() ? 0xFF237B62 : 0xFF39465A);
            graphics.text(this.font, module.isEnabled() ? "ON" : "OFF",
                    x + PANEL_WIDTH - 67, rowY + 11,
                    0xFFFFFFFF, true);
            if (module.hasSettings()) {
                graphics.text(this.font, "SETTINGS", x + PANEL_WIDTH - 148, rowY + 11,
                        0xFFB8C7DB, true);
            }
        }

        graphics.text(this.font,
                "Click a module to toggle it  |  Type to search  |  Backspace to edit",
                x + 18, y + PANEL_HEIGHT - 22, 0xFF7086A5, false);
        graphics.text(this.font,
                ModuleManager.implementedCount() + " safe modules in this build",
                x + SIDEBAR_WIDTH + 22, y + PANEL_HEIGHT - 22, 0xFF7086A5, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            double mouseX = event.x();
            double mouseY = event.y();
            int x = panelX();
            int y = panelY();

            ModuleCategory[] categories = ModuleCategory.values();
            for (int i = 0; i < categories.length; i++) {
                int rowY = y + 76 + i * 32;
                if (mouseX >= x + 10 && mouseX <= x + SIDEBAR_WIDTH
                        && mouseY >= rowY && mouseY <= rowY + 27) {
                    selectedCategory = categories[i];
                    return true;
                }
            }

            List<TadaModule> modules = visibleModules();
            int visibleRows = Math.min(modules.size(), 6);
            for (int i = 0; i < visibleRows; i++) {
                int rowY = y + 116 + i * 36;
                if (mouseX >= x + SIDEBAR_WIDTH + 16 && mouseX <= x + PANEL_WIDTH - 18
                        && mouseY >= rowY && mouseY <= rowY + 31) {
                    modules.get(i).toggle(Minecraft.getInstance());
                    return true;
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (event.isAllowedChatCharacter()) {
            search += event.codepointAsString();
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.keycode();
        if (keyCode == InputConstants.KEY_ESCAPE || keyCode == InputConstants.KEY_RSHIFT) {
            onClose();
            return true;
        }
        if (keyCode == InputConstants.KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        if (keyCode == InputConstants.KEY_DELETE) {
            search = "";
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
