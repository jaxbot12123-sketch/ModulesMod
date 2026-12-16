package com.cherryhud.mixin;

import com.cherryhud.CherryHudClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererEffectsMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
        if (CherryHudClient.getModuleManager() == null) return;
        CherryHudClient.setEffectFlags(
                CherryHudClient.getModuleManager().isEnabled("motion_blur"),
                CherryHudClient.getModuleManager().isEnabled("color_saturation")
        );
    }
}
