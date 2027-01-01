package com.zayron.visual.mixin;

import com.zayron.visual.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zayron$zoom(CallbackInfoReturnable<Float> cir) {
        if (Mod.on("Zoom") && Zayron.zoomKey.isDown()) cir.setReturnValue(cir.getReturnValueF() / Mod.num("Zoom", 0));
    }
}
