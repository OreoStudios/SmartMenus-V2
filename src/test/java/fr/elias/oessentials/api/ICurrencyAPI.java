package fr.elias.oessentials.api;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Test-only public contract fixture. */
public interface ICurrencyAPI {
    String getName();
    String format(double amount);
    CompletableFuture<Double> getBalance(UUID player);
    CompletableFuture<Boolean> withdraw(UUID player, double amount);
}
