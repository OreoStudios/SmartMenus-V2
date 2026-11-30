package com.oreo.modulith.integrations;

import com.oreo.SmartMenus;
import com.oreo.items.DefaultItemProvider;
import com.oreo.items.ItemProvider;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import java.util.function.Consumer;

@PluginModule(value = "integrations", dependencies = "core")
public final class IntegrationsModule implements MinecraftModule {
    public record Parameters(SmartMenus plugin, Consumer<ItemProvider> bridge) {}
    private final Parameters parameters;

    public IntegrationsModule(Parameters parameters) {
        this.parameters = parameters;
    }

    @Override public void enable(ModuleContext context) {
        DefaultItemProvider provider = new DefaultItemProvider(parameters.plugin());
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        parameters.bridge().accept(provider);
    }
}
