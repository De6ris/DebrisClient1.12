package com.github.debris.debrisclient.event.forge;

import com.github.debris.debrisclient.ModReference;
import com.github.debris.debrisclient.config.DCConfig;
import com.github.debris.debrisclient.feat.enchant.EnchantSystem;
import com.github.debris.debrisclient.localization.TooltipText;
import com.github.debris.debrisclient.util.EnchantUtil;
import com.github.debris.debrisclient.util.StringUtil;
import fi.dy.masa.malilib.util.GuiUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

public class TooltipListener {
    // old
    private static final ResourceLocation XP_BOOK = new ResourceLocation("xpbook", "xp_book");
    // new
    private static final ResourceLocation XP_TOME = new ResourceLocation("xpbook", "xp_tome");

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!DCConfig.ExtraTooltip.getBooleanValue()) return;
        if (!GameSettings.isKeyDown(Minecraft.getMinecraft().gameSettings.keyBindSneak)) return;

        ItemStack itemStack = event.getItemStack();
        if (itemStack.isEmpty()) return;

        Item item = itemStack.getItem();
        @Nullable ResourceLocation id = Item.REGISTRY.getNameForObject(item);

        List<String> toolTip = event.getToolTip();

        if (item == Items.ENCHANTED_BOOK) {
            addEnchantedBookTooltip(itemStack, toolTip);
        }

        addAnvilPunishTooltip(toolTip, itemStack);

        addXpTomeTooltip(id, toolTip, itemStack);

        addEnchantabilityTooltip(toolTip, itemStack);
    }

    private static void addEnchantedBookTooltip(ItemStack itemStack, List<String> toolTip) {
        Map<Enchantment, Integer> enchantments = EnchantUtil.getEnchantments(itemStack);
        toolTip.add(TooltipText.ENCHANTMENT_COST.formatChinese(EnchantUtil.getCost(enchantments)));

        if (enchantments.size() == 1) {
            Enchantment enchantment = EnchantUtil.getFirstEnchantment(enchantments);

            List<Enchantment> conflict = EnchantUtil.getConflicts(enchantment);
            if (!conflict.isEmpty()) {
                toolTip.add(TooltipText.ENCHANTMENT_CONFLICT.formatChinese(StringUtil.translateEnchantments(conflict)));
            }
        }
    }

    private static void addAnvilPunishTooltip(List<String> toolTip, ItemStack itemStack) {
        if (ModReference.hasMod(ModReference.ENCHANTMENT_CONTROL)) return;
        int punishment = EnchantSystem.getPunishment(itemStack);
        if (punishment > 0) {
            int operations = EnchantSystem.getInstance().asOperation(itemStack);
            toolTip.add(TooltipText.ANVIL_PUNISHMENT.formatChinese(punishment, operations));
        }
    }

    @SuppressWarnings("DataFlowIssue")
    private static void addXpTomeTooltip(@Nullable ResourceLocation id, List<String> toolTip, ItemStack itemStack) {
        int level = -1;
        if (XP_BOOK.equals(id)) {
            level = EnchantUtil.getLevelForExperience(1395 - itemStack.getItemDamage());
        }
        if (XP_TOME.equals(id) && itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("xp")) {
            level = EnchantUtil.getLevelForExperience(itemStack.getTagCompound().getInteger("xp"));
        }
        if (level != -1) {
            toolTip.add(TooltipText.EQUIVALENT_LEVEL.formatChinese(level));
        }
    }

    private static void addEnchantabilityTooltip(List<String> toolTip, ItemStack itemStack) {
        if (itemStack.isEmpty() || !itemStack.isItemEnchantable()) return;

        GuiScreen screen = GuiUtils.getCurrentScreen();
        if (!(screen instanceof GuiEnchantment)) return;
        GuiEnchantment guiEnchantment = (GuiEnchantment) screen;

        ContainerEnchantment container = (ContainerEnchantment) guiEnchantment.inventorySlots;
        int level = container.enchantLevels[2];
        if (level <= 0) return;

        int i = itemStack.getItem().getItemEnchantability(itemStack);
        level = level + 1 + 2 * ((int) i / 4);
        float f = 0.15F;// right half open interval
        float intermediate = (float) level + (float) level * f;
        // not precise if intermediate % 1 == 0.5f
        level = MathHelper.clamp(Math.round(intermediate), 1, Integer.MAX_VALUE);
        toolTip.add(TooltipText.MAX_ENCHANTABILITY.formatChinese(level));
    }
}
