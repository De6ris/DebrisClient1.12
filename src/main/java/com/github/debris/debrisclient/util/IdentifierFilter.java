package com.github.debris.debrisclient.util;

import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class IdentifierFilter {
    private final List<Rule> rules;

    private IdentifierFilter(List<Rule> rules) {
        this.rules = rules;
    }

    public static IdentifierFilter compile(List<String> patterns) {
        List<Rule> list = new ArrayList<>(patterns.size());
        for (String pattern : patterns) {
            Rule rule = Rule.compile(pattern);
            if (rule != null) list.add(rule);
        }
        return new IdentifierFilter(list);
    }

    public boolean matches(ResourceLocation identifier) {
        return this.matches(identifier.getNamespace(), identifier.getPath());
    }

    public boolean matches(String namespace, String path) {
        return this.rules.stream().anyMatch(r -> r.matches(namespace, path));
    }

    private static class Rule {
        @Nullable
        private final String namespace;
        @Nullable
        private final String path;

        private Rule(String namespace, String path) {
            this.namespace = namespace;
            this.path = path;
        }

        @Nullable
        private static Rule compile(String pattern) {
            String[] split = pattern.split(":");
            if (split.length != 2) return null;
            String namespace = split[0];
            String path = split[1];
            if (namespace.equals("*")) namespace = null;
            if (path.equals("*")) path = null;
            return new Rule(namespace, path);
        }

        @SuppressWarnings("RedundantIfStatement")
        public boolean matches(String namespace, String path) {
            if (this.namespace != null && !this.namespace.equals(namespace)) return false;
            if (this.path != null && !this.path.equals(path)) return false;
            return true;
        }
    }
}
