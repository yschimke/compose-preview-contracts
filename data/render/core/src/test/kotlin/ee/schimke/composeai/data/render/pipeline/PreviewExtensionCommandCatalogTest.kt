package ee.schimke.composeai.data.render.pipeline

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertTrue

val PreviewExtensionCommandCatalogTest by testSuite {
  test("accessibility overlay command is owned by annotated preview descriptor") {
    val overlayDescriptor =
      PreviewExtensionCommandCatalog.extensions.single { it.id == "a11y-overlay" }
    val annotatedDescriptor =
      PreviewExtensionCommandCatalog.extensions.single { it.id == "a11y-annotated-preview" }

    assertTrue(overlayDescriptor.cliCommands.isEmpty())

    val command = annotatedDescriptor.cliCommands.single { it.id == "a11y-overlay.get" }
    assertEquals(listOf("a11y/overlay"), command.productKinds)
    assertEquals(command, PreviewExtensionCommandCatalog.commandById("a11y-overlay.get"))
  }

  test("device background command is cataloged") {
    val descriptor =
      PreviewExtensionCommandCatalog.extensions.single { it.id == "render-device-background" }

    val command = descriptor.cliCommands.single()
    assertEquals("render-device-background.get", command.id)
    assertEquals(listOf("render/deviceBackground"), command.productKinds)
    assertEquals(
      command,
      PreviewExtensionCommandCatalog.commandById("render-device-background.get"),
    )
  }
}
