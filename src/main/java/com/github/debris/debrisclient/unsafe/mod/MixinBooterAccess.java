package com.github.debris.debrisclient.unsafe.mod;

import zone.rong.mixinbooter.service.ModDiscoverer;

public class MixinBooterAccess {
    public static boolean hasMod(String modId) {
        return ModDiscoverer.isModPresent(modId);
    }
}
