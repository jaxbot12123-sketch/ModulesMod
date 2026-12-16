package com.cherryhud.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        registerAllModules();
    }

    private void registerAllModules() {
        add(new Module("inventory_hud", "Inventory hud", Module.Category.HUD, false));
        add(new Module("armor_hud", "Armor Hud", Module.Category.HUD, true));
        add(new Module("reach_display", "Reach display", Module.Category.HUD, false));
        add(new Module("keystrokes", "Keystrokes", Module.Category.HUD, true));
        add(new Module("cps_counter", "Cps counter", Module.Category.HUD, true));
        add(new Module("freelook", "Freelook", Module.Category.VISUAL, false));
        add(new Module("damage_tint", "Damage tint", Module.Category.VISUAL, true));
        add(new Module("appleskin", "Appleskin", Module.Category.HUD, true));
        add(new Module("potion_effect_timer", "Potion effect timer", Module.Category.HUD, true));
        add(new Module("hit_color", "Hit color", Module.Category.VISUAL, false));
        add(new Module("hitbox_color", "Hitbox color", Module.Category.VISUAL, false));
        add(new Module("dark_light_mode", "Dark mode/light mode", Module.Category.UTILITY, true));
        add(new Module("visuals_1_7", "1.7 Visuals", Module.Category.VISUAL, false));
        add(new Module("coordinates", "Coordinates", Module.Category.HUD, true));
        add(new Module("fps_counter", "FPS counter", Module.Category.HUD, true));
        add(new Module("ping_counter", "Ping counter", Module.Category.HUD, false));
        add(new Module("scoreboard", "Scoreboard", Module.Category.HUD, true));
        add(new Module("customizable_crosshair", "Customizable Crosshair", Module.Category.VISUAL, false));
        add(new Module("item_physics", "Item physics", Module.Category.VISUAL, false));
        add(new Module("big_items", "Big items", Module.Category.VISUAL, false));
        add(new Module("view_model", "View model", Module.Category.VISUAL, false));
        add(new Module("shulker_preview", "Shulker Preview", Module.Category.UTILITY, true));
        add(new Module("fullbright_zoom", "Fullbright and zoom", Module.Category.VISUAL, false));
        add(new Module("health_indicators", "Health Indicators", Module.Category.HUD, false));
        add(new Module("motion_blur", "Motion blur", Module.Category.VISUAL, false));
        add(new Module("color_saturation", "Color saturation", Module.Category.VISUAL, false));
        add(new Module("auto_text_hotkey", "Auto text hotkey", Module.Category.UTILITY, false));
        add(new Module("tier_tagger", "Tier tagger", Module.Category.UTILITY, false));
        add(new Module("shield_status", "Shield status", Module.Category.HUD, false));
    }

    private void add(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public Module getById(String id) {
        for (Module m : modules) {
            if (m.getId().equals(id)) {
                return m;
            }
        }
        return null;
    }

    public boolean isEnabled(String id) {
        Module m = getById(id);
        return m != null && m.isEnabled();
    }
}
