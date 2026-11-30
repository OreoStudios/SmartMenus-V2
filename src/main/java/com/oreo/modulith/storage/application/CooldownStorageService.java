package com.oreo.modulith.storage.application;

import com.oreo.modulith.storage.api.CooldownStorageApi;
import com.oreo.modulith.storage.api.provider.CooldownProvider;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/** Single owner of the configured provider and its shutdown. */
public final class CooldownStorageService implements CooldownProvider, CooldownStorageApi {
    private final CooldownProvider delegate;
    private final AtomicBoolean closed = new AtomicBoolean();
    public CooldownStorageService(CooldownProvider delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    private void checkOpen() {
        if (closed.get()) throw new IllegalStateException("Cooldown storage is closed");
    }
    @Override public long remainingMillis(String id, UUID player) {
        checkOpen();
        return delegate.remainingMillis(id, player);
    }
    @Override public void apply(String id, UUID player, long durationMillis) {
        checkOpen();
        delegate.apply(id, player, durationMillis);
    }
    @Override public void clear(String id, UUID player) {
        checkOpen();
        delegate.clear(id, player);
    }
    @Override public void shutdown() {
        if (closed.compareAndSet(false, true)) delegate.shutdown();
    }
}
