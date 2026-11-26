package com.github.debris.debrisclient.unsafe.mod;

import fermiumbooter.FermiumRegistryAPI;

public class FermiumBooterAccess {
    public static boolean hasMod(String modId) {
        return FermiumRegistryAPI.isModPresent(modId);
    }
}
