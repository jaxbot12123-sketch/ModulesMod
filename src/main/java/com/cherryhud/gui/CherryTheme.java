package com.cherryhud.gui;

import com.cherryhud.CherryHudClient;

public final class CherryTheme {
    private CherryTheme() {}

    public static boolean isDark() {
        return CherryHudClient.getModuleManager() == null
                || CherryHudClient.getModuleManager().isEnabled("dark_light_mode");
    }

    public static int panelBg() {
        return isDark() ? 0x88181A20 : 0x88ECEEF4;
    }

    public static int cardBg() {
        return isDark() ? 0x88252832 : 0x88F7F8FC;
    }

    public static int cardHover() {
        return isDark() ? 0x99323644 : 0x99FFFFFF;
    }

    public static int pinkMain() {
        return isDark() ? 0xFFFFB7D5 : 0xFFD96B9C;
    }

    public static int pinkLight() {
        return isDark() ? 0xFFFFE4F0 : 0xFFFFB7D5;
    }

    public static int pinkDeep() {
        return 0xFFE37EA9;
    }

    public static int textPrimary() {
        return isDark() ? 0xFFF7F7FA : 0xFF1D1F26;
    }

    public static int textSecondary() {
        return isDark() ? 0xFFB5B8C8 : 0xFF5A5E70;
    }
}
