package com.github.debris.debrisclient.feat;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import fi.dy.masa.malilib.config.options.ConfigStringList;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public enum DebugFlag {
    AUTO_PICK_UP_STRICT_MODE,
    ENCHANT_CRACKER_IGNORE_LOCAL_INFO,
    ENCHANT_CRACKER_LOG_STATE,
    SECTION_HANDLER_LOG_UNIDENTIFIED,
    ;

    public static final Map<String, DebugFlag> FLAG_NAME_MAP = Arrays.stream(values()).collect(Collectors.toMap(
            x -> x.name().toLowerCase(),
            x -> x
    ));

    private static final EnumSet<DebugFlag> ENABLED_FLAGS = EnumSet.noneOf(DebugFlag.class);

    public static void onListChange(ConfigStringList list) {
        ENABLED_FLAGS.clear();
        Set<String> difference = Sets.difference(FLAG_NAME_MAP.keySet(), ImmutableSet.copyOf(list.getStrings()));
        for (String s : difference) {
            ENABLED_FLAGS.add(FLAG_NAME_MAP.get(s));
        }
    }

    public boolean isEnabled() {
        return ENABLED_FLAGS.contains(this);
    }
}
