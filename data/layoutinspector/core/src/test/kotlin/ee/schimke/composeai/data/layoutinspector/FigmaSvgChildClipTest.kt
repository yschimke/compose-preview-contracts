package ee.schimke.composeai.data.layoutinspector

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A `Modifier.clip(shape)` container masks its children to its own box + corner shape. A child
 * placed beyond the clip — Jetsnack Search/Categories' minimum-size image under
 * `.clip(CategoryShape)` — must be clipped to the rounded box (an SVG `<clipPath>`) and must not
 * grow the exported canvas past the clipped viewport the render shows (issue #2852).
 */
val FigmaSvgChildClipTest by testSuite {
  test("overflowing child under clip does not grow the canvas") {
    // The image runs to x=180, 80px past the 100px card. Under the clip the canvas is the 100px
    // card, not the 180px overflow bbox.
    val clipped = model(clips = true, childRight = 180)
    assertEquals(100, extentWidth(clipped), "clip clamps the canvas to the card box")
  }

  test("overflowing child without clip still grows the canvas") {
    // Control: without the clip the exporter keeps the pre-existing behaviour — the overflow bbox
    // grows the canvas (issue #2937 keeps deliberately-retained draws on-canvas).
    val unclipped = model(clips = false, childRight = 180)
    assertTrue(
      extentWidth(unclipped) > 100,
      "no clip → canvas grows to the overflow (${extentWidth(unclipped)})",
    )
  }

  test("overflowing child under clip emits a clip path") {
    val svg = FigmaLayeredSvg.render(model(clips = true, childRight = 180))
    assertTrue(svg.contains("<clipPath id=\"clip-"), "a clipPath must be defined:\n$svg")
    assertTrue(svg.contains("clip-path=\"url(#clip-"), "the group must reference it:\n$svg")
    // A rounded clip carries the card's corner radius on its mask rect.
    assertTrue(
      Regex("<clipPath[^>]*>\\s*<rect[^>]*rx=").containsMatchIn(svg),
      "the clip mask must be rounded:\n$svg",
    )
  }

  test("contained child away from corners emits no clip path") {
    // A clip whose child sits fully inside its box AND clear of the rounded corners removes
    // nothing,
    // so no clip-path is emitted and the common case stays unchanged. (Child 40..90 never reaches
    // the 12px corner squares.)
    val svg = FigmaLayeredSvg.render(model(clips = true, childRight = 90))
    assertFalse(
      svg.contains("<clipPath id=\"clip-"),
      "no overflow, no corner reach → no clipPath:\n$svg",
    )
  }

  test("child filling a rounded clip is masked at the corners") {
    // The P1 case: a child that fills the box under `.clip(RoundedCornerShape)` reaches the corners
    // the shape rounds, so a clipPath must be emitted even though the child does not overflow the
    // bounding box — otherwise the exported child keeps square corners the render clips off.
    val svg =
      FigmaLayeredSvg.render(
        FigmaSvgModel.from(
          layout =
            LayoutInspectorPayload(cardWithFullBleedChild(shape = null, cornerRadius = "16.0dp")),
          density = 1f,
        ),
      )
    assertTrue(
      svg.contains("<clipPath id=\"clip-"),
      "a full-bleed child under a rounded clip must be masked:\n$svg",
    )
    assertTrue(
      Regex("<clipPath[^>]*>\\s*<rect[^>]*rx=").containsMatchIn(svg),
      "the mask must be rounded:\n$svg",
    )
  }

  test("child filling a circle clip is masked at the corners") {
    val svg =
      FigmaLayeredSvg.render(
        FigmaSvgModel.from(
          layout =
            LayoutInspectorPayload(cardWithFullBleedChild(shape = "circle", cornerRadius = null)),
          density = 1f,
        ),
      )
    assertTrue(
      svg.contains("<clipPath id=\"clip-"),
      "a full-bleed child under a circle clip must be masked:\n$svg",
    )
  }
}

private fun bounds(l: Int, t: Int, r: Int, b: Int) = LayoutInspectorBounds(l, t, r, b)

/**
 * A rounded clip container at 0..100 with a filled child that runs [childRight]px wide (past the
 * 100px box when [childRight] > 100). [clips] toggles the container's `Modifier.clip` so the same
 * geometry can be measured with and without the mask.
 */
private fun clipContainer(clips: Boolean, childRight: Int) =
  LayoutInspectorNode(
    nodeId = "card",
    component = "Box",
    bounds = bounds(0, 0, 100, 100),
    size = LayoutInspectorSize(100, 100),
    tokens =
      ComposeSemanticsTokens(
        backgroundColor = "#FFEEEEEE",
        cornerRadius = "12.0dp",
        clipsContent = clips.takeIf { it },
      ),
    children =
      listOf(
        LayoutInspectorNode(
          nodeId = "image",
          component = "Image",
          // Starts inside the card, runs off its right edge.
          bounds = bounds(40, 20, childRight, 80),
          size = LayoutInspectorSize(childRight - 40, 60),
          tokens = ComposeSemanticsTokens(backgroundColor = "#FF3366CC"),
        ),
      ),
  )

private fun model(clips: Boolean, childRight: Int) =
  FigmaSvgModel.from(
    layout = LayoutInspectorPayload(clipContainer(clips, childRight)),
    density = 1f,
  )

private fun extentWidth(m: FigmaSvgModel) = m.width - m.padding * 2

/** A rounded-clip card whose child fills the whole box — reaching the corners the shape cuts. */
private fun cardWithFullBleedChild(shape: String?, cornerRadius: String?) =
  LayoutInspectorNode(
    nodeId = "card",
    component = "Box",
    bounds = bounds(0, 0, 100, 100),
    size = LayoutInspectorSize(100, 100),
    tokens =
      ComposeSemanticsTokens(
        backgroundColor = "#FFEEEEEE",
        shape = shape,
        cornerRadius = cornerRadius,
        clipsContent = true,
      ),
    children =
      listOf(
        LayoutInspectorNode(
          nodeId = "image",
          component = "Image",
          bounds = bounds(0, 0, 100, 100),
          size = LayoutInspectorSize(100, 100),
          tokens = ComposeSemanticsTokens(backgroundColor = "#FF3366CC"),
        ),
      ),
  )
