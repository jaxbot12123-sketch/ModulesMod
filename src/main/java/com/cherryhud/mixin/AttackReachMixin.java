package com.cherryhud.mixin;

import com.cherryhud.CherryHudClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class AttackReachMixin {

    @Inject(method = "doAttack", at = @At("HEAD"))
    private void onDoAttack(CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.player == null || CherryHudClient.getModuleManager() == null) return;

        if (CherryHudClient.getModuleManager().isEnabled("cps_counter")) {
            CherryHudClient.recordLeftClick();
        }

        if (CherryHudClient.getModuleManager().isEnabled("reach_display")
                && client.crosshairTarget != null
                && client.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            EntityHitResult hit = (EntityHitResult) client.crosshairTarget;
            double distance = client.player.getEyePos().distanceTo(hit.getPos());
            CherryHudClient.recordReach(distance);
        }
    }
}
