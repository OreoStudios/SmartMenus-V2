package com.oreo.modulith.converters;

import com.oreo.SmartMenus;
import com.oreo.converter.CommandPanelConverter;
import com.oreo.converter.DeluxeMenusConverter;
import com.oreo.converter.ZMenusConverter;
import com.oreo.modulith.converters.api.ConversionApi;
import java.util.function.Consumer;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import java.io.IOException;
import java.nio.file.Files;

@PluginModule("converters")
public final class ConvertersModule implements MinecraftModule {
    public record Parameters(SmartMenus plugin, Consumer<ConversionApi> bridge) {}
    private final Parameters parameters;

    public ConvertersModule(Parameters parameters) {
        this.parameters = parameters;
    }

    @Override public void enable(ModuleContext context) throws IOException {
        for (String directory : new String[] {
                "converter/commandpanel", "converter/deluxemenus",
                "converter/zmenus", "guis/converted"}) {
            Files.createDirectories(parameters.plugin().getDataFolder().toPath().resolve(directory));
        }
        ConversionApi service = (type, input, output) -> switch (type) {
            case "cp", "commandpanel" -> CommandPanelConverter.convert(input, output, null);
            case "dm", "deluxemenus" -> DeluxeMenusConverter.convert(input, output, null);
            case "zm", "zmenus" -> ZMenusConverter.convert(input, output, null);
            default -> throw new IOException("Unknown converter type: " + type);
        };
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.services().publish(ConversionApi.class, service);
        parameters.bridge().accept(service);
    }
}
