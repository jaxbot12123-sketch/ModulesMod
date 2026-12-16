package com.cherryhud.mixin;

import com.cherryhud.CherryHudClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRenderMixin<S extends LivingEntityRenderState> {

    @Inject(method = "getMixColor", at = @At("RETURN"), cancellable = true)
    private void onGetMixColor(S state, CallbackInfoReturnable<Integer> cir) {
        if (CherryHudClient.getModuleManager() == null) return;
        if (CherryHudClient.getModuleManager().isEnabled("hit_color")
                || CherryHudClient.getModuleManager().isEnabled("damage_tint")) {
            if (cir.getReturnValueI() != 0) {
                cir.setReturnValue(0xAAFFB7D5);
            }
        }
    }
}
