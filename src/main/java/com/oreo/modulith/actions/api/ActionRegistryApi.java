package com.oreo.modulith.actions.api;

import com.oreo.modulith.actions.api.execution.Action;
import com.oreo.modulith.actions.api.extension.SmartMenusAPI.ConditionParser;
import dev.oreo.modulith.core.ModuleApi;
import java.util.Map;
import java.util.function.Function;

@ModuleApi("types")
public interface ActionRegistryApi {
    String registerAction(String name, Function<Map<String, Object>, Action> factory);
    void unregisterAction(String name);
    String registerCondition(String name, ConditionParser factory);
    void unregisterCondition(String name);
    Map<String, Function<Map<String, Object>, Action>> actionFactories();
    Map<String, ConditionParser> conditionFactories();
    void clear();
}
