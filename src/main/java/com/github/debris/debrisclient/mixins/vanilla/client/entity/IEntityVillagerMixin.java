package com.github.debris.debrisclient.mixins.vanilla.client.entity;

import net.minecraft.entity.passive.EntityVillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityVillager.class)
public interface IEntityVillagerMixin {
    @Accessor
    int getCareerId();
}
