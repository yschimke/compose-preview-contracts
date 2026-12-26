package ee.schimke.composeai.data.layoutinspector

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Covers the **isolated draw capture** path (issue #2937): a node whose own imperative draw the
 * connector re-rendered offscreen carries those pixels as a `background` `<image>` — including on a
 * *container*, and including with no frame to crop from.
 *
 * The sibling [FigmaSvgModelCanvasDrawTest] pins the frame-crop path, which is deliberately
 * narrower (leaf nodes, hybrid mode only) because its pixels come from the composited render. These
 * two are the same `<image>` slot fed from opposite sources, so the split between them is what this
 * file asserts: a captured node exports its chrome and *keeps its editable children over it*, which
 * a frame crop can never do.
 */
val FigmaSvgDrawRasterTest by testSuite {
  test("a captured container exports its chrome and keeps its children") {
    val m = model(capturedContainer(), captureCanvasDraws = true)

    val bg = m.root.background
    assertNotNull(bg, "the captured draw rides as a background <image>")
    assertEquals(0, bg!!.left)
    assertEquals(120, bg.bottom)
    assertFalse(bg.fromFrame, "it is an isolated re-draw, not a frame crop")
    assertNull(m.root.raster, "the container is not collapsed to an opaque leaf")
    assertEquals(1, m.root.children.size, "its child stays an editable vector layer")
    assertNull(m.root.children.single().raster)
  }

  test("semantics and component identity do not decide whether custom draw content is flattened") {
    val remoteCompose =
      capturedContainer()
        .copy(
          modifiers =
            listOf(
              LayoutInspectorModifier(
                name = "clearAndSetSemantics",
                bounds = bounds(0, 0, 200, 120),
              ),
              LayoutInspectorModifier(
                name = "drawWithContent",
                properties =
                  mapOf(
                    "onDraw" to
                      "com.android.internal.widget.remotecompose.player.RcPlayerModifiers",
                  ),
                bounds = bounds(0, 0, 200, 120),
              ),
            ),
        )

    val m = model(remoteCompose, captureCanvasDraws = true)

    assertNull(m.root.raster, "the whole Remote Compose subtree must not become a frame crop")
    assertNotNull(m.root.background, "its captured custom chrome remains a background")
    assertEquals(1, m.root.children.size, "its editable child survives")
  }

  test("an unrepresentable draw content effect uses a narrow composited frame crop") {
    val masked =
      capturedContainer()
        .copy(
          component = "AnyFutureComponent",
          modifiesDrawnContent = true,
          modifiers =
            listOf(
              LayoutInspectorModifier(
                name = "drawWithContent",
                properties = mapOf("onDraw" to "anonymous.application.lambda"),
                bounds = bounds(0, 0, 200, 120),
              ),
            ),
        )

    val m = model(masked, captureCanvasDraws = true)

    assertNotNull(m.root.raster, "the composited effect needs a frame crop")
    assertNull(m.root.background, "the isolated background must not also be emitted")
    assertTrue(m.root.children.isEmpty(), "descendants are already baked into the crop")
    assertNull(m.rasterTargets.single().pngBase64, "a frame crop has no connector-owned PNG")
  }

  test("the captured pixels ride on the raster target so no frame crop is needed") {
    val m = model(capturedContainer(), captureCanvasDraws = true)
    val target = m.rasterTargets.single()
    assertEquals(png, target.pngBase64)
    assertEquals(m.root.background!!.href, target.href)
    assertEquals(0, target.left)
    assertEquals(200, target.right)
  }

  test("vector only mode still exports the captured chrome") {
    // The frame-crop path is off without a frame; this one has its own pixels, so it must survive.
    val m = model(capturedContainer(), captureCanvasDraws = false)
    assertNotNull(m.root.background, "a captured draw needs no frame")
    assertEquals(1, m.rasterTargets.size)
    assertNotNull(m.rasterTargets.single().pngBase64)
  }

  test("the canvas covers the captured region even when it overflows the layer box") {
    // The chrome is drawn above the padding, so it reaches outside the layer's own box. Sizing the
    // canvas off the boxes alone would clip pixels the SVG really draws.
    val m = model(capturedContainer(), captureCanvasDraws = true)
    assertEquals(200 + 2 * m.padding, m.width, "canvas spans the drawn region + padding")
    assertEquals(120 + 2 * m.padding, m.height)
  }

  test("a curved text node keeps its vector runs instead of double drawing them") {
    // A Wear `CurvedLayout`/`TimeText` paints its runs through a draw modifier *and* carries them
    // as
    // `curvedTexts`, which the export emits as `<textPath>`. Laying the capture underneath would
    // paint the clock twice — once as pixels, once as live text — so the vector wins.
    val curved =
      LayoutInspectorNode(
        nodeId = "timetext-1",
        component = "CurvedLayout",
        bounds = bounds(0, 0, 227, 227),
        size = LayoutInspectorSize(227, 227),
        modifiers =
          listOf(
            LayoutInspectorModifier(name = "drawWithContent", bounds = bounds(0, 0, 227, 227)),
          ),
        curvedTexts =
          listOf(
            LayoutInspectorCurvedText(
              text = "10:10",
              centerXPx = 113.0,
              centerYPx = 113.0,
              radiusPx = 105.0,
              startAngleRadians = 4.5,
              sweepRadians = 0.6,
              clockwise = true,
              fontSizePx = 14.0,
            ),
          ),
        drawRaster =
          LayoutInspectorDrawRaster(left = 0, top = 0, right = 227, bottom = 227, pngBase64 = png),
        // The curved layout wraps its runs, as the real `TimeText` does. The child is what takes
        // this out of the frame-crop branch (leaf-only) and into the captured-draw one, which is
        // the branch under test — a childless curved leaf still crops from the frame as before.
        children =
          listOf(
            LayoutInspectorNode(
              nodeId = "curved-child-1",
              component = "CurvedText",
              bounds = bounds(60, 8, 167, 40),
              size = LayoutInspectorSize(107, 32),
            ),
          ),
      )
    val m = model(curved, captureCanvasDraws = true)
    assertNull(m.root.background, "no raster under text the export already draws as vector")
    assertTrue(m.rasterTargets.isEmpty())
    assertEquals(1, m.root.curvedTexts.size)
  }

  test("a draw inside the background paints over the token shape") {
    // `Modifier.background(red).drawWithContent { blue(); drawContent() }` — Compose paints the
    // outer red first, then the inner blue. Emitting the capture as a plain background would put
    // the red `<rect>` on top and hide the blue art completely.
    val node =
      LayoutInspectorNode(
        nodeId = "card-2",
        component = "Box",
        bounds = bounds(0, 0, 100, 40),
        size = LayoutInspectorSize(100, 40),
        modifiers =
          listOf(
            LayoutInspectorModifier(name = "background", bounds = bounds(0, 0, 100, 40)),
            LayoutInspectorModifier(name = "drawWithContent", bounds = bounds(0, 0, 100, 40)),
          ),
        tokens = ComposeSemanticsTokens(backgroundColor = "#FFFF0000"),
        drawRaster =
          LayoutInspectorDrawRaster(left = 0, top = 0, right = 100, bottom = 40, pngBase64 = png),
        children =
          listOf(
            LayoutInspectorNode(
              nodeId = "label-2",
              component = "Text",
              bounds = bounds(8, 8, 92, 32),
              size = LayoutInspectorSize(84, 24),
            ),
          ),
      )
    val m = model(node, captureCanvasDraws = true)
    assertTrue(m.root.background!!.aboveShape, "the capture paints over the token shape")
    // …and the emitter honours it: the `<image>` follows the `<rect>` rather than preceding it.
    val svg = FigmaLayeredSvg.render(m)
    assertTrue(svg.contains("<rect") && svg.contains("<image "), "both are emitted:\n$svg")
    assertTrue(
      svg.indexOf("<image ") > svg.indexOf("<rect"),
      "the raster is drawn after the shape:\n$svg",
    )
  }

  test("a draw outside the background stays under the token shape") {
    // The reverse chain (`drawBehind { blue() }.background(red)`) really does paint blue first.
    val node =
      LayoutInspectorNode(
        nodeId = "card-3",
        component = "Box",
        bounds = bounds(0, 0, 100, 40),
        size = LayoutInspectorSize(100, 40),
        modifiers =
          listOf(
            LayoutInspectorModifier(name = "drawBehind", bounds = bounds(0, 0, 100, 40)),
            LayoutInspectorModifier(name = "background", bounds = bounds(0, 0, 100, 40)),
          ),
        tokens = ComposeSemanticsTokens(backgroundColor = "#FFFF0000"),
        drawRaster =
          LayoutInspectorDrawRaster(left = 0, top = 0, right = 100, bottom = 40, pngBase64 = png),
        children =
          listOf(
            LayoutInspectorNode(
              nodeId = "label-3",
              component = "Text",
              bounds = bounds(8, 8, 92, 32),
              size = LayoutInspectorSize(84, 24),
            ),
          ),
      )
    val m = model(node, captureCanvasDraws = true)
    assertFalse(m.root.background!!.aboveShape, "an outer draw stays a plain background")
    val svg = FigmaLayeredSvg.render(m)
    assertTrue(
      svg.indexOf("<image ") < svg.indexOf("<rect"),
      "the raster is drawn before the shape:\n$svg",
    )
  }

  test("a capture with no token shape to order against stays a plain background") {
    // The RC card: a draw and no `background`/`border` on the chain, so there is nothing to order
    // against and the capture keeps the default position beneath the layer's content.
    val m = model(capturedContainer(), captureCanvasDraws = true)
    assertFalse(m.root.background!!.aboveShape)
  }

  test("an outer clip masks the isolated draw capture") {
    // Remote Compose prepends RoundedClipRect around the component's existing draw modifier. The
    // isolated capture replays the draw but not that graphics-layer clip, so SVG must restore it.
    val node =
      capturedContainer()
        .copy(
          modifiers =
            listOf(
              LayoutInspectorModifier(
                name = "graphicsLayer",
                properties = mapOf("clip" to "true"),
                bounds = bounds(0, 0, 200, 120),
              ),
              LayoutInspectorModifier(name = "drawWithContent", bounds = bounds(0, 0, 200, 120)),
            ),
          tokens = ComposeSemanticsTokens(cornerRadius = "60.0dp", clipsContent = true),
        )

    val m = model(node, captureCanvasDraws = true)
    assertTrue(m.root.background!!.clipToShape)
    val svg = FigmaLayeredSvg.render(m)
    assertTrue(
      svg.contains("<clipPath"),
      "the clip is defined even when children avoid the corners:\n$svg",
    )
    assertTrue(
      Regex("<image[^>]+clip-path=\\\"url\\(#clip-").containsMatchIn(svg),
      "only the isolated image restores the outer clip:\n$svg",
    )
  }

  test("a draw outside the clip remains unclipped") {
    // `drawWithContent(...).clip(shape)` paints the draw outside the inner clip. Restoring the clip
    // on that capture would change valid Compose modifier semantics.
    val node =
      capturedContainer()
        .copy(
          modifiers =
            listOf(
              LayoutInspectorModifier(name = "drawWithContent", bounds = bounds(0, 0, 200, 120)),
              LayoutInspectorModifier(
                name = "graphicsLayer",
                properties = mapOf("clip" to "true"),
                bounds = bounds(0, 0, 200, 120),
              ),
            ),
          tokens = ComposeSemanticsTokens(cornerRadius = "60.0dp", clipsContent = true),
        )

    val m = model(node, captureCanvasDraws = true)
    assertFalse(m.root.background!!.clipToShape)
    val svg = FigmaLayeredSvg.render(m)
    assertFalse(svg.contains("<clipPath"), "the image must stay outside the inner clip:\n$svg")
  }

  test("the frame crop still wins on a leaf so existing behaviour is unchanged") {
    // A childless, text-less draw node in hybrid mode is the frame-crop path's own case. It keeps
    // it: those pixels are the composited truth for a leaf, and nothing about them double-renders.
    val leaf =
      LayoutInspectorNode(
        nodeId = "spacer-1",
        component = "Spacer",
        bounds = bounds(0, 0, 100, 40),
        size = LayoutInspectorSize(100, 40),
        modifiers =
          listOf(LayoutInspectorModifier(name = "drawBehind", bounds = bounds(8, 18, 92, 22))),
        drawRaster =
          LayoutInspectorDrawRaster(left = 8, top = 18, right = 92, bottom = 22, pngBase64 = png),
      )
    val m = model(leaf, captureCanvasDraws = true)
    assertTrue(m.root.background!!.fromFrame, "cropped from the frame, not from the payload")
    assertNull(m.rasterTargets.single().pngBase64)
  }

  /**
   * Issue #2853, the embedded-container regression: a node whose own draw includes its straight
   * text (a Jetchat `Conversation/Input` field) carries a `drawRaster` whose pixels already bake in
   * that text — while the export still emits the live `<text>`, visibly doubling
   * "Message #composers". The live text wins: the isolated raster is dropped, exactly as a
   * curved-text node already drops it.
   */
  test("a draw raster is dropped under a nodes own live text instead of doubling it") {
    val input =
      LayoutInspectorNode(
        nodeId = "input-1",
        component = "BasicTextField",
        bounds = bounds(0, 0, 240, 48),
        size = LayoutInspectorSize(240, 48),
        modifiers =
          listOf(LayoutInspectorModifier(name = "drawWithContent", bounds = bounds(0, 0, 240, 48))),
        drawRaster =
          LayoutInspectorDrawRaster(left = 0, top = 0, right = 240, bottom = 48, pngBase64 = png),
      )
    val m =
      FigmaSvgModel.from(
        layout = LayoutInspectorPayload(input),
        semantics =
          ComposeSemanticsPayload(
            ComposeSemanticsNode(
              nodeId = "sem",
              boundsInRoot = "0,0,240,48",
              text = "Message #composers",
            ),
          ),
        captureCanvasDraws = true,
      )

    assertNull(m.root.background, "no isolated raster laid under the node's own live text")
    assertTrue(m.rasterTargets.isEmpty(), "nothing was rastered for it")
    assertNotNull(m.root.text, "the text stays editable")
    assertEquals("Message #composers", m.root.text!!.content)
    val svg = FigmaLayeredSvg.render(m)
    assertTrue(!svg.contains("<image"), "no <image> to double the text")
    assertEquals(1, svg.split(">Message #composers<").size - 1, "the string appears exactly once")
  }
}

private fun bounds(l: Int, t: Int, r: Int, b: Int) = LayoutInspectorBounds(l, t, r, b)

/** A stand-in for the connector's PNG; the model never decodes it, it only carries it through. */
private val png = "iVBORw0KGgo="

/**
 * The shape every Remote Compose component takes: a container whose chrome is drawn by a
 * `drawWithContent` reaching for the native canvas (so no vector capture), over a text child. The
 * draw sits *above* the padding, so it covers more than the node's own (padded) box.
 */
private fun capturedContainer() =
  LayoutInspectorNode(
    nodeId = "card-1",
    component = "Column",
    bounds = bounds(24, 24, 176, 96),
    size = LayoutInspectorSize(152, 72),
    modifiers =
      listOf(LayoutInspectorModifier(name = "drawWithContent", bounds = bounds(0, 0, 200, 120))),
    drawRaster =
      LayoutInspectorDrawRaster(left = 0, top = 0, right = 200, bottom = 120, pngBase64 = png),
    children =
      listOf(
        LayoutInspectorNode(
          nodeId = "label-1",
          component = "Text",
          bounds = bounds(24, 24, 176, 60),
          size = LayoutInspectorSize(152, 36),
        ),
      ),
  )

private fun model(node: LayoutInspectorNode, captureCanvasDraws: Boolean) =
  FigmaSvgModel.from(
    layout = LayoutInspectorPayload(node),
    captureCanvasDraws = captureCanvasDraws,
  )
