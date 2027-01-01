package com.zayron.visual.mixin;

import com.zayron.visual.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;

@Mixin(ClientPacketListener.class)
public class TotemMixin {
    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void zayron$totem(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (packet.getEventId() != 35 || mc.level == null || !Mod.on("Totem Spirit")) return;
        var entity = packet.getEntity(mc.level);
        if (entity != null) mc.particleEngine.createTrackingEmitter(entity, ParticleTypes.END_ROD, 40);
    }
}
