package com.github.debris.debrisclient.feat.enchant.preview;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EnchantingTableContext {
    public static final EnchantingTableContext EMPTY = new EnchantingTableContext(null, null, BlockPos.ORIGIN, XpSeedCracker.POWER_NOT_AVAILABLE);
    final World world;
    final EntityPlayer player;
    final BlockPos position;
    final int power;

    public EnchantingTableContext(World world, EntityPlayer player, BlockPos position, int power) {
        this.world = world;
        this.player = player;
        this.position = position;
        this.power = power;
    }
}
