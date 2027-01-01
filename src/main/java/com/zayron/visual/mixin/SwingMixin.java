package com.zayron.visual.mixin;

import com.zayron.visual.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
public class SwingMixin {
    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true)
    private void zayron$swing(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == Minecraft.getInstance().player && Mod.on("Swing Animation"))
            cir.setReturnValue((int) Mod.num("Swing Animation", 0));
    }
}
