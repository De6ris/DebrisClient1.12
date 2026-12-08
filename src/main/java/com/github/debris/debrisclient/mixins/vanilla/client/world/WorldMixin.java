package com.github.debris.debrisclient.mixins.vanilla.client.world;

import com.github.debris.debrisclient.feat.IClientGlowingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public abstract class WorldMixin {
    @Shadow
    @Final
    public boolean isRemote;

    @Inject(method = "updateEntityWithOptionalForce",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;ticksExisted:I",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER
            )
    )
    private void refreshClientGlow(Entity entity, boolean forceUpdate, CallbackInfo ci) {
        if (this.isRemote && entity.ticksExisted % 20 == 0) {
            // Minecarts and some other entities bypass Entity.onUpdate().
            ((IClientGlowingEntity) entity).dc$refreshClientGlow();
        }
    }
}
