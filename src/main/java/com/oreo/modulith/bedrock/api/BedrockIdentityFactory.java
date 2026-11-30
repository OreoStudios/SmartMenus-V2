package com.oreo.modulith.bedrock.api;

import com.oreo.SmartMenus;
import com.oreo.modulith.bedrock.infra.FloodgateDetector;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("identity")
public final class BedrockIdentityFactory {
    private BedrockIdentityFactory() {}
    public static BedrockIdentity create(SmartMenus plugin) { return new FloodgateDetector(plugin); }
}
