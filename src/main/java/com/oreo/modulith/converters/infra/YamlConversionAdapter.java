package com.oreo.modulith.converters.infra;

import com.oreo.modulith.converters.infra.formats.CommandPanelConverter;
import com.oreo.modulith.converters.infra.formats.DeluxeMenusConverter;
import com.oreo.modulith.converters.infra.formats.ZMenusConverter;
import com.oreo.modulith.converters.domain.ConversionFormat;
import java.io.File;
import java.io.IOException;

public final class YamlConversionAdapter {
    public File convert(ConversionFormat format, File input, File output) throws IOException {
        return switch (format) {
            case COMMAND_PANEL -> CommandPanelConverter.convert(input, output, null);
            case DELUXE_MENUS -> DeluxeMenusConverter.convert(input, output, null);
            case ZMENUS -> ZMenusConverter.convert(input, output, null);
        };
    }
}
