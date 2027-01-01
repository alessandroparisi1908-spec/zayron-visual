package com.zayron.visual.mixin;

import com.zayron.visual.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void zayron$push(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.pushPose();
        if (Mod.on("Hand Animation"))
            pose.translate(Mod.num("Hand Animation", 0), Mod.num("Hand Animation", 1), Mod.num("Hand Animation", 2));
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void zayron$pop(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }
}
