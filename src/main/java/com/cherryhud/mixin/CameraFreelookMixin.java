package com.cherryhud.mixin;

import com.cherryhud.CherryHudClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraFreelookMixin {

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void applyFreelookRotation(CallbackInfo ci) {
        if (CherryHudClient.isFreelookActive()) {
            this.setRotation(CherryHudClient.getFreelookYaw(), CherryHudClient.getFreelookPitch());
        }
    }
}
