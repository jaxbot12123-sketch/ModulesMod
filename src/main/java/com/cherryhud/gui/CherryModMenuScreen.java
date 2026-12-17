
package com.cherryhud.gui;

import com.cherryhud.CherryHudClient;
import com.cherryhud.config.CherryConfig;
import com.cherryhud.module.Module;
import com.cherryhud.module.ModuleManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CherryModMenuScreen extends Screen {
    private final ModuleManager moduleManager;
    private TextFieldWidget searchField;
    private String searchQuery = "";
    private Module.Category selectedCategory = null;
    private int scrollOffset = 0;

    private boolean listeningForKey = false;
    private int keyBtnX;
    private int keyBtnY;
    private final int keyBtnW = 138;
    private final int keyBtnH = 16;

    private int editorBtnX;
    private int editorBtnY;
    private final int editorBtnW = 86;
    private final int editorBtnH = 16;

    private final List<Petal> petals = new ArrayList<>();

    private static class Petal {
        float x, y, speedY, driftPhase, driftSpeed;
        int size;
    }

    public CherryModMenuScreen(ModuleManager moduleManager) {
        super(Text.literal("Cherry HUD"));
        this.moduleManager = moduleManager;
        initPetals();
    }

    private void initPetals() {
        Random rng = new Random(42L);
        petals.clear();

        for (int i = 0; i < 20; i++) {
            Petal p = new Petal();
            p.x = rng.nextInt(800);
            p.y = rng.nextInt(500);
            p.speedY = 0.35f + rng.nextFloat() * 0.5f;
            p.driftPhase = rng.nextFloat() * 6.28f;
            p.driftSpeed = 0.02f + rng.nextFloat() * 0.03f;
            p.size = rng.nextBoolean() ? 3 : 4;
            petals.add(p);
        }
    }

    @Override
    protected void init() {
        int panelW = Math.min(580, this.width - 36);
        int panelH = this.height - 44;
        int panelX = (this.width - panelW) / 2;
        int panelY = 22;

        this.searchField = new TextFieldWidget(
                this.textRenderer,
                panelX + panelW - 154,
                panelY + 11,
                140,
                16,
                Text.literal("Search")
        );

        this.searchField.setPlaceholder(Text.literal("Search modules..."));
        this.searchField.setChangedListener(value -> {
            this.searchQuery = value.trim().toLowerCase();
            this.scrollOffset = 0;
        });

        this.addSelectableChild(this.searchField);

        this.keyBtnX = panelX + panelW - this.keyBtnW - 24;
        this.keyBtnY = panelY + panelH - 16;

        this.editorBtnX = this.keyBtnX - this.editorBtnW - 6;
        this.editorBtnY = this.keyBtnY;
    }

    private List<Module> getFilteredModules() {
        List<Module> result = new ArrayList<>();

        for (Module module : moduleManager.getModules()) {
            boolean matchesCat = selectedCategory == null
                    || module.getCategory() == selectedCategory;

            boolean matchesSearch = searchQuery.isEmpty()
                    || module.getName().toLowerCase().contains(searchQuery);

            if (matchesCat && matchesSearch) {
                result.add(module);
            }
        }

        return result;
    }

    private int countEnabled() {
        int count = 0;

        for (Module m : moduleManager.getModules()) {
            if (m.isEnabled()) count++;
        }

        return count;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x550E1015);

        for (Petal p : petals) {
            p.y += p.speedY * delta;
            p.driftPhase += p.driftSpeed * delta;

            float drawX = p.x + (float) Math.sin(p.driftPhase) * 10f;

            if (p.y > this.height + 10) {
                p.y = -10;
                p.x = (p.x + 97) % Math.max(100, this.width);
            }

            drawBlossom(context, (int) drawX, (int) p.y, p.size);
        }

        int panelW = Math.min(580, this.width - 36);
        int panelH = this.height - 44;
        int panelX = (this.width - panelW) / 2;
        int panelY = 22;

        context.fill(
                panelX, panelY,
                panelX + panelW, panelY + panelH,
                CherryTheme.panelBg()
        );

        drawBorder(context, panelX, panelY, panelW, panelH, CherryTheme.pinkMain());

        drawBlossom(context, panelX + 18, panelY + 19, 5);

        context.drawText(
                this.textRenderer, "CHERRY HUD",
                panelX + 31, panelY + 11,
                CherryTheme.pinkLight(), true
        );

        context.drawText(
                this.textRenderer,
                countEnabled() + "/" + moduleManager.getModules().size() + " enabled",
                panelX + 31, panelY + 22,
                CherryTheme.textSecondary(), false
        );

        this.searchField.render(context, mouseX, mouseY, delta);

        drawCategoryBar(context, panelX + 14, panelY + 44);

        List<Module> filtered = getFilteredModules();

        int gridTop = panelY + 66;
        int gridBottom = panelY + panelH - 22;
        int cols = 2;
        int gap = 8;
        int cardW = (panelW - 28 - gap) / cols;
        int cardH = 30;

        int totalRows = (filtered.size() + cols - 1) / cols;
        int contentHeight = totalRows * (cardH + gap);
        int maxScroll = Math.max(0, contentHeight - (gridBottom - gridTop));

        if (scrollOffset > maxScroll) {
            scrollOffset = maxScroll;
        }

        context.enableScissor(
                panelX + 10, gridTop,
                panelX + panelW - 10, gridBottom
        );

        for (int i = 0; i < filtered.size(); i++) {
            Module mod = filtered.get(i);

            int col = i % cols;
            int row = i / cols;

            int cx = panelX + 14 + col * (cardW + gap);
            int cy = gridTop + row * (cardH + gap) - scrollOffset;

            if (cy + cardH < gridTop || cy > gridBottom) continue;

            boolean hovered = mouseX >= cx && mouseX <= cx + cardW
                    && mouseY >= cy && mouseY <= cy + cardH;

            context.fill(
                    cx, cy, cx + cardW, cy + cardH,
                    hovered ? CherryTheme.cardHover() : CherryTheme.cardBg()
            );

            drawBorder(
                    context, cx, cy, cardW, cardH,
                    mod.isEnabled() ? CherryTheme.pinkMain() : 0x556D7284
            );

            if (mod.isEnabled()) {
                context.fill(cx, cy, cx + 3, cy + cardH, CherryTheme.pinkMain());
                drawBlossom(context, cx + 12, cy + cardH / 2, 3);
            } else {
                context.fill(
                        cx + 10, cy + cardH / 2 - 2,
                        cx + 14, cy + cardH / 2 + 2,
                        CherryTheme.textSecondary()
                );
            }

            context.drawText(
                    this.textRenderer,
                    mod.getName(),
                    cx + 21, cy + 11,
                    mod.isEnabled()
                            ? CherryTheme.textPrimary()
                            : CherryTheme.textSecondary(),
                    false
            );

            int pillW = 32;
            int pillH = 14;
            int pillX = cx + cardW - pillW - 8;
            int pillY = cy + (cardH - pillH) / 2;

            context.fill(
                    pillX, pillY, pillX + pillW, pillY + pillH,
                    mod.isEnabled() ? CherryTheme.pinkMain() : 0x77363A47
            );

            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    mod.isEnabled() ? "ON" : "OFF",
                    pillX + pillW / 2, pillY + 3,
                    mod.isEnabled() ? 0xFF181A20 : CherryTheme.textSecondary()
            );
        }

        context.disableScissor();

        drawBlossom(context, panelX + panelW - 14, panelY + panelH - 10, 4);

        context.drawText(
                this.textRenderer,
                "Right Shift default",
                panelX + 14, panelY + panelH - 13,
                CherryTheme.textSecondary(), false
        );

        drawEditorButton(context, mouseX, mouseY);
        drawKeybindButton(context, mouseX, mouseY);

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawCategoryBar(DrawContext context, int x, int y) {
        String[] labels = {"All", "HUD", "Visual", "Utility"};

        Module.Category[] categories = {
                null,
                Module.Category.HUD,
                Module.Category.VISUAL,
                Module.Category.UTILITY
        };

        int curX = x;

        for (int i = 0; i < labels.length; i++) {
            int w = this.textRenderer.getWidth(labels[i]) + 16;
            boolean active = selectedCategory == categories[i];

            context.fill(
                    curX, y, curX + w, y + 16,
                    active ? CherryTheme.pinkMain() : CherryTheme.cardBg()
            );

            drawBorder(
                    context, curX, y, w, 16,
                    active ? CherryTheme.pinkLight() : 0x556D7284
            );

            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    labels[i],
                    curX + w / 2, y + 4,
                    active ? 0xFF181A20 : CherryTheme.textPrimary()
            );

            curX += w + 6;
        }
    }

    private void drawEditorButton(DrawContext context, int mouseX, int mouseY) {
        boolean hovered = mouseX >= editorBtnX && mouseX <= editorBtnX + editorBtnW
                && mouseY >= editorBtnY && mouseY <= editorBtnY + editorBtnH;

        context.fill(
                editorBtnX, editorBtnY,
                editorBtnX + editorBtnW, editorBtnY + editorBtnH,
                hovered ? CherryTheme.cardHover() : CherryTheme.cardBg()
        );

        drawBorder(
                context, editorBtnX, editorBtnY,
                editorBtnW, editorBtnH,
                hovered ? CherryTheme.pinkLight() : CherryTheme.pinkMain()
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Edit HUD",
                editorBtnX + editorBtnW / 2,
                editorBtnY + 4,
                CherryTheme.textPrimary()
        );
    }

    private void drawKeybindButton(DrawContext context, int mouseX, int mouseY) {
        KeyBinding binding = CherryHudClient.getOpenMenuKey();

        boolean hovered = mouseX >= keyBtnX && mouseX <= keyBtnX + keyBtnW
                && mouseY >= keyBtnY && mouseY <= keyBtnY + keyBtnH;

        int bg = listeningForKey
                ? 0x99382433
                : (hovered ? CherryTheme.cardHover() : CherryTheme.cardBg());

        int border = listeningForKey
                ? CherryTheme.pinkLight()
                : CherryTheme.pinkMain();

        context.fill(keyBtnX, keyBtnY, keyBtnX + keyBtnW, keyBtnY + keyBtnH, bg);

        drawBorder(context, keyBtnX, keyBtnY, keyBtnW, keyBtnH, border);

        String label = listeningForKey
                ? "> Press any key... <"
                : "Key: " + binding.getBoundKeyLocalizedText().getString();

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                label,
                keyBtnX + keyBtnW / 2,
                keyBtnY + 4,
                listeningForKey ? CherryTheme.pinkLight() : CherryTheme.textPrimary()
        );
    }

    // Minecraft 1.21.11 mouse input
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        if (button == GLFW.GLFW_MOUSE_BUTTON_1) {
            if (mouseX >= keyBtnX && mouseX <= keyBtnX + keyBtnW
                    && mouseY >= keyBtnY && mouseY <= keyBtnY + keyBtnH) {
                this.listeningForKey = !this.listeningForKey;
                return true;
            }

            if (this.listeningForKey) {
                this.listeningForKey = false;
                return true;
            }

            if (mouseX >= editorBtnX && mouseX <= editorBtnX + editorBtnW
                    && mouseY >= editorBtnY && mouseY <= editorBtnY + editorBtnH
                    && this.client != null) {

                this.client.setScreen(
                        new HudEditorScreen(moduleManager, CherryHudClient.getPosManager())
                );

                return true;
            }
        }

        if (this.searchField.mouseClicked(click, doubled)) {
            this.setFocused(this.searchField);
            return true;
        }

        int panelW = Math.min(580, this.width - 36);
        int panelH = this.height - 44;
        int panelX = (this.width - panelW) / 2;
        int panelY = 22;

        String[] labels = {"All", "HUD", "Visual", "Utility"};

        Module.Category[] categories = {
                null,
                Module.Category.HUD,
                Module.Category.VISUAL,
                Module.Category.UTILITY
        };

        int tabX = panelX + 14;
        int tabY = panelY + 44;

        for (int i = 0; i < labels.length; i++) {
            int w = this.textRenderer.getWidth(labels[i]) + 16;

            if (mouseX >= tabX && mouseX <= tabX + w
                    && mouseY >= tabY && mouseY <= tabY + 16) {
                this.selectedCategory = categories[i];
                this.scrollOffset = 0;
                return true;
            }

            tabX += w + 6;
        }

        List<Module> filtered = getFilteredModules();

        int gridTop = panelY + 66;
        int gridBottom = panelY + panelH - 22;

        if (mouseY >= gridTop && mouseY <= gridBottom) {
            int cols = 2;
            int gap = 8;
            int cardW = (panelW - 28 - gap) / cols;
            int cardH = 30;

            for (int i = 0; i < filtered.size(); i++) {
                int col = i % cols;
                int row = i / cols;

                int cx = panelX + 14 + col * (cardW + gap);
                int cy = gridTop + row * (cardH + gap) - scrollOffset;

                if (mouseX >= cx && mouseX <= cx + cardW
                        && mouseY >= cy && mouseY <= cy + cardH) {
                    filtered.get(i).toggle();

                    CherryConfig.save(
                            moduleManager,
                            CherryHudClient.getPosManager()
                    );

                    return true;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    // Minecraft 1.21.11 keyboard input
    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();

        if (this.listeningForKey) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                this.listeningForKey = false;
                return true;
            }

            InputUtil.Key newKey = (keyCode == GLFW.GLFW_KEY_DELETE)
                    ? InputUtil.UNKNOWN_KEY
                    : InputUtil.fromKeyCode(input);

            KeyBinding binding = CherryHudClient.getOpenMenuKey();

            binding.setBoundKey(newKey);
            KeyBinding.updateKeysByCode();

            if (this.client != null) {
                this.client.options.write();
            }

            this.listeningForKey = false;
            return true;
        }

        return super.keyPressed(input);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount
    ) {
        this.scrollOffset = Math.max(
                0,
                this.scrollOffset - (int) (verticalAmount * 20)
        );

        return true;
    }

    @Override
    public void removed() {
        CherryConfig.save(moduleManager, CherryHudClient.getPosManager());
        super.removed();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return !this.listeningForKey;
    }

    private void drawBlossom(DrawContext context, int cx, int cy, int r) {
        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(i * 72.0 - 90.0);

            int px = cx + (int) Math.round(Math.cos(angle) * r);
            int py = cy + (int) Math.round(Math.sin(angle) * r);

            int half = Math.max(1, r / 2);

            context.fill(
                    px - half, py - half,
                    px + half + 1, py + half + 1,
                    CherryTheme.pinkLight()
            );
        }

        context.fill(cx - 1, cy - 1, cx + 1, cy + 1, CherryTheme.pinkDeep());
    }

    private void drawBorder(
            DrawContext context,
            int x,
            int y,
            int w,
            int h,
            int color
    ) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y, x + 1, y + h, color);
        context.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
