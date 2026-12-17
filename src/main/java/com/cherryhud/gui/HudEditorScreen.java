
package com.cherryhud.gui;

import com.cherryhud.config.CherryConfig;
import com.cherryhud.hud.HudPositionManager;
import com.cherryhud.module.Module;
import com.cherryhud.module.ModuleManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HudEditorScreen extends Screen {
    private static final int GRID_SIZE = 8;
    private static final int SNAP_THRESHOLD = 5;

    private record BoxBounds(int x, int y, int w, int h) {
        boolean contains(double mx, double my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }

    private final ModuleManager moduleManager;
    private final HudPositionManager posManager;
    private final Map<String, BoxBounds> currentBoxes = new LinkedHashMap<>();

    private String draggingModuleId = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    private final List<Integer> activeVerticalGuides = new ArrayList<>();
    private final List<Integer> activeHorizontalGuides = new ArrayList<>();

    private int resetBtnX;
    private int resetBtnY;
    private final int resetBtnW = 104;
    private final int resetBtnH = 16;

    public HudEditorScreen(ModuleManager moduleManager, HudPositionManager posManager) {
        super(Text.literal("Cherry HUD Editor"));
        this.moduleManager = moduleManager;
        this.posManager = posManager;
    }

    @Override
    protected void init() {
        this.resetBtnX = this.width - this.resetBtnW - 8;
        this.resetBtnY = this.height - this.resetBtnH - 8;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x440E1015);
        currentBoxes.clear();

        if (this.draggingModuleId != null) {
            int centerX = this.width / 2;
            int centerY = this.height / 2;

            context.fill(centerX, 0, centerX + 1, this.height, 0x55FFB7D5);
            context.fill(0, centerY, this.width, centerY + 1, 0x55FFB7D5);
        }

        String banner = "Drag HUD modules • 8px grid & center snap • ESC to save & exit";
        int bw = this.textRenderer.getWidth(banner) + 18;
        int bx = (this.width - bw) / 2;

        context.fill(bx, 8, bx + bw, 24, CherryTheme.panelBg());
        drawBorder(context, bx, 8, bw, 16, CherryTheme.pinkMain());

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                banner,
                bx + bw / 2,
                12,
                CherryTheme.pinkLight()
        );

        for (Module mod : moduleManager.getModules()) {
            if (mod.getCategory() != Module.Category.HUD || !mod.isEnabled()) {
                continue;
            }

            HudPositionManager.HudPos pos = posManager.getOrCreate(mod.getId(), 8, 32);

            int w = Math.max(68, this.textRenderer.getWidth(mod.getName()) + 16);
            int h = 16;

            if ("inventory_hud".equals(mod.getId())) {
                w = 9 * 18 + 6;
                h = 3 * 18 + 6;
            } else if ("armor_hud".equals(mod.getId())) {
                w = 48;
                h = 4 * 18;
            } else if ("keystrokes".equals(mod.getId())) {
                w = 72;
                h = 62;
            }

            posManager.setClamped(mod.getId(), pos.x, pos.y, w, h, context);
            pos = posManager.getOrCreate(mod.getId(), pos.x, pos.y);

            boolean isDragging = mod.getId().equals(draggingModuleId);

            BoxBounds bounds = new BoxBounds(pos.x, pos.y, w, h);
            boolean hovered = bounds.contains(mouseX, mouseY);

            int bg = isDragging ? 0x99342433 : CherryTheme.panelBg();
            int border = (isDragging || hovered)
                    ? CherryTheme.pinkLight()
                    : CherryTheme.pinkMain();

            context.fill(pos.x, pos.y, pos.x + w, pos.y + h, bg);
            drawBorder(context, pos.x, pos.y, w, h, border);

            context.fill(
                    pos.x, pos.y,
                    pos.x + 2, pos.y + h,
                    CherryTheme.pinkMain()
            );

            context.drawText(
                    this.textRenderer,
                    mod.getName(),
                    pos.x + 6,
                    pos.y + 4,
                    CherryTheme.textPrimary(),
                    true
            );

            currentBoxes.put(mod.getId(), bounds);
        }

        if (this.draggingModuleId != null) {
            for (int gx : activeVerticalGuides) {
                context.fill(gx, 0, gx + 1, this.height, 0xAAFFE4F0);
            }

            for (int gy : activeHorizontalGuides) {
                context.fill(0, gy, this.width, gy + 1, 0xAAFFE4F0);
            }
        }

        drawResetButton(context, mouseX, mouseY);

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawResetButton(DrawContext context, int mouseX, int mouseY) {
        boolean hovered = mouseX >= resetBtnX && mouseX <= resetBtnX + resetBtnW
                && mouseY >= resetBtnY && mouseY <= resetBtnY + resetBtnH;

        context.fill(
                resetBtnX,
                resetBtnY,
                resetBtnX + resetBtnW,
                resetBtnY + resetBtnH,
                hovered ? 0x99342433 : CherryTheme.panelBg()
        );

        drawBorder(
                context,
                resetBtnX,
                resetBtnY,
                resetBtnW,
                resetBtnH,
                hovered ? CherryTheme.pinkLight() : CherryTheme.pinkMain()
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Reset Positions",
                resetBtnX + resetBtnW / 2,
                resetBtnY + 4,
                hovered ? CherryTheme.pinkLight() : CherryTheme.textPrimary()
        );
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        if (button == 0) {
            if (mouseX >= resetBtnX && mouseX <= resetBtnX + resetBtnW
                    && mouseY >= resetBtnY && mouseY <= resetBtnY + resetBtnH) {

                this.draggingModuleId = null;
                this.activeVerticalGuides.clear();
                this.activeHorizontalGuides.clear();

                this.posManager.resetDefaults();
                CherryConfig.save(this.moduleManager, this.posManager);

                return true;
            }

            for (Map.Entry<String, BoxBounds> entry : currentBoxes.entrySet()) {
                if (entry.getValue().contains(mouseX, mouseY)) {
                    this.draggingModuleId = entry.getKey();

                    this.dragOffsetX = (int) mouseX - entry.getValue().x();
                    this.dragOffsetY = (int) mouseY - entry.getValue().y();

                    this.activeVerticalGuides.clear();
                    this.activeHorizontalGuides.clear();

                    return true;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (this.draggingModuleId != null && click.button() == 0) {
            BoxBounds box = currentBoxes.get(this.draggingModuleId);

            int w = box != null ? box.w() : 70;
            int h = box != null ? box.h() : 16;

            int rawX = (int) click.x() - this.dragOffsetX;
            int rawY = (int) click.y() - this.dragOffsetY;

            int snappedX = Math.round((float) rawX / GRID_SIZE) * GRID_SIZE;
            int snappedY = Math.round((float) rawY / GRID_SIZE) * GRID_SIZE;

            activeVerticalGuides.clear();
            activeHorizontalGuides.clear();

            int screenCenterX = this.width / 2;
            int screenCenterY = this.height / 2;

            if (Math.abs((rawX + w / 2) - screenCenterX) <= SNAP_THRESHOLD) {
                snappedX = screenCenterX - w / 2;
                activeVerticalGuides.add(screenCenterX);
            }

            if (Math.abs((rawY + h / 2) - screenCenterY) <= SNAP_THRESHOLD) {
                snappedY = screenCenterY - h / 2;
                activeHorizontalGuides.add(screenCenterY);
            }

            for (Map.Entry<String, BoxBounds> entry : currentBoxes.entrySet()) {
                if (entry.getKey().equals(this.draggingModuleId)) {
                    continue;
                }

                BoxBounds other = entry.getValue();

                if (Math.abs(rawX - other.x()) <= SNAP_THRESHOLD) {
                    snappedX = other.x();
                    activeVerticalGuides.add(other.x());
                } else if (Math.abs((rawX + w) - (other.x() + other.w())) <= SNAP_THRESHOLD) {
                    snappedX = other.x() + other.w() - w;
                    activeVerticalGuides.add(other.x() + other.w());
                }

                if (Math.abs(rawY - other.y()) <= SNAP_THRESHOLD) {
                    snappedY = other.y();
                    activeHorizontalGuides.add(other.y());
                } else if (Math.abs((rawY + h) - (other.y() + other.h())) <= SNAP_THRESHOLD) {
                    snappedY = other.y() + other.h() - h;
                    activeHorizontalGuides.add(other.y() + other.h());
                }
            }

            int maxX = Math.max(4, this.width - w - 4);
            int maxY = Math.max(4, this.height - h - 4);

            HudPositionManager.HudPos pos = posManager.getOrCreate(
                    this.draggingModuleId,
                    snappedX,
                    snappedY
            );

            pos.x = Math.max(4, Math.min(snappedX, maxX));
            pos.y = Math.max(4, Math.min(snappedY, maxY));

            return true;
        }

        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == 0 && this.draggingModuleId != null) {
            this.draggingModuleId = null;

            this.activeVerticalGuides.clear();
            this.activeHorizontalGuides.clear();

            CherryConfig.save(moduleManager, posManager);

            return true;
        }

        return super.mouseReleased(click);
    }

    @Override
    public void removed() {
        this.draggingModuleId = null;

        this.activeVerticalGuides.clear();
        this.activeHorizontalGuides.clear();

        CherryConfig.save(moduleManager, posManager);

        super.removed();
    }

    private void drawBorder(DrawContext context, int x, int y, int w, int h, int color) {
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
