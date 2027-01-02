package com.github.debris.debrisclient.unsafe.mod;

import enchantmentcontrol.config.ConfigHandler;
import enchantmentcontrol.config.folders.AnvilConfig.AnvilUseCostConfig;
import enchantmentcontrol.config.folders.EnchTableConfig.ReEnchantConfig;
import enchantmentcontrol.config.provider.BlacklistConfigProvider;
import enchantmentcontrol.util.AnvilCostUtil;
import enchantmentcontrol.util.EnchantmentContext;
import enchantmentcontrol.util.ReEnchantUtil;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class EnchantmentControlAccess {
    public static boolean ignoresBookshelfAirRequirement() {
        return ConfigHandler.etable.noAirCond;
    }

    public static boolean canReEnchant(ItemStack stack) {
        ReEnchantConfig config = ConfigHandler.etable.reEnchant;
        if (!config.allowReEnchant || !stack.isItemEnchanted() || !stack.getItem().isEnchantable(stack)) return false;
        if (config.maxTimes > 0 && ReEnchantUtil.getEnchantCount(stack) >= config.maxTimes) return false;
        return config.allowAlreadyAnviled || (stack.getRepairCost() <= 0 && !AnvilCostUtil.hasAnvilCount(stack));
    }

    public static void setContext(World world, @Nullable EntityPlayer player, int slot, @Nullable BlockPos pos) {
        EnchantmentContext.setContext(EnchantmentContext.fromEnchantingTable(world, player, slot, pos));
    }

    public static void clearContext() {
        EnchantmentContext.getContextAndRemove();
    }

    public static List<EnchantmentData> applyReEnchanting(ItemStack stack, List<EnchantmentData> list) {
        return ConfigHandler.etable.reEnchant.allowReEnchant ? ReEnchantUtil.reenchantIfPossible(list, stack, true) : list;
    }

    public static boolean usesCustomAnvilScaling() {
        return ConfigHandler.anvil.costs.useCost.enableScalingChange;
    }

    public static int getAnvilOperationCount(ItemStack stack) {
        int count = AnvilCostUtil.getAnvilCount(stack);
        return count > 0 ? count : MathHelper.floor(Math.log(stack.getRepairCost() + 1.0) / Math.log(2.0));
    }

    public static int getAnvilPunishment(int operations) {
        if (operations <= 0) return 0;

        AnvilUseCostConfig config = ConfigHandler.anvil.costs.useCost;
        if (config.scalingType != AnvilUseCostConfig.ScalingType.EXPONENTIAL) {
            return AnvilCostUtil.getNextRepairCost(0, operations, config.scalingFactor);
        }

        int punishment = 0;
        for (int i = 0; i < operations; i++) {
            int next = AnvilCostUtil.getNextRepairCost(punishment, i + 1, config.scalingFactor);
            if (next == punishment) break;
            punishment = next;
        }
        return punishment;
    }

    public static boolean bannedByEnchantmentTable(Enchantment enchantment) {
        return BlacklistConfigProvider.getEnchantTableEnchantsBlacklist().contains(enchantment);
    }

    public static boolean bannedByLibrarian(Enchantment enchantment) {
        return BlacklistConfigProvider.getLibrarianEnchantsBlacklist().contains(enchantment);
    }

    public static boolean bannedByRandomLevelEnchants(Enchantment enchantment) {
        return BlacklistConfigProvider.getRandomLevelEnchantsBlacklist().contains(enchantment);
    }
}
