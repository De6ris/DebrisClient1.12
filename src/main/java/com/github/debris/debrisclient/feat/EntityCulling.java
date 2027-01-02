package com.github.debris.debrisclient.feat;

import com.github.debris.debrisclient.config.DCConfig;
import com.github.debris.debrisclient.util.EntityType;
import com.github.debris.debrisclient.util.IdentifierFilter;
import fi.dy.masa.malilib.config.options.ConfigStringList;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.util.ResourceLocation;

public class EntityCulling {
    private static IdentifierFilter ListFilter = IdentifierFilter.compile(DCConfig.CullEntityList.getStrings());

    public static void onListChange(ConfigStringList list) {
        ListFilter = IdentifierFilter.compile(list.getStrings());
    }

    /**
     * Changes the behavior of EntityCulling mod
     */
    @SuppressWarnings("RedundantIfStatement")
    public static boolean shouldSkipCulling(Minecraft client, Entity entity) {
        if (client.player == entity) return true;
        if (DCConfig.SkipCullingGlowingEntity.getBooleanValue() && entity.isGlowing()) return true;

        return false;
    }

    /**
     * My culling
     */
    public static boolean shouldCullEntity(Entity entity) {
        if (DCConfig.CullRidingEntity.getBooleanValue()) {
            Minecraft client = Minecraft.getMinecraft();
            if (client.gameSettings.thirdPersonView == 0 && isTamedAndRiding(client, entity)) {
                return true;
            }
        }

        ResourceLocation type = EntityType.getType(entity);
        if (type == null) return false;
        return ListFilter.matches(type);
    }

    private static boolean isTamedAndRiding(Minecraft client, Entity entity) {
        return entity instanceof EntityTameable && ((EntityTameable) entity).isTamed() && client.player.getRidingEntity() == entity;
    }
}
