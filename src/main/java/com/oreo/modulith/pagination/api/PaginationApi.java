package com.oreo.modulith.pagination.api;

import dev.oreo.modulith.core.ModuleApi;
import java.util.UUID;

/** Viewer and menu scoped pagination state. */
@ModuleApi("pages")
public interface PaginationApi {
    int getPage(UUID viewer, String menu);
    void setPage(UUID viewer, String menu, int page);
    void resetPage(UUID viewer, String menu);
    void clearPlayer(UUID viewer);
    void clear();
}
