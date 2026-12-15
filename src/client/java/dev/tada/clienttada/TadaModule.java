package dev.tada.clienttada;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A toggleable Tada Client module with an optional integer setting. */
public final class TadaModule {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final Consumer<Minecraft> tickAction;
    private final BiConsumer<Minecraft, GuiGraphicsExtractor> renderAction;
    private final Consumer<Minecraft> disableAction;
    private final String settingLabel;
    private final int settingMin;
    private final int settingMax;
    private final int settingStep;
    private final IntConsumer settingChanged;

    private int settingValue;
    private boolean enabled;

    public TadaModule(
            String name,
            String description,
            ModuleCategory category,
            Consumer<Minecraft> tickAction,
            BiConsumer<Minecraft, GuiGraphicsExtractor> renderAction,
            Consumer<Minecraft> disableAction
    ) {
        this(name, description, category, null, 0, 0, 0, 0, null,
                tickAction, renderAction, disableAction);
    }

    public TadaModule(
            String name,
            String description,
            ModuleCategory category,
            String settingLabel,
            int initialSetting,
            int settingMin,
            int settingMax,
            int settingStep,
            IntConsumer settingChanged,
            Consumer<Minecraft> tickAction,
            BiConsumer<Minecraft, GuiGraphicsExtractor> renderAction,
            Consumer<Minecraft> disableAction
    ) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.settingLabel = settingLabel;
        this.settingMin = settingMin;
        this.settingMax = settingMax;
        this.settingStep = Math.max(1, settingStep);
        this.settingChanged = settingChanged;
        this.settingValue = Math.max(settingMin, Math.min(settingMax, initialSetting));
        this.tickAction = tickAction;
        this.renderAction = renderAction;
        this.disableAction = disableAction;
    }

    public String name() { return name; }
    public String description() { return description; }
    public ModuleCategory category() { return category; }
    public boolean hasSettings() { return settingChanged != null; }
    public String settingLabel() { return settingLabel == null ? "Setting" : settingLabel; }
    public int settingValue() { return settingValue; }

    public void adjustSetting(int direction) {
        if (!hasSettings() || direction == 0) {
            return;
        }
        int next = settingValue + Integer.signum(direction) * settingStep;
        settingValue = Math.max(settingMin, Math.min(settingMax, next));
        settingChanged.accept(settingValue);
    }

    public boolean isEnabled() { return enabled; }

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
