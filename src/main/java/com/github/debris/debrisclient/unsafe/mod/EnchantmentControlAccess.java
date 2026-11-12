package com.github.debris.debrisclient.unsafe.mod;

import enchantmentcontrol.util.EnchantmentContext;
import enchantmentcontrol.util.ReEnchantUtil;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class EnchantmentControlAccess {
    public static void setContext(World world, @Nullable EntityPlayer player, int slot, @Nullable BlockPos pos) {
        EnchantmentContext.setContext(EnchantmentContext.fromEnchantingTable(world, player, slot, pos));
    }

    // no more exists in 1.4.1
    public static List<EnchantmentData> reroll(ItemStack stack, List<EnchantmentData> list) {
        return ReEnchantUtil.reenchant(list, stack, true);
    }
}
