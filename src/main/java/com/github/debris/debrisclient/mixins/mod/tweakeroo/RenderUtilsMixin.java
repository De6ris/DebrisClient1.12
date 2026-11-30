package com.github.debris.debrisclient.mixins.mod.tweakeroo;

import com.github.debris.debrisclient.feat.FreeCam;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fi.dy.masa.tweakeroo.renderer.RenderUtils;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RenderUtils.class, remap = false)
public class RenderUtilsMixin {
    @WrapOperation(
            method = "renderInventoryOverlay",
            at = @At(
                    value = "INVOKE",
                    target = "Lfi/dy/masa/tweakeroo/util/RayTraceUtils;getRayTraceFromEntity(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;Z)Lnet/minecraft/util/math/RayTraceResult;",
                    remap = false
            ),
            remap = false
    )
    private static RayTraceResult freeCamCompat(World worldIn, Entity entityIn, boolean useLiquids, Operation<RayTraceResult> original) {
        if (FreeCam.isActive()) {
            entityIn = FreeCam.getFreeCamera();
        }
        return original.call(worldIn, entityIn, useLiquids);
    }
}
