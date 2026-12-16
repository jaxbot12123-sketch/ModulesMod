package com.cherryhud.gui;

import com.cherryhud.CherryHudClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.ItemStack;

import java.util.List;

public class CherryTooltipRenderer {
    private CherryTooltipRenderer() {}

    public static void renderStackOverlays(DrawContext context, ItemStack stack, int mouseX, int mouseY) {
        if (stack == null || stack.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.textRenderer == null) return;

        int curTopY = mouseY - 14;

        if (CherryHudClient.getModuleManager().isEnabled("appleskin")) {
            FoodComponent food = stack.get(DataComponentTypes.FOOD);
            if (food != null) {
                curTopY = renderAppleSkinCard(context, client.textRenderer, food, mouseX, curTopY) - 6;
            }
        }

        if (CherryHudClient.getModuleManager().isEnabled("shulker_preview")) {
            ContainerComponent container = stack.get(DataComponentTypes.CONTAINER);
            if (container != null) {
                List<ItemStack> items = container.stream().toList();
                renderShulkerGridCard(context, client, items, mouseX, curTopY);
            }
        }
    }

    private static int renderAppleSkinCard(
            DrawContext context,
            TextRenderer textRenderer,
            FoodComponent food,
            int anchorX,
            int bottomY
    ) {
        int hungerPoints = food.nutrition();
        float shanks = hungerPoints / 2.0f;
        float saturation = food.saturation();

        String line1 = String.format("Hunger: +%.1f shanks (%d)", shanks, hungerPoints);
        String line2 = String.format("Saturation: %.1f", saturation);

        int textW = Math.max(textRenderer.getWidth(line1), textRenderer.getWidth(line2));
        int boxW = textW + 22;
        int boxH = 28;

        int x = clampX(context, anchorX + 10, boxW);
        int y = Math.max(6, bottomY - boxH);

        drawCherryPanel(context, x, y, boxW, boxH);
        drawMiniBlossom(context, x + 8, y + 10);
        context.drawText(textRenderer, line1, x + 16, y + 5, CherryTheme.pinkLight(), true);
        context.drawText(textRenderer, line2, x + 16, y + 16, CherryTheme.textSecondary(), false);
        return y;
    }

    private static int renderShulkerGridCard(
            DrawContext context,
            MinecraftClient client,
            List<ItemStack> items,
            int anchorX,
            int bottomY
    ) {
        int cols = 9;
        int rows = 3;
        int slotSize = 18;
        int pad = 6;
        int headerH = 14;

        int boxW = cols * slotSize + pad * 2;
        int boxH = headerH + rows * slotSize + pad;

        int x = clampX(context, anchorX + 10, boxW);
        int y = Math.max(6, bottomY - boxH);

        drawCherryPanel(context, x, y, boxW, boxH);
        drawMiniBlossom(context, x + 9, y + 8);
        context.drawText(client.textRenderer, "Shulker Contents", x + 17, y + 4, CherryTheme.pinkLight(), true);

        int gridStartX = x + pad;
        int gridStartY = y + headerH;

        for (int i = 0; i < cols * rows; i++) {
            int col = i % cols;
            int row = i / cols;
            int sx = gridStartX + col * slotSize;
            int sy = gridStartY + row * slotSize;

            context.fill(sx + 1, sy + 1, sx + slotSize - 1, sy + slotSize - 1, CherryTheme.cardBg());

            if (i < items.size()) {
                ItemStack entry = items.get(i);
                if (!entry.isEmpty()) {
                    context.drawItem(entry, sx + 1, sy + 1);
                    context.drawStackOverlay(client.textRenderer, entry, sx + 1, sy + 1);
                }
            }
        }
        return y;
    }

    private static int clampX(DrawContext context, int desiredX, int width) {
        int screenW = context.getScaledWindowWidth();
        if (desiredX + width > screenW - 6) {
            desiredX = screenW - width - 6;
        }
        return Math.max(6, desiredX);
    }

    private static void drawCherryPanel(DrawContext context, int x, int y, int w, int h) {
        context.fill(x, y, x + w, y + h, CherryTheme.panelBg());
        context.fill(x, y, x + w, y + 1, CherryTheme.pinkMain());
        context.fill(x, y + h - 1, x + w, y + h, CherryTheme.pinkMain());
        context.fill(x, y, x + 1, y + h, CherryTheme.pinkMain());
        context.fill(x + w - 1, y, x + w, y + h, CherryTheme.pinkMain());
    }

    private static void drawMiniBlossom(DrawContext context, int cx, int cy) {
        int[][] offsets = {{0, -2}, {2, -1}, {1, 2}, {-1, 2}, {-2, -1}};
        for (int[] off : offsets) {
            context.fill(cx + off[0], cy + off[1], cx + off[0] + 1, cy + off[1] + 1, CherryTheme.pinkLight());
        }
        context.fill(cx, cy, cx + 1, cy + 1, CherryTheme.pinkDeep());
    }
}
