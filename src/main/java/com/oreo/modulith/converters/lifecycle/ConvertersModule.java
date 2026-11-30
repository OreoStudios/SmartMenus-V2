package com.oreo.modulith.converters.lifecycle;

import com.oreo.modulith.converters.api.ConversionApi;
import com.oreo.modulith.converters.api.ConversionParameters;
import com.oreo.modulith.converters.application.ConversionService;
import com.oreo.modulith.converters.infra.YamlConversionAdapter;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("converters")
public final class ConvertersModule implements MinecraftModule {
    private final ConversionParameters parameters;
    public ConvertersModule(ConversionParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) throws java.io.IOException {
        var service = new ConversionService(parameters.dataDirectory(), new YamlConversionAdapter());
        service.prepareDirectories();
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.services().publish(ConversionApi.class, service);
        parameters.bridge().accept(service);
    }
}
