package ee.schimke.composeai.data.theme

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.daemon.protocol.TypographyToken
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

val ThemeConsumerAttributionTest by testSuite {
  testFixture {
    object {
      val colorScheme =
        linkedMapOf(
          "primary" to "#FF6750A4",
          "onPrimary" to "#FFFFFFFF",
          "onError" to "#FFFFFFFF",
          "error" to "#FFB3261E",
          "surface" to "#FFFEF7FF",
          "onSurface" to "#FF1D1B20",
          "onBackground" to "#FF1D1B20",
        )

      val titleMedium =
        TypographyToken(
          fontFamily = "FontFamily.SansSerif",
          fontSize = 16f,
          fontSizeUnit = "Sp",
          fontWeight = "FontWeight(weight=500)",
          lineHeight = 24f,
          lineHeightUnit = "Sp",
          letterSpacing = 0.2f,
          letterSpacingUnit = "Sp",
        )

      val bodyLarge = titleMedium.copy(fontWeight = "FontWeight(weight=400)", letterSpacing = 0.5f)

      // titleSmall and labelLarge share every metric in default M3 — a genuine typography
      // collision.
      val titleSmall =
        TypographyToken(
          fontSize = 14f,
          fontSizeUnit = "Sp",
          fontWeight = "FontWeight(weight=500)",
          lineHeight = 20f,
          lineHeightUnit = "Sp",
          letterSpacing = 0.1f,
          letterSpacingUnit = "Sp",
        )

      val labelLarge = titleSmall.copy()

      val typography =
        linkedMapOf(
          "titleMedium" to titleMedium,
          "bodyLarge" to bodyLarge,
          "titleSmall" to titleSmall,
          "labelLarge" to labelLarge,
        )

      // extraSmall..large distinct; `collapsed` shares `small`'s value (a design system that
      // reuses one
      // corner across two roles) so shape, like colour, must emit every matching role.
      val shapes =
        linkedMapOf(
          "extraSmall" to "RoundedCornerShape(4.0.dp, 4.0.dp, 4.0.dp, 4.0.dp)",
          "small" to "RoundedCornerShape(8.0.dp, 8.0.dp, 8.0.dp, 8.0.dp)",
          "medium" to "RoundedCornerShape(12.0.dp, 12.0.dp, 12.0.dp, 12.0.dp)",
          "large" to "RoundedCornerShape(16.0.dp, 16.0.dp, 16.0.dp, 16.0.dp)",
          "collapsed" to "RoundedCornerShape(8.0.dp, 8.0.dp, 8.0.dp, 8.0.dp)",
        )

      val resolved =
        ResolvedThemeTokens(colorScheme = colorScheme, typography = typography, shapes = shapes)

      fun tokensFor(nodeId: String, nodes: List<NodeThemeFacts>): List<String> =
        ThemeConsumerAttribution.attribute(nodes, resolved).single { it.nodeId == nodeId }.tokens
    }
  }
    .asContextForEach {
      test("attributes unique colour and exact typography to one node") {
        val node =
          NodeThemeFacts(
            nodeId = "7",
            foregroundColor = "#FFB3261E",
            // Resolved styles drop fontFamily to null; attribution must still match the token.
            textStyle = titleMedium.copy(fontFamily = null),
          )

        assertEquals(
          ThemeConsumer(nodeId = "7", tokens = listOf("error", "titleMedium")),
          ThemeConsumerAttribution.attribute(listOf(node), resolved).single(),
        )
      }

      test("ambiguous foreground colour emits every candidate role") {
        val tokens =
          tokensFor("3", listOf(NodeThemeFacts(nodeId = "3", foregroundColor = "#FFFFFFFF")))

        assertEquals(setOf("onPrimary", "onError"), tokens.toSet())
      }

      test("known container background disambiguates the foreground to its on-role") {
        val tokens =
          tokensFor(
            "9",
            listOf(
              NodeThemeFacts(
                nodeId = "9",
                foregroundColor = "#FFFFFFFF",
                backgroundColor = "#FF6750A4", // primary
              ),
            ),
          )

        assertTrue("onPrimary" in tokens, "primary container should pin onPrimary")
        assertTrue("primary" in tokens, "background role itself is attributed")
        assertFalse("onError" in tokens, "ambiguous onError must be dropped once disambiguated")
      }

      test("typography matching ignores fontFamily noise") {
        val tokens =
          tokensFor(
            "4",
            listOf(
              NodeThemeFacts(nodeId = "4", textStyle = titleMedium.copy(fontFamily = "Roboto")),
            ),
          )

        assertEquals(listOf("titleMedium"), tokens)
      }

      test("colliding typography tokens are all reported") {
        val tokens =
          tokensFor("5", listOf(NodeThemeFacts(nodeId = "5", textStyle = titleSmall.copy())))

        assertEquals(setOf("titleSmall", "labelLarge"), tokens.toSet())
      }

      test("attributes a node's resolved shape to its scale role") {
        val tokens =
          tokensFor(
            "6",
            listOf(
              NodeThemeFacts(
                nodeId = "6",
                shape = "RoundedCornerShape(12.0.dp, 12.0.dp, 12.0.dp, 12.0.dp)",
              ),
            ),
          )

        assertEquals(listOf("medium"), tokens)
      }

      test("shape shared across roles reports every matching role") {
        val tokens =
          tokensFor(
            "7",
            listOf(
              NodeThemeFacts(
                nodeId = "7",
                shape = "RoundedCornerShape(8.0.dp, 8.0.dp, 8.0.dp, 8.0.dp)",
              ),
            ),
          )

        assertEquals(setOf("small", "collapsed"), tokens.toSet())
      }

      test("a node attributes colour, typography and shape together") {
        val node =
          NodeThemeFacts(
            nodeId = "8",
            foregroundColor = "#FFB3261E",
            textStyle = titleMedium.copy(fontFamily = null),
            shape = "RoundedCornerShape(16.0.dp, 16.0.dp, 16.0.dp, 16.0.dp)",
          )

        assertEquals(
          ThemeConsumer(nodeId = "8", tokens = listOf("error", "titleMedium", "large")),
          ThemeConsumerAttribution.attribute(listOf(node), resolved).single(),
        )
      }

      test("a shape that matches no scale role is dropped") {
        assertEquals(
          emptyList<ThemeConsumer>(),
          ThemeConsumerAttribution.attribute(
            listOf(NodeThemeFacts(nodeId = "9", shape = "CutCornerShape(3.0.dp)")),
            resolved,
          ),
        )
      }

      test("nodes that read no theme token are dropped") {
        val nodes =
          listOf(
            NodeThemeFacts(nodeId = "1", foregroundColor = "#FF010203"),
            NodeThemeFacts(nodeId = "2", textStyle = titleMedium.copy(fontSize = 99f)),
            NodeThemeFacts(nodeId = "3"),
          )

        assertEquals(
          emptyList<ThemeConsumer>(),
          ThemeConsumerAttribution.attribute(nodes, resolved),
        )
      }
    }
}
