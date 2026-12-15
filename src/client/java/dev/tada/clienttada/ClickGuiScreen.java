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
    // About half the size of the first draft, with extra clamping for small windows.
    private static final int PANEL_WIDTH = 310;
    private static final int PANEL_HEIGHT = 180;
    private static final int SIDEBAR_WIDTH = 82;

    private ModuleCategory selectedCategory = ModuleCategory.HUD;
    private String search = "";

    public ClickGuiScreen() {
        super(Component.literal("Tada Client"));
    }

    private int panelWidth() {
        return Math.max(220, Math.min(PANEL_WIDTH, this.width - 12));
    }

    private int panelHeight() {
        return Math.max(140, Math.min(PANEL_HEIGHT, this.height - 12));
    }

    private int sidebarWidth() {
        return Math.min(SIDEBAR_WIDTH, panelWidth() / 3);
    }

    private int panelX() {
        return Math.max(6, (this.width - panelWidth()) / 2);
    }

    private int panelY() {
        return Math.max(6, (this.height - panelHeight()) / 2);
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
        int contentX = x + side + 10;

        graphics.fill(0, 0, this.width, this.height, 0x88030810);
        graphics.fill(x, y, x + w, y + h, 0xFF101827);
        graphics.fill(x, y, x + w, y + 25, 0xFF19263A);
        graphics.text(this.font, "TADA CLIENT", x + 9, y + 9, 0xFFFFFFFF, true);
        graphics.text(this.font, "RShift / Esc", x + w - 76, y + 9, 0xFF9FB2CC, false);

        graphics.text(this.font, "CATEGORY", x + 8, y + 34, 0xFF7D91AE, true);
        ModuleCategory[] categories = ModuleCategory.values();
        for (int i = 0; i < categories.length; i++) {
            int rowY = y + 48 + i * 23;
            boolean selected = categories[i] == selectedCategory;
            graphics.fill(x + 6, rowY, x + side - 4, rowY + 19,
                    selected ? 0xFF24446B : 0xFF162235);
            graphics.text(this.font, categories[i].label(), x + 11, rowY + 6,
                    selected ? 0xFFFFFFFF : 0xFFB8C7DB, false);
        }

        graphics.fill(contentX, y + 31, x + w - 9, y + 50, 0xFF09111E);
        String searchLabel = search.isEmpty() ? "Search..." : search;
        graphics.text(this.font, searchLabel, contentX + 6, y + 37, 0xFFB8C7DB, false);

        graphics.text(this.font, selectedCategory.label() + " MODULES",
                contentX, y + 57, 0xFF7D91AE, true);

        List<TadaModule> modules = visibleModules();
        int rowStart = y + 70;
        int rowHeight = 28;
        int visibleRows = Math.max(0, Math.min(modules.size(), (h - 94) / rowHeight));

        if (modules.isEmpty()) {
            graphics.text(this.font, "No modules here.", contentX, rowStart + 7,
                    0xFFB8C7DB, false);
        }

        for (int i = 0; i < visibleRows; i++) {
            TadaModule module = modules.get(i);
            int rowY = rowStart + i * rowHeight;
            graphics.fill(contentX, rowY, x + w - 9, rowY + 23, 0xFF182438);
            graphics.text(this.font, module.name(), contentX + 6, rowY + 8,
                    0xFFFFFFFF, true);

            int buttonLeft = x + w - 49;
            graphics.fill(buttonLeft, rowY + 4, x + w - 14, rowY + 19,
                    module.isEnabled() ? 0xFF237B62 : 0xFF39465A);
            graphics.text(this.font, module.isEnabled() ? "ON" : "OFF",
                    buttonLeft + 6, rowY + 8, 0xFFFFFFFF, true);
        }

        graphics.text(this.font, "Click row = ON / OFF",
                x + 9, y + h - 13, 0xFF7086A5, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            double mouseX = event.x();
            double mouseY = event.y();
            int x = panelX();
            int y = panelY();
            int side = sidebarWidth();

            ModuleCategory[] categories = ModuleCategory.values();
            for (int i = 0; i < categories.length; i++) {
                int rowY = y + 48 + i * 23;
                if (mouseX >= x + 6 && mouseX <= x + side - 4
                        && mouseY >= rowY && mouseY <= rowY + 19) {
                    selectedCategory = categories[i];
                    return true;
                }
            }

            List<TadaModule> modules = visibleModules();
            int rowStart = y + 70;
            int rowHeight = 28;
            int visibleRows = Math.max(0, Math.min(modules.size(),
                    (panelHeight() - 94) / rowHeight));
            for (int i = 0; i < visibleRows; i++) {
                int rowY = rowStart + i * rowHeight;
                if (mouseX >= x + side + 10 && mouseX <= x + panelWidth() - 9
                        && mouseY >= rowY && mouseY <= rowY + 23) {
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
