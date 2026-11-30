package com.oreo.modulith.core.lifecycle;

import com.oreo.modulith.core.api.CoreConfigurationApi;
import com.oreo.modulith.core.api.CoreParameters;
import com.oreo.modulith.core.application.CoreConfigurationService;
import com.oreo.modulith.core.infra.PaperConfigurationAdapter;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("core")
public final class CoreModule implements MinecraftModule {
    private final CoreParameters parameters;
    public CoreModule(CoreParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        var service = new CoreConfigurationService(new PaperConfigurationAdapter(parameters.plugin()));
        var messages = service.initialize();
        context.lifecycle().onClose(() -> parameters.messages().accept(null));
        context.services().publish(CoreConfigurationApi.class, service);
        parameters.messages().accept(messages);
    }
}
