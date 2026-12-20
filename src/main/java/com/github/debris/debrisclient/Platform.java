package com.github.debris.debrisclient;

import com.github.debris.debrisclient.unsafe.mod.FermiumBooterAccess;
import com.github.debris.debrisclient.unsafe.mod.MixinBooterAccess;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.Loader;
import org.apache.commons.lang3.SystemUtils;

import java.nio.file.Path;

public class Platform {
    public static boolean HAS_FB = false;
    public static boolean HAS_MB = false;

    public static Path getRootDir() {
        return Minecraft.getMinecraft().gameDir.toPath();
    }

    public static Path getConfigDir() {
        return getRootDir().resolve("config");
    }

    public static boolean isSinglePlayer() {
        return Minecraft.getMinecraft().isSingleplayer();
    }

    public static boolean isJava8() {
        return SystemUtils.IS_JAVA_1_8;
    }

    public static boolean earlyHasMod(String modId) {
        if (HAS_FB) return FermiumBooterAccess.hasMod(modId);
        if (HAS_MB) return MixinBooterAccess.hasMod(modId);
        return hasMod(modId);
    }

    public static boolean hasMod(String modId) {
        return Loader.isModLoaded(modId);
    }
}
