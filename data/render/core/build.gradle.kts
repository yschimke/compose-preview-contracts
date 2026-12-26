plugins {
  id("composeai.base-conventions")
  id("composeai.maven-publishing")
  alias(libs.plugins.kotlin.jvm)
  alias(libs.plugins.kotlin.serialization)
  id("composeai.testballoon-conventions")
}

dependencies {

  // The wire shapes this module's differs produce live in the protocol, not here: a wire field's
  // type belongs to the wire. This is the arrow that used to point the other way — until 2.1.0
  // `:daemon-protocol` `api`-exported THIS module, which made every protocol consumer resolve it.
  api(project(":daemon-protocol"))
  implementation(project(":common-io"))
  api(libs.kotlinx.serialization.json)
  testImplementation(kotlin("test"))
}

composeAiMavenPublishing {
  coordinates(
    artifactId = "data-render-core",
    displayName = "Compose Preview — Render Data Product (Core)",
    description =
      "Shared render data-product protocol: preview context, theme payloads, device clip, render trace, and failure records exchanged by renderer and daemon connectors.",
  )
  inceptionYear.set("2026")
}

kotlin {
  // `explicitApi()` — every declaration states its visibility, every public one its return type.
  // This module is a published contract an extracted preview server compiles against across a repo
  // boundary (#3824), so an implicitly-public declaration is an API decision nobody made.
  //
  // Everything here was already public by default and is already in a shipped ABI, so the
  // annotations preserve the existing surface rather than changing it — narrowing any of these to
  // `internal` would be a breaking change and is deliberately not part of this pass.
  explicitApi()

  // Kotlin 2.2+ defaults `-jvm-default` to `enable`, turning `public abstract fun` interface
  // signatures into `public fun` in the ABI dump; keep `disable` so this module's released binary
  // signatures stay intact.
  compilerOptions { freeCompilerArgs.add("-jvm-default=disable") }

  // ABI dump gate, following `:rc-player-*` and `:daemon-client`. `checkKotlinAbi` diffs the real
  // public ABI against the committed dump in `api/`, so a surface change is a diff in review rather
  // than a downstream break. Regenerate with `./gradlew :data-render-core:updateKotlinAbi`.
  @OptIn(org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation::class) abiValidation()
}

// `checkKotlinAbi` is not wired into `check` by the Kotlin Gradle plugin, so an unrecorded surface
// change would pass CI silently. Wire it explicitly — the gate is only worth having if it runs.
tasks.named("check") { dependsOn("checkKotlinAbi") }
