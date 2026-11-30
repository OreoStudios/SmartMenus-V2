# SmartMenus 4.0 — MinecraftModulith migration

The target remains a single shaded Paper plugin JAR, using MinecraftModulith 0.7.0 from the Oreo Studios Maven repository. Preserve existing YAML, commands, permissions, public APIs and optional plugin integrations.

## Phase 1
The runtime starts the scripting module and injects its engine through the named API into the transitional legacy lifecycle module. The legacy lifecycle still owns features not yet extracted. Core configuration, cooldown storage, converter folder preparation, editor and Bedrock manager initialization now have transitional lifecycle modules. Animation sessions and pagination state have dedicated layered services. Do not expose independent module restart commands until legacy listeners, tasks, channels and static state have been isolated. JavaScript engine availability is unchanged.

## Layered module convention

Each extracted feature uses its own package root and `@ApplicationModule` declaration. The lifecycle class uses the same ID with `@PluginModule`. Only named `@ModuleApi` contracts cross module boundaries. A clean Maven build runs the Modulith annotation processor.

```text
com.oreo.modulith.<feature>/
  package-info.java    # explicit module boundary and allowed dependencies
  api/                 # named contracts, events and public parameter records
  domain/              # pure business rules and value types
  application/         # use cases and service orchestration
  infra/               # Paper, packets, Redis, filesystem and third-party adapters
  lifecycle/           # @PluginModule, resource ownership and typed composition
```

Add real implementation classes to each layer when needed; no empty placeholder packages. Scripting is the first layered module: SimpleExpression in domain, ScriptingService in application, Jsr223ScriptRuntime in infra, named ScriptingApi and ScriptingParameters, and ScriptingModule in lifecycle. The legacy scripting facade delegates to the single runtime-owned service.

Use the documented OCaml-inspired typed functors: each module gets its own parameter record or strategy interface. The composition root supplies parameters and resolves declared APIs through ModuleContext, rather than passing the entire SmartMenus plugin into every feature. The initial scripting adapter needs the Paper plugin for the existing script binding; the transitional legacy module receives typed startup/shutdown callbacks. Named instances via bind() are reserved for genuinely independent instances (e.g. distinct storage backends), not duplicate global managers.

## Target boundaries

| Module | Status | Intended responsibility |
| --- | --- | --- |
| Core | Transitional | Bootstrap, shared configuration, lifecycle |
| Inventory & rendering | Pending | Inventory session ownership and rendering |
| PacketEvents | Pending | Optional packet transport and cleanup |
| Native dialogs | Pending | Dialog sessions and callback validation |
| Scripting & conditions | Started | Script engine extracted; remaining conditions pending |
| Actions | Pending | Action execution and contracts |
| GUI animations | Started — viewer session ownership | Animation state and playback |
| Visual editor | Started — manager/listeners | Editor sessions and listeners |
| Bedrock integration | Started — manager lifecycle | Bedrock detection and presentation |
| Menu converters | Started — folder preparation only | Import and conversion |
| External integrations | Pending | Optional dependency adapters |
| Dynamic pagination | Started — viewer/menu page state | Page sources and viewer/target state |
| Redis & storage | Started — cooldown provider lifecycle | Persistence and connection lifecycle |

## Phase 2 — animation and pagination state

The existing static `GuiInventoryProvider` and `PageManager` entry points delegate to runtime-owned services through compatibility bindings. Each module has a package boundary, named API, typed functor input, application service and lifecycle cleanup. Pagination uses a pure zero-based PageIndex value object. The existing public animation controller, definition and playback classes remain compatible; their deeper package migration and the dynamic data-source adapters are still pending. No new scheduler task was added. The transitional facades have standalone fallback instances for callers outside a running plugin, and the module bindings are detached on shutdown.

## Acceptance gates
- Maven clean verify and shaded JAR inspection.
- Test startup ordering, failed startup cleanup, and compatibility APIs.
- Real Paper and Folia smoke tests; Geyser and PacketEvents present/absent.
- Verify inventories, dialogs, commands, animation, conversion and reload behavior.
- Extract modules incrementally with explicit APIs and dependency validation. No empty placeholder modules or unsupported hot-reload claims.
- Verify final shutdown and inventory restoration before merging or releasing.

This initial PR is not a completed migration or production-ready 4.0 release.
