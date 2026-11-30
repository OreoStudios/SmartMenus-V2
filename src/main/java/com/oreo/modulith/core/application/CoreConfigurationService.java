package com.oreo.modulith.core.application;

import com.oreo.modulith.core.api.CoreConfigurationApi;
import com.oreo.modulith.core.domain.DefaultGuiResources;
import com.oreo.modulith.core.infra.PaperConfigurationAdapter;
import com.oreo.modulith.core.api.util.MessageManager;
import java.nio.file.Path;

public final class CoreConfigurationService implements CoreConfigurationApi {
    private final PaperConfigurationAdapter adapter;
    private MessageManager messages;
    public CoreConfigurationService(PaperConfigurationAdapter adapter) { this.adapter = adapter; }
    public MessageManager initialize() {
        messages = adapter.initialize();
        if (regenerateDefaultGuis()) DefaultGuiResources.PATHS.forEach(adapter::copyResource);
        return messages;
    }
    @Override public Path dataDirectory() { return adapter.dataDirectory(); }
    @Override public boolean regenerateDefaultGuis() { return adapter.regenerateDefaultGuis(); }
    @Override public void reloadMessages() { messages.reload(); }
}
