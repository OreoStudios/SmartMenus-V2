package com.oreo.modulith.converters.domain;

import java.io.IOException;
import java.util.Locale;

public enum ConversionFormat {
    COMMAND_PANEL("commandpanel"), DELUXE_MENUS("deluxemenus"), ZMENUS("zmenus");
    private final String folder;
    ConversionFormat(String folder) { this.folder = folder; }
    public String folder() { return folder; }

    public static ConversionFormat parse(String type) throws IOException {
        if (type == null) throw new IOException("Missing converter type");
        return switch (type.toLowerCase(Locale.ROOT)) {
            case "cp", "commandpanel" -> COMMAND_PANEL;
            case "dm", "deluxemenus" -> DELUXE_MENUS;
            case "zm", "zmenus" -> ZMENUS;
            default -> throw new IOException("Unknown converter type: " + type);
        };
    }
}
