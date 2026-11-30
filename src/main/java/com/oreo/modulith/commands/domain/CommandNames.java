package com.oreo.modulith.commands.domain;

import java.util.*;

public final class CommandNames {
    private CommandNames() {}
    public static List<String> normalize(List<String> raw) {
        List<String> out = new ArrayList<>();
        for (String s : raw) {
            if (s == null) continue;
            String v = s.trim();
            if (v.isEmpty()) continue;
            if (v.startsWith("/")) v = v.substring(1);
            v = v.toLowerCase(Locale.ENGLISH);
            v = v.replaceAll("[^\\p{L}0-9_:\\-]", "");
            if (!v.isEmpty()) out.add(v);
        }
        LinkedHashSet<String> set = new LinkedHashSet<>(out);
        return new ArrayList<>(set);
    }

}
