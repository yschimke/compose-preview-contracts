package ee.schimke.composeai.data.layoutinspector

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

val SemanticsWireframeSvgTest by testSuite {
  test("emits one rect per parseable node plus ground") {
    val payload =
      ComposeSemanticsPayload(
        root =
          node(
            "root",
            "0,0,400,800",
            children = listOf(node("a", "0,0,400,100"), node("b", "0,100,400,200")),
          ),
      )
    val svg = SemanticsWireframeSvg.render(payload)
    // 3 node rects + 1 white ground rect.
    assertEquals(4, Regex("<rect ").findAll(svg).count())
    assertTrue(svg.startsWith("<svg"))
    assertTrue(svg.trimEnd().endsWith("</svg>"))
  }

  test("view box is union of bounds plus padding") {
    // Root reports a degenerate (0,0,0,0); the extent must still come from the children's union.
    val payload =
      ComposeSemanticsPayload(
        root =
          node(
            "root",
            "0,0,0,0",
            children = listOf(node("a", "10,20,110,220"), node("b", "60,120,260,320")),
          ),
      )
    val svg = SemanticsWireframeSvg.render(payload, SemanticsWireframeSvg.Options(padding = 16))
    // union x:[0..260] (root box counts: 0..0, child b right=260) y:[0..320]
    // width = (260-0)+32 = 292 ; height = (320-0)+32 = 352
    assertTrue(svg.contains("""viewBox="0 0 292 352""""), svg.lineSequence().first())
    assertTrue(svg.contains("""width="292""""))
    assertTrue(svg.contains("""height="352""""))
  }

  test("clickable node gets accent fill and thicker stroke") {
    val payload =
      ComposeSemanticsPayload(root = node("btn", "0,0,200,60", label = "Save", clickable = true))
    val svg = SemanticsWireframeSvg.render(payload)
    assertTrue(svg.contains("""fill="#1976D2""""))
    assertTrue(svg.contains("""stroke="#1976D2""""))
    assertTrue(svg.contains("""stroke-width="2""""))
  }

  test("clear and set node is dashed") {
    val payload = ComposeSemanticsPayload(root = node("x", "0,0,200,60", mergeMode = "clearAndSet"))
    val svg = SemanticsWireframeSvg.render(payload)
    assertTrue(svg.contains("stroke-dasharray"))
  }

  test("unplaced subtree is not drawn") {
    // A `SubcomposeLayout` trial measure leaves a whole second copy of the content in the tree,
    // measured and never placed — so it reports the ORIGIN and would stack over the real frame.
    val payload =
      ComposeSemanticsPayload(
        root =
          node(
            "root",
            "0,0,200,200",
            children =
              listOf(
                node("title", "20,20,180,60", label = "Title"),
                node(
                  "measure",
                  "0,0,200,120",
                  placed = false,
                  children = listOf(node("ghost", "0,0,160,40", label = "Title")),
                ),
              ),
          ),
      )

    val svg = SemanticsWireframeSvg.render(payload)

    assertEquals(1, Regex("Title").findAll(svg).count())
  }

  test("merge descendants is not dashed") {
    val payload =
      ComposeSemanticsPayload(root = node("x", "0,0,200,60", mergeMode = "mergeDescendants"))
    val svg = SemanticsWireframeSvg.render(payload)
    assertFalse(svg.contains("stroke-dasharray"))
  }

  test("label falls back through role test tag text") {
    val payload =
      ComposeSemanticsPayload(
        root =
          node("root", "0,0,400,400", children = listOf(node("r", "0,0,400,80", role = "Button"))),
      )
    val svg = SemanticsWireframeSvg.render(payload)
    assertTrue(svg.contains(">Button</text>"))
  }

  test("label is xml escaped") {
    val payload = ComposeSemanticsPayload(root = node("x", "0,0,4000,80", text = "a < b & \"c\""))
    val svg = SemanticsWireframeSvg.render(payload)
    assertTrue(svg.contains("a &lt; b &amp; &quot;c&quot;"))
    assertFalse(svg.contains("a < b & \"c\""))
  }

  test("label truncated to box width") {
    // Narrow box: only a few glyphs fit, so a long label must end with the ellipsis.
    val payload =
      ComposeSemanticsPayload(root = node("x", "0,0,40,40", text = "A very long label indeed"))
    val svg = SemanticsWireframeSvg.render(payload)
    val textContent = Regex("<text[^>]*>([^<]*)</text>").find(svg)?.groupValues?.get(1)
    assertTrue(textContent != null && textContent.endsWith("…"), "got: $textContent")
    assertFalse(svg.contains("A very long label indeed"))
  }

  test("labels can be disabled") {
    val payload = ComposeSemanticsPayload(root = node("x", "0,0,200,60", label = "Hello"))
    val svg =
      SemanticsWireframeSvg.render(payload, SemanticsWireframeSvg.Options(showLabels = false))
    assertFalse(svg.contains("<text"))
  }

  test("unparseable bounds are skipped but subtree kept") {
    val payload =
      ComposeSemanticsPayload(
        root = node("root", "garbage", children = listOf(node("a", "0,0,100,100"))),
      )
    val svg = SemanticsWireframeSvg.render(payload)
    // ground + the one valid child = 2 rects (root skipped).
    assertEquals(2, Regex("<rect ").findAll(svg).count())
  }

  test("empty tree produces minimal valid svg") {
    val payload = ComposeSemanticsPayload(root = node("root", "nope"))
    val svg = SemanticsWireframeSvg.render(payload)
    assertTrue(svg.startsWith("<svg"))
    assertTrue(svg.trimEnd().endsWith("</svg>"))
    // Only the ground rect.
    assertEquals(1, Regex("<rect ").findAll(svg).count())
  }

  test("output is deterministic") {
    val payload =
      ComposeSemanticsPayload(
        root =
          node(
            "root",
            "0,0,400,800",
            children = listOf(node("a", "0,0,400,100", label = "A", clickable = true)),
          ),
      )
    assertEquals(SemanticsWireframeSvg.render(payload), SemanticsWireframeSvg.render(payload))
  }
}

private fun node(
  id: String,
  bounds: String,
  label: String? = null,
  text: String? = null,
  role: String? = null,
  testTag: String? = null,
  clickable: Boolean = false,
  mergeMode: String? = null,
  placed: Boolean = true,
  children: List<ComposeSemanticsNode> = emptyList(),
) =
  ComposeSemanticsNode(
    nodeId = id,
    boundsInRoot = bounds,
    label = label,
    text = text,
    role = role,
    testTag = testTag,
    clickable = clickable,
    mergeMode = mergeMode,
    placed = placed,
    children = children,
  )
