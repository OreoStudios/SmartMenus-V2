package com.oreo.modulith.integrations.infra.essentials;

import com.oreo.modulith.integrations.api.EssentialsApi;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Uses the registered public OEssentials API, never its internal modules.
 * Legacy OreoEssentials is a fallback only when the new plugin is absent.
 * No external API class is linked or bundled into SmartMenus.
 */
public final class EssentialsBridge implements EssentialsApi {
    private static final String MODERN = "fr.elias.oessentials.api.";
    private static final String LEGACY = "fr.elias.oreoEssentials.modules.";
    private static final Class<?>[] STRING = {String.class};
    private static final Class<?>[] UUID_ARG = {UUID.class};
    private static final Class<?>[] NONE = {};

    private record Handle(Plugin owner, Class<?> contract, Object instance) {
        Object call(String method, Class<?>[] signature, Object... args) {
            if (!owner.isEnabled()) throw new IllegalStateException("Essentials provider disabled");
            try {
                return contract.getMethod(method, signature).invoke(instance, args);
            } catch (InvocationTargetException e) {
                throw new IllegalStateException("Essentials API call failed: " + method, e.getCause());
            } catch (ReflectiveOperationException | LinkageError e) {
                throw new IllegalStateException("Incompatible Essentials API: " + method, e);
            }
        }
        Handle child(String name, Object value) throws ClassNotFoundException {
            return value == null ? null : new Handle(owner, type(owner, name), value);
        }
    }

    private static Class<?> type(Plugin owner, String name) throws ClassNotFoundException {
        return Class.forName(name, false, owner.getClass().getClassLoader());
    }
    private static Plugin enabled(String name) {
        Plugin p = Bukkit.getPluginManager().getPlugin(name);
        return p != null && p.isEnabled() ? p : null;
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Handle registered(Plugin owner, String name) throws ClassNotFoundException {
        Class contract = type(owner, name);
        var registration = Bukkit.getServicesManager().getRegistration(contract);
        return registration == null || registration.getPlugin() != owner ? null
                : new Handle(owner, contract, registration.getProvider());
    }
    private static Handle modern(Plugin owner) throws ClassNotFoundException {
        return registered(owner, MODERN + "OEssentialsAPI");
    }
    private static Handle legacy(Plugin owner, String name, String fieldName) throws ReflectiveOperationException {
        Handle handle = registered(owner, name);
        if (handle != null) return handle;
        Class<?> current = owner.getClass();
        while (current != null) {
            try {
                Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(owner);
                return value == null ? null : new Handle(owner, type(owner, name), value);
            } catch (NoSuchFieldException ignored) { current = current.getSuperclass(); }
        }
        return null;
    }
    public String providerName() {
        if (enabled("OEssentials") != null) return "OEssentials";
        return enabled("OreoEssentials") != null ? "OreoEssentials (legacy)" : "none";
    }
    public boolean available() { return currencyHandle() != null; }
    public Object currencyHandle() {
        try {
            Plugin p = enabled("OEssentials");
            Handle h = p != null ? modern(p) : legacyCurrency();
            return h == null ? null : h.instance();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return null; }
    }
    private Handle legacyCurrency() throws ReflectiveOperationException {
        Plugin p = enabled("OreoEssentials");
        return p == null ? null : legacy(p, LEGACY + "currency.CurrencyService", "currencyService");
    }
    private Handle resolveWarps() throws ReflectiveOperationException {
        Plugin p = enabled("OEssentials");
        if (p != null) {
            Handle api = modern(p);
            return api == null ? null : api.child(MODERN + "IWarpsAPI", api.call("warps", NONE));
        }
        p = enabled("OreoEssentials");
        return p == null ? null : legacy(p, LEGACY + "warps.WarpService", "warpService");
    }
    public Object warpHandle() {
        try { Handle h = resolveWarps(); return h == null ? null : h.instance(); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return null; }
    }

    @Override public Currency currency(String id) {
        if (id == null || id.isBlank()) return null;
        try {
            Plugin p = enabled("OEssentials");
            if (p != null) {
                Handle api = modern(p);
                if (api == null) return null;
                Handle c = api.child(MODERN + "ICurrencyAPI", api.call("currency", STRING, id));
                if (c == null) return null;
                return currencyAdapter(c, c, id, true);
            }
            Handle service = legacyCurrency();
            if (service == null) return null;
            Handle metadata = service.child(LEGACY + "currency.Currency", service.call("getCurrency", STRING, id));
            return metadata == null ? null : currencyAdapter(service, metadata, id, false);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return null; }
    }

    @SuppressWarnings("unchecked")
    private static <T> CompletableFuture<T> future(Object value) {
        if (!(value instanceof CompletableFuture<?> f)) {
            return CompletableFuture.failedFuture(new IllegalStateException("Expected an asynchronous currency result"));
        }
        return (CompletableFuture<T>) f;
    }
    private Currency currencyAdapter(Handle service, Handle metadata, String id, boolean modern) {
        return new Currency() {
            @Override public String name() { return (String) metadata.call("getName", NONE); }
            @Override public String format(double amount) {
                return (String) metadata.call("format", new Class<?>[]{double.class}, amount);
            }
            @Override public CompletableFuture<Double> balance(UUID player) {
                try {
                    return future(modern ? service.call("getBalance", UUID_ARG, player)
                            : service.call("getBalance", new Class<?>[]{UUID.class, String.class}, player, id));
                } catch (RuntimeException e) { return CompletableFuture.failedFuture(e); }
            }
            @Override public CompletableFuture<Boolean> withdraw(UUID player, double amount) {
                if (!Double.isFinite(amount) || amount <= 0) return CompletableFuture.completedFuture(false);
                try {
                    return future(modern ? service.call("withdraw", new Class<?>[]{UUID.class, double.class}, player, amount)
                            : service.call("withdraw", new Class<?>[]{UUID.class, String.class, double.class}, player, id, amount));
                } catch (RuntimeException e) { return CompletableFuture.failedFuture(e); }
            }
        };
    }

    @Override public Warps warps() {
        try {
            Handle h = resolveWarps();
            if (h == null) return null;
            return new Warps() {
                @Override public Location getWarp(String name) { return (Location) h.call("getWarp", STRING, name); }
                @Override public boolean canUse(Player player, String name) {
                    return Boolean.TRUE.equals(h.call("canUse", new Class<?>[]{Player.class, String.class}, player, name));
                }
                @Override public String getWarpPermission(String name) {
                    if (h.contract().getName().equals(MODERN + "IWarpsAPI")) return null;
                    return (String) h.call("getWarpPermission", STRING, name);
                }
            };
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return null; }
    }
}
