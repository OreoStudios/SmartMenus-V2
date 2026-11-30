package com.oreo.modulith.editor.api;

import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.entity.Player;

@ModuleApi("editor")
public interface EditorApi {
    void openEditor(Player player);
}
