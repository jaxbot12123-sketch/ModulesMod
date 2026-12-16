package com.cherryhud.module;

public class Module {
    public enum Category {
        HUD,
        VISUAL,
        UTILITY
    }

    private final String id;
    private final String name;
    private final Category category;
    private boolean enabled;

    public Module(String id, String name, Category category, boolean enabled) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.enabled = enabled;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }
}
