package com.oreo.modulith.actions.application;

import com.oreo.modulith.actions.api.execution.Action;
import com.oreo.modulith.actions.api.extension.SmartMenusAPI.ConditionParser;
import com.oreo.modulith.actions.api.ActionRegistryApi;
import com.oreo.modulith.actions.domain.CustomTypeName;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class ActionRegistryService implements ActionRegistryApi {
    private final Map<String, Function<Map<String, Object>, Action>> actions = new ConcurrentHashMap<>();
    private final Map<String, ConditionParser> conditions = new ConcurrentHashMap<>();

    @Override public String registerAction(String name, Function<Map<String, Object>, Action> factory) {
        String key = new CustomTypeName(name).value();
        actions.put(key, factory);
        return key;
    }
    @Override public void unregisterAction(String name) { actions.remove(new CustomTypeName(name).value()); }
    @Override public String registerCondition(String name, ConditionParser factory) {
        String key = new CustomTypeName(name).value();
        conditions.put(key, factory);
        return key;
    }
    @Override public void unregisterCondition(String name) { conditions.remove(new CustomTypeName(name).value()); }
    @Override public Map<String, Function<Map<String, Object>, Action>> actionFactories() {
        return Collections.unmodifiableMap(actions);
    }
    @Override public Map<String, ConditionParser> conditionFactories() {
        return Collections.unmodifiableMap(conditions);
    }
    @Override public void clear() { actions.clear(); conditions.clear(); }
}
