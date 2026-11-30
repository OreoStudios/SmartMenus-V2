# SmartMenus 4.0 — MinecraftModulith architecture

SmartMenus remains a single shaded Paper plugin JAR, built on MinecraftModulith 0.7.0 from the Oreo Studios Maven repository. Existing YAML paths, permissions, commands and optional integrations are retained. The 4.0 package migration changes Java fully-qualified class names; third-party Java integrations must update imports and recompile. The release version is 4.0. It is published as a regular GitHub release; live-server acceptance remains outstanding.

## Composition and layers

`SmartMenus.onEnable()` is the production composition root: it registers fourteen typed functors with PaperModulith. Startup is dependency-ordered; shutdown runs lifecycle-owned cleanup in reverse order. The transitional legacy module is a test fixture only, not part of the production graph or JAR.

Each feature root declares its identity and dependencies in `package-info.java` using `@ApplicationModule`. Its lifecycle class uses the matching `@PluginModule` identity. Named `@ModuleApi` contracts expose module services. Typed parameter records carry the inputs of each functor; named dependency resolution is performed through ModuleContext. The Maven annotation processor checks the declared boundaries.

```text
com.oreo.modulith.<feature>/
  package-info.java  # boundary and declared dependencies
  api/               # named contracts, events, typed parameters
  domain/            # pure business rules and value types
  application/       # service orchestration and state ownership
  infra/             # Paper, packet, storage and third-party adapters
  lifecycle/         # module startup, publication and cleanup
```

Only layers with actual responsibilities are created. No empty placeholder packages or duplicate providers are needed. Named instances via bind() are useful for genuinely independent instances, not duplicate global managers.

## Production feature graph

| Module ID | Responsibility now owned by the module | Declared prerequisites |
| --- | --- | --- |
| core | Configuration, bundled resources and messages | — |
| storage | Cooldown provider selection, delegation and shutdown | core |
| scripting | Script engine and expression domain rules | — |
| converters | Menu import dispatch and conversion directories | — |
| actions | Action/condition registry, compatibility API and plugin channel | scripting::engine |
| integrations | Item provider, OreoEssentials readiness and hook lifecycle | core::configuration |
| packets | Optional PacketEvents renderer service | — |
| dialogs | Native dialog sessions and single-use response claims | — |
| animations | Viewer-specific animation controller ownership | — |
| pagination | Page state and Paper dynamic-source generation | — |
| inventory | GUI/pattern/item-level managers, rendering selection, listeners, navigation, arguments, chat prompts and restoration | core::configuration, storage::cooldowns, actions::types, integrations::items, packets::renderer, scripting::engine, animations::sessions, pagination::pages, pagination::sources, dialogs::sessions |
| editor | Editor manager, session service and listeners | inventory::menus |
| bedrock | Floodgate detection and Bedrock forms | inventory::menus |
| commands | Root command, dynamic aliases and integration-ready refresh | inventory::menus, editor::editor, bedrock::forms, converters::conversion, integrations::items, integrations::events |

Integration readiness is communicated through the MinecraftModulith event bus: integrations publishes OreoIntegrationReady; commands subscribes and rebuilds menus and aliases.

## Compatibility and state ownership

The old public script, pagination, animation lookup, navigation, argument and chat-prompt entry points delegate to runtime-owned services. Standalone fallback instances preserve pre-bootstrap behavior, and the bindings are detached on shutdown. Chat inputs and dialog responses are consumed once; a stale response cannot claim a replacement session. Cooldown storage owns exactly one selected backend (YAML, PDC or Redis).

All former standalone SmartMenus implementation packages are now physically located inside their owning module roots. No production Java implementation under com.oreo may remain outside com.oreo.modulith except the plugin entry point. Concrete compatibility APIs keep their behavior, but package names have changed for 4.0. Named interfaces declare source access to shared menu models, action contracts, rendering seams and other required types; uses selectors do not add lifecycle startup edges. Direct calls through the plugin facade and several exported concrete adapter types remain architectural debt. The external SmartInvs scheduler adapter retains its third-party package until its compatibility contract is verified. Inventory restoration and Folia thread ownership require real-server testing. JavaScript engine availability is unchanged.

## Verification

Run `mvn -B -ntp clean verify` with Java 21. The architecture regression test validates the fourteen annotated production boundaries and their dependency graph. Service tests cover state isolation, callback claims, startup/failed-start cleanup, storage shutdown and compatibility behavior. CI also inspects the shaded JAR for the runtime, all fourteen module boundaries and lifecycle classes, and rejects production leakage of the legacy test fixture or any former standalone package. CI also checks source ownership.

Before a production release, test real Paper and Folia startup/shutdown, menu open/close and inventory restoration, native dialogs, Geyser/Floodgate, optional PacketEvents and dependency-present/absent cases, storage backends, converters, animations, editor and reload. The Maven suite does not establish those live-server guarantees or certify independent hot restart of every module.
