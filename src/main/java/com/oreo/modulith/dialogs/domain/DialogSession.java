package com.oreo.modulith.dialogs.domain;

import java.util.UUID;

public record DialogSession(UUID token, boolean claimed) {
    public DialogSession claim() { return new DialogSession(token, true); }
}
