package com.oreo.modulith.pagination.api.compat;

import com.oreo.modulith.pagination.api.PaginationApi;
import com.oreo.modulith.pagination.api.PaginationFactory;
import java.util.UUID;

/** Compatibility facade for the runtime-owned pagination service. */
public final class PageManager {
    private static volatile PaginationApi service = PaginationFactory.create();
    private PageManager() {}

    public static void bind(PaginationApi replacement) {
        service = replacement == null ? PaginationFactory.create() : replacement;
    }
    public static int getPage(UUID playerId, String guiId) {
        return service.getPage(playerId, guiId);
    }
    public static void setPage(UUID playerId, String guiId, int page) {
        service.setPage(playerId, guiId, page);
    }
    public static void resetPage(UUID playerId, String guiId) {
        service.resetPage(playerId, guiId);
    }
    public static void clearPlayer(UUID playerId) {
        service.clearPlayer(playerId);
    }
}
