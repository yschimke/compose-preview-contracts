// The compose-preview wire contracts, extracted from yschimke/compose-ai-tools.
//
// What is here is the closure of the client-facing protocol modules — the shapes a
// preview client (the VS Code extension, an extracted `compose-preview serve`, any other
// consumer) needs in order to speak to the daemon — and nothing that implements them.
// See README.md for why `render-session-api` is NOT here.
pluginManagement {
  includeBuild("build-logic")
  repositories {
    // Google Maven first, scoped to its own groups, so AGP and androidx never reach the plugin
    // portal or Central: under load those answer a miss with HTTP 429, which fails the build,
    // instead of the 404 that would have moved on to Google.
    google {
      mavenContent {
        includeGroupAndSubgroups("androidx")
        includeGroupAndSubgroups("com.android")
        includeGroupAndSubgroups("com.google")
      }
    }
    gradlePluginPortal()
    mavenCentral()
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
  repositories {
    google {
      mavenContent {
        includeGroupAndSubgroups("androidx")
        includeGroupAndSubgroups("com.android")
        includeGroupAndSubgroups("com.google")
      }
    }
    mavenCentral()
  }
}

rootProject.name = "compose-preview-contracts"

// ---- the wire contracts -------------------------------------------------------------------

// The daemon's JSON-RPC request/response/notification shapes, the stream frame header and the
// reason enums that ride on it. Shape, never behaviour.
include(":daemon-protocol")

project(":daemon-protocol").projectDir = file("daemon/protocol")

// The device catalog. A client resolves the same table the backend renders against.
include(":daemon-devices")

project(":daemon-devices").projectDir = file("daemon/devices")

// The agent-grant vocabulary. Both ends of `--agent-grants` speak it: the server mints, the
// client asks.
include(":agent-grant-protocol")

project(":agent-grant-protocol").projectDir = file("api/agent-grant-protocol")

// The shared v1 wire vocabulary for the standalone Compose UI builder. Browser, server and MCP
// clients all compile against these shapes; reducers, persistence and transports stay in their
// owning implementation repositories.
include(":ui-builder-protocol")

project(":ui-builder-protocol").projectDir = file("api/ui-builder-protocol")

// The design-guideline vocabulary: a catalog's rules and pictures, the request a guidelines model
// is sent and the recorded result. The UI builder, the CLI, VS Code previews, the preview server
// and the preview-diff workflow all check guidelines, so the shapes live here rather than in any
// one of them.
include(":design-guidelines-protocol")

project(":design-guidelines-protocol").projectDir = file("api/design-guidelines-protocol")

// The catalog wire types: the component record discovery writes (`components.json`), the
// UI-builder policy a catalog authors and the builder catalog generated from both. compose-ai-tools
// writes them and the UI builder and preview server read them, so the shapes live here.
include(":component-catalog-protocol")

project(":component-catalog-protocol").projectDir = file("api/component-catalog-protocol")

// The catalog-published GitHub issue index. Catalog workflows produce it and preview servers
// consume it, so its versioned JSON shape lives here rather than in either implementation.
include(":parity-issues-protocol")

project(":parity-issues-protocol").projectDir = file("api/parity-issues-protocol")

// The artifacts file a non-Gradle build integration (a Bazel aspect, a wrapper) writes for one
// configured target. compose-preview-bazel writes it and the compose-ai-tools CLI reads it.
include(":build-artifacts-protocol")

project(":build-artifacts-protocol").projectDir = file("api/build-artifacts-protocol")

// The endpoints, release manifest and session-introspection reply every container deployed beside
// the preview server shares with its deploy tooling and its siblings (the UI builder, the hosted
// MCP), which ship on their own release trains.
include(":deployment-protocol")

project(":deployment-protocol").projectDir = file("api/deployment-protocol")

// The serializable input to the offline Compose source generator.
include(":screen-document")

project(":screen-document").projectDir = file("api/screen-document")

// ---- published, but not wire contracts ------------------------------------------------------
//
// `:daemon-protocol` depends on NONE of these. Until 2.1.0 it `api`-exported the four `data-*-core`
// modules, so a client deserialising one message resolved 9,111 lines of ABI across five
// coordinates to reach 21 types; those types now live in `:daemon-protocol` itself.
//
// They stay HERE, and stay published, because `compose-preview serve` depends on all five and
// `docs/design/PREVIEW_SERVER_SPLIT.md` in compose-ai-tools requires them to resolve **by
// coordinate, from a repository** — its `preview-server/` build is deliberately not
// `includeBuild`-ed so that a missing coordinate is missed. Un-publishing them would keep that
// probe green (it publishes to Maven Local) while the real coordinate stopped advancing.
//
// So the bar for this section is not "is it a wire contract" — it is "does an extracted preview
// server need it". Nothing may move from here into `:daemon-protocol`'s dependencies.

// The differs, planners and stores that PRODUCE the wire shapes. The shapes themselves moved to
// `:daemon-protocol`; these four take it as `api` now, which is the arrow the other way round.
include(":data-render-core")

project(":data-render-core").projectDir = file("data/render/core")

include(":data-layoutinspector-core")

project(":data-layoutinspector-core").projectDir = file("data/layoutinspector/core")

include(":data-theme-core")

project(":data-theme-core").projectDir = file("data/theme/core")

include(":data-preview-overrides-core")

project(":data-preview-overrides-core").projectDir = file("data/preview-overrides/core")

// Okio path/IO helpers. `:data-render-core` takes it as `implementation`.
include(":common-io")

project(":common-io").projectDir = file("common/io")

include(":bom")

// Project paths whose build script applies `composeai.maven-publishing`, handed to `:bom` through a
// system property so its constraints are derived from the build rather than kept as a second list
// that goes stale.
//
// Matched with its closing quote (`composeai.maven-publishing")`) rather than as a bare substring:
// `composeai.maven-publishing-platform` starts with the same 26 characters, so a prefix match pulls
// `:bom` into the list of things the BOM constrains and it ends up constraining itself.
val publishedProjectPaths = buildList {
  fun visit(descriptor: org.gradle.api.initialization.ProjectDescriptor) {
    if (
      descriptor.buildFile.exists() &&
        descriptor.buildFile.readText().contains("composeai.maven-publishing\")")
    ) {
      add(descriptor.path)
    }
    descriptor.children.forEach(::visit)
  }
  rootProject.children.forEach(::visit)
}
System.setProperty("composeai.publishedProjectPaths", publishedProjectPaths.joinToString(","))
