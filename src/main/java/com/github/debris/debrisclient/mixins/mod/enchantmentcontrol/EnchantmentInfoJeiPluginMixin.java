package com.github.debris.debrisclient.mixins.mod.enchantmentcontrol;

import com.github.debris.debrisclient.config.DCConfig;
import com.github.debris.debrisclient.localization.TooltipText;
import com.github.debris.debrisclient.unsafe.mod.EnchantmentControlAccess;
import com.github.debris.debrisclient.util.StringUtil;
import com.llamalad7.mixinextras.sugar.Local;
import enchantmentcontrol.compat.jei.EnchantmentInfoJeiPlugin;
import mezz.jei.api.IModRegistry;
import net.minecraft.enchantment.Enchantment;
import org.apache.commons.lang3.StringUtils;
import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = EnchantmentInfoJeiPlugin.class, remap = false)
public class EnchantmentInfoJeiPluginMixin {
    @SuppressWarnings("LocalMayUseName")
    @Inject(
            method = "addDescription",
            remap = false,
            at = @At(
                    value = "FIELD",
                    target = "Lenchantmentcontrol/config/folders/CompatConfig$JeiCompatConfig;jeiRarityTreasureInfo:Z",
                    remap = false,
                    opcode = Opcodes.GETFIELD
            )
    )
    private static void addObtainingInfo(IModRegistry registry, Enchantment enchantment, int lvl, CallbackInfo ci, @Local List<String> desc) {
        if (DCConfig.ExtraTooltip.getBooleanValue()) {
            List<String> obtainingWays = new ArrayList<>(3);
            obtainingWays.add(StringUtil.colored(!EnchantmentControlAccess.bannedByEnchantmentTable(enchantment), TooltipText.ENCHANTMENT_OBTAINING_ENCHANTMENT_TABLE.formatChinese()));
            obtainingWays.add(StringUtil.colored(!EnchantmentControlAccess.bannedByLibrarian(enchantment), TooltipText.ENCHANTMENT_OBTAINING_LIBRARIAN.formatChinese()));
            obtainingWays.add(StringUtil.colored(!EnchantmentControlAccess.bannedByRandomLevelEnchants(enchantment), TooltipText.ENCHANTMENT_OBTAINING_RANDOM_LEVEL_ENCHANTS.formatChinese()));
            desc.add(TooltipText.ENCHANTMENT_OBTAINING.formatChinese(StringUtils.join(obtainingWays.toArray(), ", ")));
        }
    }

}
