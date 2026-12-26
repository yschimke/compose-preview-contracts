package ee.schimke.composeai.data.layoutinspector

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertTrue

val SemanticsTargetsTest by testSuite {
  test("resolves tag to centre point") {
    val root = node(children = listOf(node(bounds = "100,40,140,80", testTag = "submit")))
    val res = SemanticsTargets.resolve(root, SemanticsTarget.Tag("submit"))
    assertTrue(res is TargetResolution.Resolved)
    val resolved = res as TargetResolution.Resolved
    assertEquals(SemanticsPoint(120, 60), resolved.point)
    assertEquals("submit", resolved.node.testTag)
  }

  test("resolves by ref") {
    val root = node(children = listOf(node(role = "Button")))
    val res = SemanticsTargets.resolve(root, SemanticsTarget.Ref("r/role:Button"))
    assertTrue(res is TargetResolution.Resolved)
  }

  test("missing target is not found") {
    val root = node(children = listOf(node(testTag = "submit")))
    assertEquals(
      TargetResolution.NotFound,
      SemanticsTargets.resolve(root, SemanticsTarget.Tag("cancel")),
    )
  }

  test("a trial measures copy does not make a target ambiguous") {
    // Wear's `AlertDialogContent` subcomposes a trial copy of the whole dialog to choose between
    // its scrolling and fixed layouts, so every string in it appears twice — and the copy is never
    // placed, which is also why it reports the origin instead of a position of its own. Matching
    // it turned an unambiguous target into `Ambiguous` between the real node and one an agent
    // could not have dispatched at.
    val root =
      node(
        children =
          listOf(
            node(bounds = "100,40,140,80", testTag = "submit"),
            node(
              bounds = "0,0,120,40",
              placed = false,
              children = listOf(node(bounds = "0,0,40,40", testTag = "submit")),
            ),
          ),
      )

    val res = SemanticsTargets.resolve(root, SemanticsTarget.Tag("submit"))

    assertTrue(res is TargetResolution.Resolved, "expected a single match, got $res")
    assertEquals(SemanticsPoint(120, 60), (res as TargetResolution.Resolved).point)
  }

  test("an unplaced node is not under the pointer") {
    // It reports the ORIGIN rather than nowhere, so a hit test finds it over the frame's top-left
    // corner — and it wins, being the smaller box.
    val root =
      node(
        bounds = "0,0,200,200",
        children =
          listOf(
            node(bounds = "0,0,200,200", testTag = "screen"),
            node(bounds = "0,0,40,40", placed = false, testTag = "ghost"),
          ),
      )

    assertEquals(SemanticsTarget.Tag("screen"), SemanticsTargets.nodeAt(root, 10, 10))
  }

  test("duplicate tags are ambiguous") {
    val root = node(children = listOf(node(testTag = "row"), node(testTag = "row")))
    val res = SemanticsTargets.resolve(root, SemanticsTarget.Tag("row"))
    assertTrue(res is TargetResolution.Ambiguous)
    assertEquals(2, (res as TargetResolution.Ambiguous).candidates.size)
  }

  test("role and text narrows to one") {
    val root =
      node(
        children =
          listOf(node(role = "Button", text = "Save"), node(role = "Button", text = "Cancel")),
      )
    val res =
      SemanticsTargets.resolve(root, SemanticsTarget.RoleText(role = "Button", text = "cancel"))
    assertTrue(res is TargetResolution.Resolved)
    assertEquals("Cancel", (res as TargetResolution.Resolved).node.text)
  }

  test("text matches accessible label") {
    val root = node(children = listOf(node(role = "Button", label = "Add to cart")))
    val res = SemanticsTargets.resolve(root, SemanticsTarget.RoleText(text = "add to cart"))
    assertTrue(res is TargetResolution.Resolved)
  }

  test("targetable nodes lists handle bearing nodes with refs") {
    val root =
      node(
        children =
          listOf(
            node(testTag = "submit", role = "Button", text = "Submit"),
            node(role = "Button", text = "Cancel"),
            node(), // bare container — no testTag/role/text/label, not clickable
          ),
      )
    val candidates = SemanticsTargets.targetableNodes(root)
    // The bare container drops out; the two buttons stay, each carrying an assigned ref.
    assertEquals(2, candidates.size)
    assertTrue(candidates.all { it.ref != null })
    // testTag-bearing nodes sort first so the agent sees the strongest handle up top.
    assertEquals("submit", candidates.first().testTag)
  }

  test("targetable nodes respects limit") {
    val root = node(children = (1..10).map { node(role = "Button", text = "B$it") })
    assertEquals(3, SemanticsTargets.targetableNodes(root, limit = 3).size)
  }

  // --- nodeAt: pixel → strongest stable handle (issue #2047, record-live bridge) ---
  test("node at prefers test tag") {
    val root = node(children = listOf(node(bounds = "100,40,140,80", testTag = "submit")))
    assertEquals(SemanticsTarget.Tag("submit"), SemanticsTargets.nodeAt(root, 120, 60))
  }

  test("node at falls back to text then ref") {
    val textRoot = node(children = listOf(node(bounds = "0,0,50,20", text = "Save")))
    assertEquals(SemanticsTarget.RoleText(text = "Save"), SemanticsTargets.nodeAt(textRoot, 25, 10))

    // A node with no testTag/text/label but a real position still gets a replayable ref handle.
    val refRoot = node(children = listOf(node(bounds = "0,0,50,20", role = "Button")))
    val hit = SemanticsTargets.nodeAt(refRoot, 25, 10)
    assertTrue(hit is SemanticsTarget.Ref, "expected a ref handle, got $hit")
  }

  test("node at picks deepest smallest node under point") {
    // A small tagged child sits inside a larger tagged container; a click inside the child should
    // resolve to the child (smallest area), matching what a real pointer lands on.
    val root =
      node(
        bounds = "0,0,200,200",
        testTag = "screen",
        children =
          listOf(
            node(
              bounds = "0,0,200,100",
              testTag = "card",
              children = listOf(node(bounds = "10,10,40,40", testTag = "icon")),
            ),
          ),
      )
    assertEquals(SemanticsTarget.Tag("icon"), SemanticsTargets.nodeAt(root, 25, 25))
    // A point inside the card but outside the icon resolves to the card.
    assertEquals(SemanticsTarget.Tag("card"), SemanticsTargets.nodeAt(root, 150, 50))
  }

  test("node at returns null when no targetable node contains the point") {
    val root = node(bounds = "0,0,200,200", children = listOf(node(bounds = "0,0,40,40")))
    // (180,180) is inside the bare root but no targetable node covers it.
    assertEquals(null, SemanticsTargets.nodeAt(root, 180, 180))
  }
}

private fun node(
  bounds: String = "0,0,10,10",
  role: String? = null,
  testTag: String? = null,
  text: String? = null,
  label: String? = null,
  placed: Boolean = true,
  children: List<ComposeSemanticsNode> = emptyList(),
) =
  ComposeSemanticsNode(
    nodeId = "0",
    boundsInRoot = bounds,
    role = role,
    testTag = testTag,
    text = text,
    label = label,
    placed = placed,
    children = children,
  )
