package com.github.debris.debrisclient.mixin;

import com.github.debris.debrisclient.ModReference;
import com.github.debris.debrisclient.Platform;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.connect.IMixinConnector;

public class MixinConnector implements IMixinConnector {
    @Override
    public void connect() {
        Platform.HAS_MB = true;
        if (Platform.earlyHasMod(ModReference.XAERO_LIB)) {
            Mixins.addConfiguration("mixins.debrisclient_xaero.json");
        }
    }
}
