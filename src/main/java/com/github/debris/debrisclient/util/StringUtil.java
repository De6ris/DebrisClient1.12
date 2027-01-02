package com.github.debris.debrisclient.util;

import com.github.debris.debrisclient.config.api.IConfigEnum;
import com.github.debris.debrisclient.config.options.ConfigEnumEntryWrapper;
import com.google.common.base.CaseFormat;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.config.options.IConfigBase;
import fi.dy.masa.malilib.config.options.IConfigOptionList;
import fi.dy.masa.malilib.gui.GuiBase;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.biome.Biome;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.stream.Collectors;

public class StringUtil {
    private static final Logger LOGGER = LogManager.getLogger(StringUtil.class);

    public static List<String> commentSearch(IConfigBase config) {
        if (config == null) {
            return Collections.emptyList();
        }
        List<String> strings = new ArrayList<>();
        String name = config.getName().toLowerCase();
        strings.add(name);
        String prettyName = config.getPrettyName().toLowerCase();
        if (!prettyName.equals(name)) strings.add(prettyName);
        String comment = config.getComment();
        if (comment != null) strings.add(comment);
        return strings;
    }

    public static String translateItem(Item item) {
        return translate(item.getTranslationKey() + ".name");
    }

    public static String translateItemStack(ItemStack stack) {
        return translate(stack.getTranslationKey() + ".name");
    }

    public static String translate(String key) {
        return I18n.format(key);
    }

    public static String translate(String key, Object... objects) {
        return I18n.format(key, objects);
    }

    public static String translateFallback(String key, String fallback) {
        String format = I18n.format(key);
        if (format.equals(key)) {
            return fallback;
        }
        return format;
    }

    public static boolean hasTranslationKey(String key) {
        return I18n.hasKey(key);
    }

    public static List<String> createOptionListTooltip(IConfigOptionList config) {
        IConfigOptionListEntry defaultEntry = config.getDefaultOptionListValue();
        IConfigOptionListEntry currentEntry = config.getOptionListValue();
        List<IConfigOptionListEntry> entries;

        if (config instanceof IConfigEnum) {
            IConfigEnum<?> configEnum = (IConfigEnum<?>) config;
            List<? extends ConfigEnumEntryWrapper<?>> wrappers = configEnum.getWrappers();
            entries = GenericsUtil.cast(wrappers);
        } else {
            entries = collectAllEntries(defaultEntry);
        }

        return mapTooltip(entries, defaultEntry, currentEntry);
    }

    private static List<IConfigOptionListEntry> collectAllEntries(IConfigOptionListEntry defaultEntry) {
        List<IConfigOptionListEntry> list = new ArrayList<>();
        list.add(defaultEntry);
        IConfigOptionListEntry next = defaultEntry.cycle(true);
        while (next != defaultEntry) {
            list.add(next);
            next = next.cycle(true);
        }
        return list;
    }

    private static List<String> mapTooltip(List<IConfigOptionListEntry> entries, IConfigOptionListEntry defaultEntry, IConfigOptionListEntry currentEntry) {
        List<String> hover = new ArrayList<>();
        hover.add(StringUtil.translate("config.enum.tooltip.available") + ":");
        for (IConfigOptionListEntry entry : entries) {
            if (entry == defaultEntry) {
                hover.add(GuiBase.TXT_AQUA + entry.getDisplayName() + "<--" + StringUtil.translate("config.enum.tooltip.default"));
            } else if (entry == currentEntry) {
                hover.add(GuiBase.TXT_GREEN + entry.getDisplayName() + "<--" + StringUtil.translate("config.enum.tooltip.current"));
            } else {
                hover.add(entry.getDisplayName());
            }
        }
        return hover;
    }

    public static String translateEnchantment(Enchantment enchantment) {
        return translate(enchantment.getName());
    }

    public static String translateEnchantments(Collection<Enchantment> enchantments) {
        List<String> strings = enchantments.stream().map(StringUtil::translateEnchantment).collect(Collectors.toList());
        return StringUtils.join(strings, ", ");
    }

    public static String translateEnchantmentData(Collection<EnchantmentData> enchantmentData) {
        List<String> strings = enchantmentData.stream().map(StringUtil::translateEnchantmentData).collect(Collectors.toList());
        return StringUtils.join(strings, ", ");
    }

    public static String translateEnchantmentData(EnchantmentData enchantmentData) {
        return enchantmentData.enchantment.getTranslatedName(enchantmentData.enchantmentLevel);
    }

    public static String translateEnchantmentMap(Map<Enchantment, Integer> map) {
        List<String> strings = map.entrySet().stream()
                .map(x -> translateEnchantmentNoSpace(x.getKey(), x.getValue()))
                .map(x -> x + TextFormatting.RESET)
                .collect(Collectors.toList());
        return "[" + StringUtils.join(strings, ", ") + "]";
    }

    public static String translateEnchantmentNoSpace(Enchantment enchantment, int level) {
        String name = translate(enchantment.getName());
        if (enchantment.isCurse()) {
            name = TextFormatting.RED + name;
        }
        return level == 1 && enchantment.getMaxLevel() == 1 ? name : name + translate("enchantment.level." + level);
    }

    public static String translateBiome(Biome biome) {
        ResourceLocation registryName = biome.getRegistryName();
        if (registryName != null) {
            return translateFallback("biome." + registryName + ".name", biome.getBiomeName());
        } else {
            return translateFallback("biome." + biome.getBiomeName() + ".name", biome.getBiomeName());
        }
    }

    public static <T extends Enum<T>> String convertEnumClassName(Class<T> clazz) {
        String simpleName = clazz.getSimpleName();
        return CaseFormat.UPPER_CAMEL
                .converterTo(CaseFormat.LOWER_UNDERSCORE)
                .convert(simpleName);
    }

    public static List<String> joinToLines(List<String> strings, String separator, int lineCapacity) {
        int size = strings.size();
        List<String> lines = new ArrayList<>(size / lineCapacity + 1);

        StringBuilder builder = new StringBuilder();
        for (int i = 1; i <= size; i++) {
            builder.append(strings.get(i - 1));
            if (i % lineCapacity == 0 || i == size) {
                lines.add(builder.toString());
                builder = new StringBuilder();
            } else {
                builder.append(separator);
            }
        }
        return lines;
    }

    public static String colored(boolean b, String s) {
        return b ? TextFormatting.GREEN + s : TextFormatting.RED + s;
    }

    public static int naturalCompare(String s1, String s2) {
        int i = 0, j = 0;
        int n1 = s1.length(), n2 = s2.length();

        while (i < n1 && j < n2) {
            char c1 = s1.charAt(i);
            char c2 = s2.charAt(j);

            if (Character.isDigit(c1) && Character.isDigit(c2)) {
                int start1 = i, start2 = j;
                while (i < n1 && Character.isDigit(s1.charAt(i))) i++;
                while (j < n2 && Character.isDigit(s2.charAt(j))) j++;
                String num1 = s1.substring(start1, i);
                String num2 = s2.substring(start2, j);

                String a = num1.replaceFirst("^0+", "");
                String b = num2.replaceFirst("^0+", "");
                if (a.length() != b.length()) {
                    return Integer.compare(a.length(), b.length());
                }
                int cmp = a.compareTo(b);
                if (cmp != 0) return cmp;

                if (num1.length() != num2.length()) {
                    return Integer.compare(num2.length(), num1.length());
                }
            } else {
                if (c1 != c2) return Character.compare(c1, c2);
                i++;
                j++;
            }
        }
        return Integer.compare(n1 - i, n2 - j);
    }
}
