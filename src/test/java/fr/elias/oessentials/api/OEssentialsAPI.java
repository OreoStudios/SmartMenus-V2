package fr.elias.oessentials.api;

/** Test-only fixture of the public methods used by SmartMenus. */
public interface OEssentialsAPI {
    ICurrencyAPI currency(String id);
    IWarpsAPI warps();
}
