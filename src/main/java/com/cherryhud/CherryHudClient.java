package com.cherryhud;

import com.cherryhud.config.CherryConfig;
import com.cherryhud.gui.CherryModMenuScreen;
import com.cherryhud.gui.CherryTheme;
import com.cherryhud.hud.HudPositionManager;
import com.cherryhud.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public class CherryHudClient implements ClientModInitializer {
    public static final String MOD_ID = "cherryhud";

    private static KeyBinding openMenuKey;
    private static KeyBinding zoomKey;
    private static KeyBinding freelookKey;
    private static KeyBinding autoTextKey;

    private static ModuleManager moduleManager;
    private static HudPositionManager posManager;

    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static double lastReachBlocks = 0.0;
    private static long lastReachTimeMs = 0L;

    private static boolean freelookActive = false;
    private static float freelookYaw = 0.0f;
    private static float freelookPitch = 0.0f;

    private static boolean motionBlurEnabled = false;
    private static boolean saturationEnabled = false;

    @Override
    public void onInitializeClient() {
        moduleManager = new ModuleManager();
        posManager = new HudPositionManager();
        CherryConfig.load(moduleManager, posManager);

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cherryhud.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cherryhud.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                KeyBinding.Category.MISC
        ));

        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cherryhud.freelook",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                KeyBinding.Category.MISC
        ));

        autoTextKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cherryhud.auto_text",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new CherryModMenuScreen(moduleManager));
                }
            }

            while (autoTextKey.wasPressed()) {
                if (moduleManager.isEnabled("auto_text_hotkey")
                        && client.player != null
                        && client.getNetworkHandler() != null) {
                    client.getNetworkHandler().sendChatMessage("gg");
                }
            }

            updateFreelook(client);
            pruneOldClicks();
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            renderCrosshair(drawContext, client);
            renderHudModules(drawContext, client);
        });
    }

    private static void updateFreelook(MinecraftClient client) {
        if (client.player == null || !moduleManager.isEnabled("freelook")) {
            freelookActive = false;
            return;
        }
        boolean held = freelookKey.isPressed();
        if (held && !freelookActive) {
            freelookActive = true;
            freelookYaw = client.player.getYaw();
            freelookPitch = client.player.getPitch();
        } else if (!held && freelookActive) {
            freelookActive = false;
        }
        if (freelookActive) {
            freelookYaw = client.player.getYaw();
            freelookPitch = client.player.getPitch();
        }
    }

    public static boolean isZoomActive() {
        return moduleManager != null
                && moduleManager.isEnabled("fullbright_zoom")
                && zoomKey != null
                && zoomKey.isPressed();
    }

    public static boolean isFreelookActive() {
        return freelookActive;
    }

    public static float getFreelookYaw() {
        return freelookYaw;
    }

    public static float getFreelookPitch() {
        return freelookPitch;
    }

    public static void setEffectFlags(boolean motionBlur, boolean saturation) {
        motionBlurEnabled = motionBlur;
        saturationEnabled = saturation;
    }

    public static boolean isMotionBlurEnabled() {
        return motionBlurEnabled;
    }

    public static boolean isSaturationEnabled() {
        return saturationEnabled;
    }

    public static void recordLeftClick() {
        leftClicks.addLast(System.currentTimeMillis());
    }

    public static void recordReach(double distance) {
        lastReachBlocks = distance;
        lastReachTimeMs = System.currentTimeMillis();
    }

    public static int getCps() {
        pruneOldClicks();
        return leftClicks.size();
    }

    private static void pruneOldClicks() {
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!leftClicks.isEmpty() && leftClicks.peekFirst() < cutoff) {
            leftClicks.removeFirst();
        }
    }

    private void renderCrosshair(DrawContext context, MinecraftClient client) {
        if (!moduleManager.isEnabled("customizable_crosshair")) return;
        int cx = context.getScaledWindowWidth() / 2;
        int cy = context.getScaledWindowHeight() / 2;
        int pink = CherryTheme.pinkMain();
        context.fill(cx - 5, cy, cx - 1, cy + 1, pink);
        context.fill(cx + 2, cy, cx + 6, cy + 1, pink);
        context.fill(cx, cy - 5, cx + 1, cy - 1, pink);
        context.fill(cx, cy + 2, cx + 1, cy + 6, pink);
        context.fill(cx, cy, cx + 1, cy + 1, CherryTheme.pinkLight());
    }

    private void renderHudModules(DrawContext context, MinecraftClient client) {
        if (moduleManager.isEnabled("fps_counter")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("fps_counter", 8, 8);
            drawBadge(context, client, p.x, p.y, "FPS: " + client.getCurrentFps());
        }

        if (moduleManager.isEnabled("cps_counter")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("cps_counter", 8, 24);
            drawBadge(context, client, p.x, p.y, "CPS: " + getCps());
        }

        if (moduleManager.isEnabled("reach_display")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("reach_display", 8, 40);
            String label = (System.currentTimeMillis() - lastReachTimeMs < 4000L)
                    ? String.format("Reach: %.2f", lastReachBlocks)
                    : "Reach: --";
            drawBadge(context, client, p.x, p.y, label);
        }

        if (moduleManager.isEnabled("coordinates")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("coordinates", 8, 56);
            String xyz = String.format("XYZ: %.0f, %.0f, %.0f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            drawBadge(context, client, p.x, p.y, xyz);
        }

        if (moduleManager.isEnabled("ping_counter") && client.getNetworkHandler() != null) {
            HudPositionManager.HudPos p = posManager.getOrCreate("ping_counter", 8, 72);
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            int ping = entry != null ? entry.getLatency() : 0;
            drawBadge(context, client, p.x, p.y, "Ping: " + ping + "ms");
        }

        if (moduleManager.isEnabled("shield_status")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("shield_status", 8, 88);
            ItemStack main = client.player.getMainHandStack();
            ItemStack off = client.player.getOffHandStack();
            if (main.getItem() instanceof ShieldItem || off.getItem() instanceof ShieldItem || client.player.isBlocking()) {
                drawBadge(context, client, p.x, p.y, client.player.isBlocking() ? "Shield: Blocking" : "Shield: Ready");
            }
        }

        if (moduleManager.isEnabled("armor_hud")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("armor_hud", 8, 108);
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int ay = p.y;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = client.player.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    context.fill(p.x, ay, p.x + 48, ay + 16, CherryTheme.panelBg());
                    context.fill(p.x, ay, p.x + 2, ay + 16, CherryTheme.pinkMain());
                    context.drawItem(stack, p.x + 3, ay);
                    if (stack.isDamageable()) {
                        int rem = stack.getMaxDamage() - stack.getDamage();
                        context.drawText(client.textRenderer, String.valueOf(rem), p.x + 22, ay + 4, CherryTheme.pinkLight(), true);
                    }
                    ay += 18;
                }
            }
        }

        if (moduleManager.isEnabled("inventory_hud")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("inventory_hud", 300, 8);
            int cols = 9;
            int slotSize = 18;
            int boxW = cols * slotSize + 6;
            int boxH = 3 * slotSize + 6;

            context.fill(p.x, p.y, p.x + boxW, p.y + boxH, CherryTheme.panelBg());
            context.fill(p.x, p.y, p.x + boxW, p.y + 2, CherryTheme.pinkMain());

            for (int i = 0; i < 27; i++) {
                ItemStack stack = client.player.getInventory().getStack(i + 9);
                int sx = p.x + 3 + (i % cols) * slotSize;
                int sy = p.y + 4 + (i / cols) * slotSize;
                if (!stack.isEmpty()) {
                    context.drawItem(stack, sx, sy);
                    context.drawStackOverlay(client.textRenderer, stack, sx, sy);
                }
            }
        }

        if (moduleManager.isEnabled("potion_effect_timer")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("potion_effect_timer", 300, 72);
            int py = p.y;
            for (StatusEffectInstance effect : client.player.getStatusEffects()) {
                int totalSec = effect.getDuration() / 20;
                String timer = String.format("%d:%02d", totalSec / 60, totalSec % 60);
                String name = effect.getEffectType().value().getName().getString();
                drawBadge(context, client, p.x, py, name + " " + timer);
                py += 16;
            }
        }

        if (moduleManager.isEnabled("keystrokes")) {
            HudPositionManager.HudPos p = posManager.getOrCreate("keystrokes", 8, 190);
            drawKeystrokes(context, client, p.x, p.y);
        }
    }

    private void drawKeystrokes(DrawContext context, MinecraftClient client, int kx, int ky) {
        int keyW = 22;
        int keyH = 20;
        int gap = 3;

        boolean w = client.options.forwardKey.isPressed();
        boolean a = client.options.leftKey.isPressed();
        boolean s = client.options.backKey.isPressed();
        boolean d = client.options.rightKey.isPressed();
        boolean space = client.options.jumpKey.isPressed();
        boolean lmb = client.options.attackKey.isPressed();

        drawKeyBox(context, client, kx + keyW + gap, ky, keyW, keyH, "W", w);
        int row2Y = ky + keyH + gap;
        drawKeyBox(context, client, kx, row2Y, keyW, keyH, "A", a);
        drawKeyBox(context, client, kx + keyW + gap, row2Y, keyW, keyH, "S", s);
        drawKeyBox(context, client, kx + (keyW + gap) * 2, row2Y, keyW, keyH, "D", d);

        int row3Y = row2Y + keyH + gap;
        int halfW = (keyW * 3 + gap * 2 - gap) / 2;
        drawKeyBox(context, client, kx, row3Y, halfW, 14, "LMB", lmb);
        drawKeyBox(context, client, kx + halfW + gap, row3Y, halfW, 14, "SPACE", space);
    }

    private void drawKeyBox(DrawContext context, MinecraftClient client, int x, int y, int w, int h, String label, boolean pressed) {
        context.fill(x, y, x + w, y + h, pressed ? 0x99342433 : CherryTheme.panelBg());
        context.fill(x, y, x + w, y + 1, pressed ? CherryTheme.pinkMain() : 0x55757A8E);
        context.drawCenteredTextWithShadow(
                client.textRenderer,
                label,
                x + w / 2,
                y + (h - 8) / 2 + 1,
                pressed ? CherryTheme.pinkLight() : CherryTheme.textPrimary()
        );
    }

    private void drawBadge(DrawContext context, MinecraftClient client, int x, int y, String text) {
        int w = client.textRenderer.getWidth(text) + 10;
        int h = 13;
        context.fill(x, y, x + w, y + h, CherryTheme.panelBg());
        context.fill(x, y, x + 2, y + h, CherryTheme.pinkMain());
        context.drawText(client.textRenderer, text, x + 6, y + 2, CherryTheme.textPrimary(), true);
    }

    public static KeyBinding getOpenMenuKey() {
        return openMenuKey;
    }

    public static ModuleManager getModuleManager() {
        return moduleManager;
    }

    public static HudPositionManager getPosManager() {
        return posManager;
    }
}
