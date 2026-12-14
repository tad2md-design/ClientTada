package dev.tada.clienttada;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class TadaModule {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final Consumer<Minecraft> tickAction;
    private final BiConsumer<Minecraft, GuiGraphicsExtractor> renderAction;
    private final Consumer<Minecraft> disableAction;
    private boolean enabled;

    public TadaModule(
            String name,
            String description,
            ModuleCategory category,
            Consumer<Minecraft> tickAction,
            BiConsumer<Minecraft, GuiGraphicsExtractor> renderAction,
            Consumer<Minecraft> disableAction
    ) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.tickAction = tickAction;
        this.renderAction = renderAction;
        this.disableAction = disableAction;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public ModuleCategory category() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void toggle(Minecraft minecraft) {
        setEnabled(!enabled, minecraft);
    }

    public void setEnabled(boolean enabled, Minecraft minecraft) {
        if (this.enabled == enabled) {
            return;
        }

        this.enabled = enabled;
        if (!enabled && disableAction != null) {
            disableAction.accept(minecraft);
        }
    }

    public void tick(Minecraft minecraft) {
        if (enabled && tickAction != null) {
            tickAction.accept(minecraft);
        }
    }

    public void render(Minecraft minecraft, GuiGraphicsExtractor graphics) {
        if (enabled && renderAction != null) {
            renderAction.accept(minecraft, graphics);
        }
    }
}
