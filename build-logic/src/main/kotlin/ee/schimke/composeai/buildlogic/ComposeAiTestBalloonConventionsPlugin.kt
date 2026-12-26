package ee.schimke.composeai.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType

/**
 * TestBalloon for a module's tests, which it runs as an engine of the JUnit 6 platform. Tests are
 * suites asserting with `kotlin.test`; see "Write tests with TestBalloon" in AGENTS.md.
 *
 * Applied after the Kotlin plugin, so that a multiplatform module's configurations exist by name.
 */
class ComposeAiTestBalloonConventionsPlugin : Plugin<Project> {
  override fun apply(project: Project) {
    project.pluginManager.apply("de.infix.testBalloon")
    val libs = project.extensions.getByType<VersionCatalogsExtension>().named("libs")
    project.configurations.configureEach {
      if (name == "testImplementation" || name == "commonTestImplementation") {
        project.dependencies.add(name, libs.findLibrary("testballoon-framework-core").get())
      }
      // The BOM lifts the JUnit 5 that kotlin-test asks for.
      if (name == "testImplementation" || name == "jvmTestImplementation") {
        val bom = libs.findLibrary("junit-bom").get()
        project.dependencies.add(name, project.dependencies.platform(bom))
      }
    }
    project.tasks.withType<Test>().configureEach { useJUnitPlatform() }
  }
}
