package ee.schimke.composeai.data.render

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Behavioural tests for the renderer-side [PreviewFilter]. Mirrors the plugin's
 * `PreviewNameFilterTest` in `:preview-discovery` — the two matchers must stay identical (see the
 * class KDoc), so the same cases exercised there are exercised here.
 */
val PreviewFilterTest by testSuite {

  // --- matches (name / FQN) ---------------------------------------------------------------------
  test("empty patterns match everything") {
    assertTrue(PreviewFilter.matches(emptyList(), "FooPreview", "com.example.FooKt"))
    assertTrue(PreviewFilter.matchesId(emptyList(), "anything"))
  }

  test("blank patterns are ignored") {
    assertTrue(PreviewFilter.matches(listOf("  ", ""), "FooPreview", "com.example.FooKt"))
  }

  test("plain pattern matches simple name substring and equality") {
    assertTrue(PreviewFilter.matches(listOf("FooPreview"), "FooPreview", "com.example.FooKt"))
    assertTrue(PreviewFilter.matches(listOf("Foo"), "FooPreview", "com.example.FooKt"))
    assertFalse(PreviewFilter.matches(listOf("Bar"), "FooPreview", "com.example.FooKt"))
  }

  test("plain pattern matches fully qualified name") {
    assertTrue(
      PreviewFilter.matches(listOf("com.example.FooPreview"), "FooPreview", "com.example.FooKt"),
    )
  }

  test("fq name uses package not synthetic holder class") {
    assertEquals("com.example.FooPreview", PreviewFilter.fqName("com.example.FooKt", "FooPreview"))
    assertEquals("FooPreview", PreviewFilter.fqName("FooKt", "FooPreview"))
  }

  test("glob anchors and treats dot as literal") {
    assertTrue(PreviewFilter.matches(listOf("*Preview"), "FooPreview", "com.example.FooKt"))
    assertTrue(PreviewFilter.matches(listOf("Foo*"), "FooPreview", "com.example.FooKt"))
    assertTrue(PreviewFilter.matches(listOf("com.example.*"), "FooPreview", "com.example.FooKt"))
    // A glob is a full anchored match, not a substring: "Foo" alone does not match "FooPreview".
    assertFalse(PreviewFilter.matches(listOf("Fo?"), "FooPreview", "com.example.FooKt"))
    assertTrue(PreviewFilter.matches(listOf("Fo?Preview"), "FooPreview", "com.example.FooKt"))
    // The '.' in the pattern is literal, so it can't match an arbitrary char.
    assertFalse(
      PreviewFilter.matches(listOf("comXexample.FooPreview"), "FooPreview", "com.example.FooKt"),
    )
  }

  test("matching is case sensitive") {
    assertFalse(PreviewFilter.matches(listOf("foopreview"), "FooPreview", "com.example.FooKt"))
  }

  // --- select composition -----------------------------------------------------------------------
  test("name then id then exclude compose") {
    val items =
      rows(
        Row("Foo_Light", "Foo", "com.example.FooKt"),
        Row("Foo_Dark", "Foo", "com.example.FooKt"),
        Row("Bar_Light", "Bar", "com.example.BarKt"),
      )
    // name keeps Foo's two members; id narrows to the light one.
    assertEquals(
      listOf("Foo_Light"),
      select(items, name = listOf("Foo"), id = listOf("*_Light")).map { it.id },
    )
    // exclude drops dark members across the board.
    assertEquals(
      listOf("Foo_Light", "Bar_Light"),
      select(items, exclude = listOf("*_Dark")).map { it.id },
    )
  }

  test("no filter returns everything unchanged") {
    val items = rows(Row("a", "A", "p.AKt"), Row("b", "B", "p.BKt"))
    assertEquals(items, select(items))
  }

  // --- fail-fast --------------------------------------------------------------------------------
  test("name filter matching nothing throws with available list") {
    val items = rows(Row("Foo_Light", "Foo", "com.example.FooKt"))
    val e = assertFailsWith<IllegalStateException> { select(items, name = listOf("Nope")) }
    assertTrue(e.message!!.contains("--preview matched no previews"))
    assertTrue(e.message!!.contains("com.example.Foo"))
  }

  test("id filter matching nothing throws") {
    val items = rows(Row("Foo_Light", "Foo", "com.example.FooKt"))
    assertFailsWith<IllegalStateException> { select(items, id = listOf("*_Dark")) }
  }

  test("exclude removing everything throws") {
    val items = rows(Row("Foo_Dark", "Foo", "com.example.FooKt"))
    assertFailsWith<IllegalStateException> { select(items, exclude = listOf("*_Dark")) }
  }

  test("exclude matching nothing is a no op") {
    val items = rows(Row("Foo_Light", "Foo", "com.example.FooKt"))
    assertEquals(listOf("Foo_Light"), select(items, exclude = listOf("*_Dark")).map { it.id })
  }

  // --- failOnNoMatch = false (kind-restricted sibling view, e.g. XR) ----------------------------
  test("sibling view returns empty instead of throwing on no name match") {
    val items = rows(Row("Xr_1", "XrPreview", "com.example.XrKt"))
    // A filter naming a non-XR preview matches nothing in this XR-only view — no throw, empty
    // result.
    assertEquals(
      emptyList(),
      select(items, name = listOf("RegularComposable"), failOnNoMatch = false),
    )
  }

  test("sibling view returns empty on no id match and full exclude") {
    val items = rows(Row("Xr_dark", "XrPreview", "com.example.XrKt"))
    assertEquals(emptyList(), select(items, id = listOf("nope"), failOnNoMatch = false))
    assertEquals(emptyList(), select(items, exclude = listOf("*_dark"), failOnNoMatch = false))
  }

  test("sibling view still matches when pattern hits") {
    val items = rows(Row("Xr_1", "XrPreview", "com.example.XrKt"), Row("Xr_2", "Other", "p.OKt"))
    assertEquals(
      listOf("Xr_1"),
      select(items, name = listOf("XrPreview"), failOnNoMatch = false).map { it.id },
    )
  }

  // --- system-property parsing ------------------------------------------------------------------
  test("patterns from splits trims and drops blanks") {
    val read = mapOf("k" to " A , B ,, C ")::get
    assertEquals(listOf("A", "B", "C"), PreviewFilter.patternsFrom("k", read))
  }

  test("patterns from absent property is empty") {
    assertEquals(emptyList(), PreviewFilter.patternsFrom("missing") { null })
  }

  test("kept row indices with no patterns keeps every row") {
    assertEquals(listOf(0, 1, 2, 3), PreviewFilter.keptRowIndices(rowSuffixes, emptyList()))
    assertEquals(listOf(0, 1, 2, 3), PreviewFilter.keptRowIndices(rowSuffixes, listOf(" ", "")))
  }

  test("kept row indices drops an exact label") {
    assertEquals(listOf(0, 2, 3), PreviewFilter.keptRowIndices(rowSuffixes, listOf("Crimson")))
  }

  test("kept row indices matches labels case insensitively") {
    // The motivating case: a spec says `modePriority: { dark: deferred }` while the provider value
    // labels itself `Dark`. Unlike `matchesId`, the row axis folds case.
    assertEquals(listOf(0, 1, 3), PreviewFilter.keptRowIndices(rowSuffixes, listOf("teal")))
  }

  test("kept row indices matches globs") {
    assertEquals(listOf(1, 3), PreviewFilter.keptRowIndices(rowSuffixes, listOf("?ea*", "Amber")))
    // Anchored: a bare substring is not a glob and must not match.
    assertEquals(listOf(0, 1, 2, 3), PreviewFilter.keptRowIndices(rowSuffixes, listOf("mber")))
  }

  test("kept row indices ignores the leading underscore") {
    // A caller writes what they read off the filename (`Foo_Crimson.png` -> `Crimson`).
    assertEquals(listOf(0, 1, 2, 3), PreviewFilter.keptRowIndices(rowSuffixes, listOf("_Crimson")))
  }

  test("kept row indices never empties the row set") {
    // A preview that rendered nothing would publish as a component with no pixels — a misconfigured
    // exclusion, not a deferral. Same never-empty rule the desktop renderer applies.
    assertEquals(listOf(0, 1, 2, 3), PreviewFilter.keptRowIndices(rowSuffixes, listOf("*")))
  }

  test("kept row indices leaves an unparameterized preview alone") {
    // The single empty suffix means "no fan-out": no rows, so a row pattern must not delete its
    // only
    // render.
    assertEquals(listOf(0), PreviewFilter.keptRowIndices(listOf(""), listOf("*")))
    assertEquals(listOf(0), PreviewFilter.keptRowIndices(listOf(""), listOf("Dark")))
  }

  test("kept row indices addresses unlabelled rows by index form") {
    assertEquals(
      listOf(0),
      PreviewFilter.keptRowIndices(listOf("_PARAM_0", "_PARAM_1"), listOf("PARAM_1")),
    )
  }

  test("row exclude property is the wire contract with the plugin") {
    assertEquals("composeai.preview.rowExclude", PreviewFilter.ROW_EXCLUDE_PROPERTY)
  }

  test("an anchored pattern matches the exact id only") {
    // Mirrors `SelectPreviewIdsTest` in the plugin — the two matchers must agree, and the anchor is
    // what makes a generated exclusion list safe (issue #3559).
    assertTrue(PreviewFilter.matchesId(listOf("=Foo_Light"), "Foo_Light"))
    assertFalse(PreviewFilter.matchesId(listOf("=Foo_Light"), "Foo_Light_VARIANT_off"))
    // Unanchored keeps its documented substring behaviour.
    assertTrue(PreviewFilter.matchesId(listOf("Foo_Light"), "Foo_Light_VARIANT_off"))
  }

  test("with no file property, falls back to the comma-separated property") {
    assertEquals(
      listOf("Foo", "Bar"),
      PreviewFilter.idExcludesFrom(read = props(PreviewFilter.ID_EXCLUDE_PROPERTY to "Foo, Bar")),
    )
  }

  test("a file carries an id containing commas intact, and wins over the joined property") {
    val ids =
      listOf(
        "ee.schimke.CatalogPreviewsKt.CustomShapeRemoteButton_width=227dp, height=100dp, dpi=320",
        "ee.schimke.CatalogPreviewsKt.NamedLabelRemoteButton_width=227dp, height=100dp, dpi=320",
      )
    assertEquals(
      ids,
      PreviewFilter.idExcludesFrom(
        read =
          props(
            PreviewFilter.ID_EXCLUDE_FILE_PROPERTY to "/excludes.txt",
            PreviewFilter.ID_EXCLUDE_PROPERTY to "ignored",
          ),
        readFile = { path -> if (path == "/excludes.txt") ids else null },
      ),
    )
  }

  /**
   * The live failure this guards: joined and re-split, `dpi=320` becomes a pattern of its own, and
   * a plain pattern matches on SUBSTRING — so it excludes every preview in the module.
   */
  test("the joined form shatters such ids into a pattern that excludes everything") {
    val ids =
      listOf(
        "ee.schimke.CatalogPreviewsKt.CustomShapeRemoteButton_width=227dp, height=100dp, dpi=320",
        "ee.schimke.CatalogPreviewsKt.KeepMe_width=227dp, height=100dp, dpi=320",
      )
    val shattered =
      PreviewFilter.idExcludesFrom(
        read = props(PreviewFilter.ID_EXCLUDE_PROPERTY to ids.joinToString(",")),
      )
    assertTrue(shattered.contains("dpi=320"))
    assertFailsWith<IllegalStateException> {
      PreviewFilter.excludeById(items = ids, excludes = shattered, id = { it })
    }

    // The file form removes only the id it names.
    val fromFile =
      PreviewFilter.idExcludesFrom(
        read = props(PreviewFilter.ID_EXCLUDE_FILE_PROPERTY to "/x"),
        readFile = { listOf(ids[0]) },
      )
    assertEquals(listOf(ids[1]), PreviewFilter.excludeById(ids, fromFile, id = { it }))
  }

  test("blank lines are dropped and entries trimmed") {
    assertEquals(
      listOf("Foo", "Bar"),
      PreviewFilter.idExcludesFrom(
        read = props(PreviewFilter.ID_EXCLUDE_FILE_PROPERTY to "/x"),
        readFile = { listOf("  Foo ", "", "   ", "Bar") },
      ),
    )
  }

  test("an unreadable file fails loudly rather than excluding nothing") {
    val e =
      assertFailsWith<IllegalStateException> {
        PreviewFilter.idExcludesFrom(
          read = props(PreviewFilter.ID_EXCLUDE_FILE_PROPERTY to "/missing"),
          readFile = { null },
        )
      }
    assertTrue(e.message!!.contains("not a readable file"))
  }
}

private data class Row(val id: String, val functionName: String, val className: String)

private fun rows(vararg r: Row) = r.toList()

private fun select(
  items: List<Row>,
  name: List<String> = emptyList(),
  id: List<String> = emptyList(),
  exclude: List<String> = emptyList(),
  failOnNoMatch: Boolean = true,
): List<Row> =
  PreviewFilter.select(
    items = items,
    nameFilters = name,
    idFilters = id,
    idExcludes = exclude,
    functionName = { it.functionName },
    className = { it.className },
    id = { it.id },
    failOnNoMatch = failOnNoMatch,
  )

// --- @PreviewParameter row exclusions ---------------------------------------------------------
/** What `PreviewParameterLabels.suffixesFor` hands the Robolectric expansion for four values. */
private val rowSuffixes = listOf("_Amber", "_Crimson", "_Teal", "_Violet")

// --- idExcludesFrom: the delimiter-free exclusion file (see ID_EXCLUDE_FILE_PROPERTY) ---
private fun props(vararg pairs: Pair<String, String>): (String) -> String? {
  val m = pairs.toMap()
  return { m[it] }
}
