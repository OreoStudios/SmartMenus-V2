package com.oreo.modulith.integrations.lifecycle;

import com.oreo.modulith.integrations.api.IntegrationApi;
import com.oreo.modulith.integrations.api.IntegrationParameters;
import com.oreo.modulith.integrations.infra.PaperIntegrationAdapter;
import com.oreo.modulith.integrations.infra.OreoPluginListener;
import dev.oreo.modulith.paper.PaperPlatform;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("integrations")
public final class IntegrationsModule implements MinecraftModule {
    private final IntegrationParameters parameters;
    public IntegrationsModule(IntegrationParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        var service = new PaperIntegrationAdapter(parameters.plugin(), event -> context.events().publish(event));
        context.platform(PaperPlatform.class).registerListener(context, new OreoPluginListener(service));
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.services().publish(IntegrationApi.class, service);
        parameters.bridge().accept(service);
    }
}
