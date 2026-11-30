package com.oreo.modulith.pagination.application;

import com.oreo.modulith.pagination.api.PaginationApi;
import com.oreo.modulith.pagination.domain.PageIndex;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PaginationService implements PaginationApi {
    private final Map<UUID, Map<String, Integer>> pages = new ConcurrentHashMap<>();
    @Override public int getPage(UUID viewer, String menu) {
        Map<String, Integer> state = pages.get(viewer);
        return state == null ? 0 : state.getOrDefault(menu, 0);
    }
    @Override public void setPage(UUID viewer, String menu, int page) {
        pages.compute(viewer, (id, state) -> {
            Map<String, Integer> current = state == null ? new ConcurrentHashMap<>() : state;
            current.put(menu, new PageIndex(page).value());
            return current;
        });
    }
    @Override public void resetPage(UUID viewer, String menu) {
        pages.computeIfPresent(viewer, (id, state) -> {
            state.remove(menu);
            return state.isEmpty() ? null : state;
        });
    }
    @Override public void clearPlayer(UUID viewer) { pages.remove(viewer); }
    @Override public void clear() { pages.clear(); }
}
