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
    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 230;
    private static final int SIDEBAR_WIDTH = 86;
    private static final int HEADER_HEIGHT = 24;
    private static final int CATEGORY_ROW_HEIGHT = 20;
    private static final int MODULE_ROW_HEIGHT = 23;

    private ModuleCategory selectedCategory = null;
    private String search = "";
    private boolean searchFocused;
    private int scrollOffset;
    private TadaModule settingsModule;

    public ClickGuiScreen() {
        super(Component.literal("Tada Client"));
    }

    private int panelWidth() {
        return Math.max(1, Math.min(PANEL_WIDTH, this.width - 8));
    }

    private int panelHeight() {
        return Math.max(1, Math.min(PANEL_HEIGHT, this.height - 8));
    }

    private int sidebarWidth() {
        return Math.min(SIDEBAR_WIDTH, Math.max(1, panelWidth() / 3));
    }

    private int panelX() {
        return Math.max(0, (this.width - panelWidth()) / 2);
    }

    private int panelY() {
        return Math.max(0, (this.height - panelHeight()) / 2);
    }

    private List<TadaModule> visibleModules() {
        return ModuleManager.filtered(selectedCategory, search);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int x = panelX();
        int y = panelY();
        int w = panelWidth();
        int h = panelHeight();
        int side = sidebarWidth();
        int contentX = x + side + 8;
        int contentRight = x + w - 8;

        graphics.fill(0, 0, this.width, this.height, 0x88030810);
        graphics.fill(x, y, x + w, y + h, 0xFF101827);
        graphics.fill(x, y, x + w, y + HEADER_HEIGHT, 0xFF19263A);
        graphics.text(this.font, "TADA CLIENT", x + 8, y + 8, 0xFFFFFFFF, true);
        graphics.text(this.font, "RShift / Esc", x + w - 76, y + 8, 0xFF9FB2CC, false);

        graphics.text(this.font, "CATEGORY", x + 7, y + 32, 0xFF7D91AE, true);
        int categoryY = y + 45;
        drawCategory(graphics, x, side, categoryY, "All", selectedCategory == null);
        ModuleCategory[] categories = ModuleCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int rowY = categoryY + 19 + i * CATEGORY_ROW_HEIGHT;
            drawCategory(graphics, x, side, rowY, categories[i].label(),
                    categories[i] == selectedCategory);
        }

        graphics.fill(contentX, y + 30, contentRight, y + 49,
                searchFocused ? 0xFF172E49 : 0xFF09111E);
        graphics.text(this.font, search.isEmpty() ? "Search modules..." : search,
                contentX + 6, y + 36, 0xFFB8C7DB, false);

        if (settingsModule != null) {
            renderSettings(graphics, contentX, contentRight, y, h);
        } else {
            renderModuleList(graphics, contentX, contentRight, y, h);
        }
    }

    private void drawCategory(GuiGraphicsExtractor graphics, int x, int side, int rowY,
                              String label, boolean selected) {
        int left = x + 4;
        int right = x + side - 3;
        graphics.fill(left, rowY, right, rowY + 16,
                selected ? 0xFF24446B : 0xFF162235);
        graphics.text(this.font, label, left + 6, rowY + 5,
                selected ? 0xFFFFFFFF : 0xFFB8C7DB, false);
    }

    private void renderModuleList(GuiGraphicsExtractor graphics, int contentX, int contentRight,
                                  int y, int h) {
        graphics.text(this.font,
                (selectedCategory == null ? "ALL" : selectedCategory.label()).toUpperCase() + " MODULES",
                contentX, y + 56, 0xFF7D91AE, true);

        List<TadaModule> modules = visibleModules();
        int rowStart = y + 70;
        int visibleRows = Math.max(0, Math.min(modules.size() - scrollOffset,
                Math.max(0, (h - 92) / MODULE_ROW_HEIGHT)));

        if (modules.isEmpty()) {
            graphics.text(this.font, "No modules match this search.",
                    contentX, rowStart + 7, 0xFFB8C7DB, false);
        } else if (visibleRows == 0) {
            graphics.text(this.font, "Use UP / DOWN to scroll.",
                    contentX, rowStart + 7, 0xFFB8C7DB, false);
        }

        for (int i = 0; i < visibleRows; i++) {
            TadaModule module = modules.get(scrollOffset + i);
            int rowY = rowStart + i * MODULE_ROW_HEIGHT;
            graphics.fill(contentX, rowY, contentRight, rowY + 19, 0xFF182438);
            graphics.text(this.font, module.name(), contentX + 6, rowY + 6,
                    0xFFFFFFFF, true);

            int toggleLeft = contentRight - 39;
            if (module.hasSettings()) {
                int settingsLeft = contentRight - 83;
                graphics.fill(settingsLeft, rowY + 2, toggleLeft - 4, rowY + 17, 0xFF35465D);
                graphics.text(this.font, "SET", settingsLeft + 5, rowY + 6,
                        0xFFFFFFFF, true);
            }

            graphics.fill(toggleLeft, rowY + 2, contentRight - 3, rowY + 17,
                    module.isEnabled() ? 0xFF237B62 : 0xFF39465A);
            graphics.text(this.font, module.isEnabled() ? "ON" : "OFF",
                    toggleLeft + 5, rowY + 6, 0xFFFFFFFF, true);
        }

        graphics.text(this.font, "Enabled modules: " + enabledCount(),
                contentX, y + h - 13, 0xFF7086A5, false);
    }

    private void renderSettings(GuiGraphicsExtractor graphics, int contentX, int contentRight,
                                int y, int h) {
        graphics.text(this.font, "MODULE SETTINGS", contentX, y + 58, 0xFF7D91AE, true);
        graphics.text(this.font, settingsModule.name(), contentX, y + 78, 0xFFFFFFFF, true);
        graphics.text(this.font, settingsModule.description(), contentX, y + 96,
                0xFFB8C7DB, false);

        int controlY = y + 125;
        graphics.text(this.font, settingsModule.settingLabel(), contentX, controlY + 5,
                0xFFB8C7DB, false);

        int minusLeft = contentRight - 92;
        int valueLeft = contentRight - 62;
        int plusLeft = contentRight - 28;
        graphics.fill(minusLeft, controlY, minusLeft + 22, controlY + 19, 0xFF35465D);
        graphics.text(this.font, "-", minusLeft + 8, controlY + 6, 0xFFFFFFFF, true);
        graphics.text(this.font, String.valueOf(settingsModule.settingValue()),
                valueLeft, controlY + 6, 0xFFFFFFFF, true);
        graphics.fill(plusLeft, controlY, plusLeft + 22, controlY + 19, 0xFF35465D);
        graphics.text(this.font, "+", plusLeft + 7, controlY + 6, 0xFFFFFFFF, true);

        graphics.text(this.font, "Click - or + to change the value.",
                contentX, controlY + 30, 0xFF7086A5, false);
        graphics.text(this.font, "Back", contentX, y + h - 14, 0xFF9FB2CC, true);
    }

    private int enabledCount() {
        int count = 0;
        for (TadaModule module : ModuleManager.all()) {
            if (module.isEnabled()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            double mouseX = event.x();
            double mouseY = event.y();
            int x = panelX();
            int y = panelY();
            int side = sidebarWidth();
            int categoryY = y + 45;

            int contentX = x + side + 8;
            int contentRight = x + panelWidth() - 8;

            if (mouseX >= contentX && mouseX <= contentRight
                    && mouseY >= y + 30 && mouseY <= y + 49) {
                searchFocused = true;
                settingsModule = null;
                return true;
            }

            if (settingsModule != null) {
                int controlY = y + 125;
                int minusLeft = contentRight - 92;
                int plusLeft = contentRight - 28;
                if (mouseY >= controlY && mouseY <= controlY + 19) {
                    if (mouseX >= minusLeft && mouseX <= minusLeft + 22) {
                        settingsModule.adjustSetting(-1);
                        return true;
                    }
                    if (mouseX >= plusLeft && mouseX <= plusLeft + 22) {
                        settingsModule.adjustSetting(1);
                        return true;
                    }
                }
                if (mouseX >= contentX && mouseX <= contentRight
                        && mouseY >= y + panelHeight() - 23) {
                    settingsModule = null;
                    return true;
                }
                return true;
            }

            if (mouseX >= x + 4 && mouseX <= x + side - 3
                    && mouseY >= categoryY && mouseY <= categoryY + 16) {
                selectedCategory = null;
                scrollOffset = 0;
                searchFocused = false;
                return true;
            }

            ModuleCategory[] categories = ModuleCategory.values();
            for (int i = 0; i < categories.length; i++) {
                int rowY = categoryY + 19 + i * CATEGORY_ROW_HEIGHT;
                if (mouseX >= x + 4 && mouseX <= x + side - 3
                        && mouseY >= rowY && mouseY <= rowY + 16) {
                    selectedCategory = categories[i];
                    scrollOffset = 0;
                    searchFocused = false;
                    return true;
                }
            }

            List<TadaModule> modules = visibleModules();
            int rowStart = y + 70;
            int visibleRows = Math.max(0, Math.min(modules.size() - scrollOffset,
                    Math.max(0, (panelHeight() - 92) / MODULE_ROW_HEIGHT)));
            for (int i = 0; i < visibleRows; i++) {
                TadaModule module = modules.get(scrollOffset + i);
                int rowY = rowStart + i * MODULE_ROW_HEIGHT;
                if (mouseX >= contentX && mouseX <= contentRight
                        && mouseY >= rowY && mouseY <= rowY + 19) {
                    int toggleLeft = contentRight - 39;
                    if (module.hasSettings() && mouseX >= contentRight - 83
                            && mouseX < toggleLeft - 4) {
                        settingsModule = module;
                        searchFocused = false;
                    } else if (mouseX >= toggleLeft) {
                        module.toggle(Minecraft.getInstance());
                        searchFocused = false;
                    } else {
                        module.toggle(Minecraft.getInstance());
                        searchFocused = false;
                    }
                    return true;
                }
            }
            searchFocused = false;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (searchFocused && event.isAllowedChatCharacter()) {
            search += event.codepointAsString();
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.keycode();
        if (keyCode == InputConstants.KEY_ESCAPE) {
            if (settingsModule != null) {
                settingsModule = null;
            } else {
                onClose();
            }
            return true;
        }
        if (keyCode == InputConstants.KEY_RSHIFT) {
            onClose();
            return true;
        }
        if (searchFocused && keyCode == InputConstants.KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scrollOffset = 0;
            return true;
        }
        if (searchFocused && keyCode == InputConstants.KEY_DELETE) {
            search = "";
            scrollOffset = 0;
            return true;
        }
        if (!searchFocused && settingsModule == null
                && (keyCode == InputConstants.KEY_UP || keyCode == InputConstants.KEY_DOWN)) {
            int maxOffset = Math.max(0, visibleModules().size()
                    - Math.max(1, (panelHeight() - 92) / MODULE_ROW_HEIGHT));
            scrollOffset = Math.max(0, Math.min(maxOffset,
                    scrollOffset + (keyCode == InputConstants.KEY_DOWN ? 1 : -1)));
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
