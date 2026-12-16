package com.cherryhud.hud;

import net.minecraft.client.gui.DrawContext;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class HudPositionManager {
    public static class HudPos {
        public int x;
        public int y;

        public HudPos(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    private final Map<String, HudPos> positions = new LinkedHashMap<>();

    public HudPositionManager() {
        resetDefaults();
    }

    public void resetDefaults() {
        positions.clear();
        positions.put("fps_counter", new HudPos(8, 8));
        positions.put("cps_counter", new HudPos(8, 24));
        positions.put("reach_display", new HudPos(8, 40));
        positions.put("coordinates", new HudPos(8, 56));
        positions.put("ping_counter", new HudPos(8, 72));
        positions.put("shield_status", new HudPos(8, 88));
        positions.put("armor_hud", new HudPos(8, 108));
        positions.put("inventory_hud", new HudPos(300, 8));
        positions.put("potion_effect_timer", new HudPos(300, 72));
        positions.put("keystrokes", new HudPos(8, 190));
    }

    public HudPos getOrCreate(String moduleId, int defaultX, int defaultY) {
        return positions.computeIfAbsent(moduleId, k -> new HudPos(defaultX, defaultY));
    }

    public void setPosition(String moduleId, int x, int y) {
        positions.put(moduleId, new HudPos(x, y));
    }

    public void setClamped(String moduleId, int x, int y, int boxW, int boxH, DrawContext context) {
        int maxX = Math.max(4, context.getScaledWindowWidth() - boxW - 4);
        int maxY = Math.max(4, context.getScaledWindowHeight() - boxH - 4);
        int clampedX = Math.max(4, Math.min(x, maxX));
        int clampedY = Math.max(4, Math.min(y, maxY));
        HudPos pos = getOrCreate(moduleId, clampedX, clampedY);
        pos.x = clampedX;
        pos.y = clampedY;
    }

    public Map<String, HudPos> getAll() {
        return Collections.unmodifiableMap(positions);
    }
}
