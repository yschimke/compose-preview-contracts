package ee.schimke.composeai.agentgrants

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

val AgentGrantCapabilityTest by testSuite {
  test("ui builder permissions are independent capabilities with stable wire names") {
    assertEquals(
      AgentGrantCapability.UI_BUILDER_READ,
      AgentGrantCapability.parse("UI-BUILDER-READ"),
    )
    assertEquals(
      setOf(
        AgentGrantCapability.IMAGES,
        AgentGrantCapability.UI_BUILDER_WRITE,
        AgentGrantCapability.UI_BUILDER_EXPORT,
      ),
      AgentGrantCapability.parseAll("images, ui-builder-write ui-builder-export"),
    )
    assertEquals(
      listOf(
        "images",
        "ui-builder-read",
        "ui-builder-write",
        "ui-builder-export",
        "ui-builder-destructive",
        "ui-builder-publish",
        "ui-builder-repair",
        "ui-builder-admin-repair",
      ),
      AgentGrantCapability.wireNames(AgentGrantCapability.entries.toSet()),
    )
    assertNull(AgentGrantCapability.parse("ui-builder"))
  }

  test("destructive is its own capability, never implied by write") {
    assertEquals(
      AgentGrantCapability.UI_BUILDER_DESTRUCTIVE,
      AgentGrantCapability.parse("ui-builder-destructive"),
    )
    assertFalse(
      AgentGrantCapability.UI_BUILDER_DESTRUCTIVE in
        AgentGrantCapability.parseAll("ui-builder-read, ui-builder-write, ui-builder-export"),
    )
  }

  test("publish is its own capability, never implied by write or destructive") {
    val publish = AgentGrantCapability.parse("ui-builder-publish")
    assertEquals(AgentGrantCapability.UI_BUILDER_PUBLISH, publish)
    assertEquals(
      AgentGrantCapability.UI_BUILDER_PUBLISH,
      AgentGrantCapability.parse(" UI-Builder-Publish "),
    )
    assertEquals(
      listOf("ui-builder-publish"),
      AgentGrantCapability.wireNames(AgentGrantCapability.parseAll("ui-builder-publish")),
    )
    assertEquals(
      "Publish this account's watch faces to watches, including to every watch for public designs",
      AgentGrantCapability.UI_BUILDER_PUBLISH.humanDescription,
    )
    assertFalse(
      AgentGrantCapability.UI_BUILDER_PUBLISH in
        AgentGrantCapability.parseAll(
          "images, ui-builder-read, ui-builder-write, ui-builder-export, ui-builder-destructive",
        ),
    )
  }

  test("repair is its own capability, never implied by write or destructive") {
    assertEquals(
      AgentGrantCapability.UI_BUILDER_REPAIR,
      AgentGrantCapability.parse("ui-builder-repair"),
    )
    assertFalse(
      AgentGrantCapability.UI_BUILDER_REPAIR in
        AgentGrantCapability.parseAll(
          "images, ui-builder-read, ui-builder-write, ui-builder-export, ui-builder-destructive, " +
            "ui-builder-publish",
        ),
    )
  }

  test("admin repair is its own capability, never implied by any other") {
    assertEquals(
      AgentGrantCapability.UI_BUILDER_ADMIN_REPAIR,
      AgentGrantCapability.parse("ui-builder-admin-repair"),
    )
    assertFalse(
      AgentGrantCapability.UI_BUILDER_ADMIN_REPAIR in
        AgentGrantCapability.parseAll(
          "images, ui-builder-read, ui-builder-write, ui-builder-export, ui-builder-destructive, " +
            "ui-builder-publish, ui-builder-repair",
        ),
    )
  }

  for (capability in AgentGrantCapability.entries) {
    test("every capability round-trips through its wire name: $capability") {
      assertEquals(capability, AgentGrantCapability.parse(capability.wire))
      assertEquals(
        setOf(capability),
        AgentGrantCapability.parseAll(AgentGrantCapability.wireNames(setOf(capability)).single()),
      )
    }
  }

  for (scope in AgentGrantScope.entries) {
    test("scope ladder never implies persistent ui builder permission: $scope") {
      val uiBuilderCapabilities =
        setOf(
          AgentGrantCapability.UI_BUILDER_READ,
          AgentGrantCapability.UI_BUILDER_WRITE,
          AgentGrantCapability.UI_BUILDER_EXPORT,
          AgentGrantCapability.UI_BUILDER_DESTRUCTIVE,
          AgentGrantCapability.UI_BUILDER_PUBLISH,
          AgentGrantCapability.UI_BUILDER_REPAIR,
          AgentGrantCapability.UI_BUILDER_ADMIN_REPAIR,
        )

      uiBuilderCapabilities.forEach { capability ->
        assertFalse(scope.name == capability.name)
        assertFalse(scope.wire == capability.wire)
        assertFalse(AgentGrantScope.upTo(scope).any { it.wire == capability.wire })
        assertNull(AgentGrantScope.parse(capability.wire))
      }
    }
  }
}
