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
    // Compact layout: centered and capped to the available screen size.
    private static final int PANEL_WIDTH = 260;
    private static final int PANEL_HEIGHT = 164;
    private static final int SIDEBAR_WIDTH = 68;
    private static final int HEADER_HEIGHT = 22;
    private static final int CATEGORY_ROW_HEIGHT = 19;
    private static final int MODULE_ROW_HEIGHT = 23;

    private ModuleCategory selectedCategory = null; // null means All
    private String search = "";

    public ClickGuiScreen() {
        super(Component.literal("Tada Client"));
    }

    private int panelWidth() {
        return Math.max(180, Math.min(PANEL_WIDTH, this.width - 8));
    }

    private int panelHeight() {
        return Math.max(120, Math.min(PANEL_HEIGHT, this.height - 8));
    }

    private int sidebarWidth() {
        return Math.min(SIDEBAR_WIDTH, panelWidth() / 3);
    }

    private int panelX() {
        return Math.max(4, (this.width - panelWidth()) / 2);
    }

    private int panelY() {
        return Math.max(4, (this.height - panelHeight()) / 2);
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
        int contentX = x + side + 7;
        int contentRight = x + w - 7;

        graphics.fill(0, 0, this.width, this.height, 0x88030810);
        graphics.fill(x, y, x + w, y + h, 0xFF101827);
        graphics.fill(x, y, x + w, y + HEADER_HEIGHT, 0xFF19263A);
        graphics.text(this.font, "TADA", x + 7, y + 7, 0xFFFFFFFF, true);
        graphics.text(this.font, "RShift / Esc", x + w - 68, y + 7, 0xFF9FB2CC, false);

        graphics.text(this.font, "FILTER", x + 7, y + 28, 0xFF7D91AE, true);
        int categoryY = y + 40;
        graphics.fill(x + 4, categoryY, x + side - 3, categoryY + 16,
                selectedCategory == null ? 0xFF24446B : 0xFF162235);
        graphics.text(this.font, "All", x + 9, categoryY + 5,
                selectedCategory == null ? 0xFFFFFFFF : 0xFFB8C7DB, false);

        ModuleCategory[] categories = ModuleCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int rowY = categoryY + 19 + i * CATEGORY_ROW_HEIGHT;
            boolean selected = categories[i] == selectedCategory;
            graphics.fill(x + 4, rowY, x + side - 3, rowY + 16,
                    selected ? 0xFF24446B : 0xFF162235);
            graphics.text(this.font, categories[i].label(), x + 9, rowY + 5,
                    selected ? 0xFFFFFFFF : 0xFFB8C7DB, false);
        }

        graphics.fill(contentX, y + 28, contentRight, y + 45, 0xFF09111E);
        graphics.text(this.font, search.isEmpty() ? "Search..." : search,
                contentX + 5, y + 33, 0xFFB8C7DB, false);
        graphics.text(this.font, (selectedCategory == null ? "ALL" : selectedCategory.label()) + " MODULES",
                contentX, y + 51, 0xFF7D91AE, true);

        List<TadaModule> modules = visibleModules();
        int rowStart = y + 63;
        int availableHeight = h - 72;
        int visibleRows = Math.max(0, Math.min(modules.size(), availableHeight / MODULE_ROW_HEIGHT));

        if (modules.isEmpty()) {
            graphics.text(this.font, "No modules found.", contentX, rowStart + 5,
                    0xFFB8C7DB, false);
        }

        for (int i = 0; i < visibleRows; i++) {
            TadaModule module = modules.get(i);
            int rowY = rowStart + i * MODULE_ROW_HEIGHT;
            graphics.fill(contentX, rowY, contentRight, rowY + 19, 0xFF182438);
            graphics.text(this.font, module.name(), contentX + 5, rowY + 6,
                    0xFFFFFFFF, true);

            int buttonLeft = contentRight - 34;
            graphics.fill(buttonLeft, rowY + 2, contentRight - 3, rowY + 17,
                    module.isEnabled() ? 0xFF237B62 : 0xFF39465A);
            graphics.text(this.font, module.isEnabled() ? "ON" : "OFF",
                    buttonLeft + 5, rowY + 6, 0xFFFFFFFF, true);
        }

        graphics.text(this.font, "Click a module to toggle",
                x + 7, y + h - 10, 0xFF7086A5, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            double mouseX = event.x();
            double mouseY = event.y();
            int x = panelX();
            int y = panelY();
            int side = sidebarWidth();
            int categoryY = y + 40;

            if (mouseX >= x + 4 && mouseX <= x + side - 3
                    && mouseY >= categoryY && mouseY <= categoryY + 16) {
                selectedCategory = null;
                return true;
            }

            ModuleCategory[] categories = ModuleCategory.values();
            for (int i = 0; i < categories.length; i++) {
                int rowY = categoryY + 19 + i * CATEGORY_ROW_HEIGHT;
                if (mouseX >= x + 4 && mouseX <= x + side - 3
                        && mouseY >= rowY && mouseY <= rowY + 16) {
                    selectedCategory = categories[i];
                    return true;
                }
            }

            List<TadaModule> modules = visibleModules();
            int contentX = x + side + 7;
            int contentRight = x + panelWidth() - 7;
            int rowStart = y + 63;
            int visibleRows = Math.max(0, Math.min(modules.size(),
                    (panelHeight() - 72) / MODULE_ROW_HEIGHT));
            for (int i = 0; i < visibleRows; i++) {
                int rowY = rowStart + i * MODULE_ROW_HEIGHT;
                if (mouseX >= contentX && mouseX <= contentRight
                        && mouseY >= rowY && mouseY <= rowY + 19) {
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
