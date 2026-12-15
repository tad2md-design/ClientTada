package dev.tada.clienttada;

public enum ModuleCategory {
    HUD("HUD"),
    VISUAL("Visual"),
    UTILITY("Utility");

    private final String label;

    ModuleCategory(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
