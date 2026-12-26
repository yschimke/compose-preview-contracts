package ee.schimke.composeai.data.layoutinspector

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tier 1 — an `Icon`/`Image` backed by a captured [LayoutInspectorVectorGraphic] emits as editable
 * `<path>` layers instead of an opaque `<image>` raster crop, while a bitmap-backed one (no
 * captured graphic) still rasters. The capture side (reflecting the `VectorPainter`) is exercised
 * on-device; this covers the pure model/emitter half from a synthetic payload.
 */
val FigmaSvgVectorIconTest by testSuite {
  testFixture {
    object {
      val star =
        LayoutInspectorVectorGraphic(
          viewportWidth = 24f,
          viewportHeight = 24f,
          paths =
            listOf(
              LayoutInspectorVectorPath(
                pathData = "M12 0L15 9L24 9L17 14L20 24L12 18L4 24L7 14L0 9L9 9Z",
                fillArgb = "#FF112233",
              ),
            ),
        )
    }
  }
    .asContextForEach {
      test("vector backed icon emits paths not raster") {
        val m = model(iconNode(star))
        assertNull(m.root.raster, "a captured vector icon is not an opaque <image> leaf")
        assertTrue(m.rasterTargets.isEmpty(), "no raster crops are scheduled for it")
        val vec = m.root.vector
        assertNotNull(vec, "the layer carries the editable vector")
        assertTrue(vec!!.paths.single().pathData.startsWith("M12 0"))

        val svg = FigmaLayeredSvg.render(m)
        assertFalse(svg.contains("<image"), "no <image> for a vectorised icon")
        assertTrue(svg.contains("<path d=\"M12 0"), "emits a <path>")
        assertTrue(svg.contains("fill=\"#112233\""), "solid fill is carried through")
        // 96px box over a 24-unit viewport ⇒ 4× scale, translated to the placed origin.
        assertTrue(
          svg.contains("transform=\"translate(0 0) scale(4 4)\""),
          "viewport is scaled onto the placed box",
        )
      }

      test("a group transform rides on the path it places") {
        // An `ImageVector` group's translate/scale reaches the emitter as the path's own SVG
        // transform,
        // so the geometry stays where the render drew it without the `d` string being rewritten
        // (yschimke/m3-catalog#200).
        val translated =
          star.copy(paths = star.paths.map { it.copy(transform = "translate(2 2) scale(1.2 1.2)") })
        val m = model(iconNode(translated))
        assertNull(m.root.raster, "a transformed vector icon is still not an <image> leaf")
        assertTrue(m.rasterTargets.isEmpty(), "no raster crops are scheduled for it")

        val svg = FigmaLayeredSvg.render(m)
        assertFalse(svg.contains("<image"), "no <image> for a vectorised icon")
        assertTrue(
          svg.contains(
            """<path d="M12 0L15 9L24 9L17 14L20 24L12 18L4 24L7 14L0 9L9 9Z" """ +
              """transform="translate(2 2) scale(1.2 1.2)"""",
          ),
          "the group transform lands on the <path>, inside the placement group:\n$svg",
        )
      }

      test("bitmap backed icon still rasters") {
        // No captured graphic (a BitmapPainter-backed Icon/Image) ⇒ the opaque-by-name raster
        // fallback.
        val m = model(iconNode(graphic = null))
        assertNotNull(m.root.raster, "a bitmap icon still rasters")
        assertNull(m.root.vector)
        assertTrue(m.rasterTargets.isNotEmpty())
      }

      test("gradient only graphic falls back to raster") {
        // A path whose fill/stroke never resolved to a solid colour (a gradient/brush) carries no
        // paintable path, so the icon falls through to the raster fallback rather than emitting
        // nothing.
        val gradientOnly =
          LayoutInspectorVectorGraphic(
            viewportWidth = 24f,
            viewportHeight = 24f,
            paths = listOf(LayoutInspectorVectorPath(pathData = "M0 0L24 24Z", fillArgb = null)),
          )
        val m = model(iconNode(gradientOnly))
        assertNull(m.root.vector, "no emittable paths ⇒ not a vector layer")
        assertNotNull(m.root.raster, "falls back to the raster crop")
      }
    }
}

private fun bounds(l: Int, t: Int, r: Int, b: Int) = LayoutInspectorBounds(l, t, r, b)

private fun iconNode(graphic: LayoutInspectorVectorGraphic?) =
  LayoutInspectorNode(
    nodeId = "icon-1",
    component = "Icon", // opaque-by-name: without a graphic this rasters
    bounds = bounds(0, 0, 96, 96),
    size = LayoutInspectorSize(96, 96),
    vectorGraphic = graphic,
  )

private fun model(node: LayoutInspectorNode) =
  FigmaSvgModel.from(
    layout = LayoutInspectorPayload(node),
    rasterComponents = FigmaSvgModel.DEFAULT_RASTER_COMPONENTS,
  )
