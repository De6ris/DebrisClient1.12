package com.github.debris.debrisclient.feat;

import com.github.debris.debrisclient.Platform;
import net.minecraft.entity.Entity;
import net.minecraftforge.common.DimensionManager;
import org.jetbrains.annotations.Nullable;

public class DataSync {
    @SuppressWarnings("unchecked")
    @Nullable
    public static <T extends Entity> T getServerEntity(T entity) {
        if (Platform.isSinglePlayer()) {
            return (T) DimensionManager.getWorld(entity.dimension).getEntityByID(entity.getEntityId());
        } else {
            return null;
        }
    }
}
