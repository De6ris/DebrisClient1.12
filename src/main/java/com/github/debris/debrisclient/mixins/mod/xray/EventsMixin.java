package com.github.debris.debrisclient.mixins.mod.xray;

import com.github.debris.debrisclient.feat.FreeCam;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.xray.xray.Events;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = Events.class, remap = false)
public class EventsMixin {
    @ModifyExpressionValue(
            method = "onWorldRenderLast(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;player:Lnet/minecraft/client/entity/EntityPlayerSP;", remap = true),
            require = 1
    )
    private EntityPlayerSP useFreeCamera(EntityPlayerSP player) {
        return FreeCam.isActive() ? FreeCam.getFreeCamera() : player;
    }
}
