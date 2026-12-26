package ee.schimke.composeai.uibuilder.protocol

import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.security.MessageDigest
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.elementNames
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

@Suppress("DEPRECATION")
val UiBuilderProtocolCompatibilityTest by testSuite {
  for ((name, serializer) in fixtures) {
    test("every V1 fixture strictly round trips: $name") {
      val original = strictJson.parseToJsonElement(fixture(name))
      val decoded = strictJson.decodeFromJsonElement(serializer, original)
      val encoded = strictJson.encodeToJsonElement(serializer, decoded)
      assertEquals(original, encoded, "round-trip mismatch for $name")
    }
  }

  test("fixture inventory is explicit") {
    val present =
      fixturesDir().listFiles().orEmpty().filter { it.extension == "json" }.map { it.name }.toSet()
    assertEquals(fixtures.keys, present)
  }

  test("unknown fields are rejected by strict readers") {
    val original = strictJson.parseToJsonElement(fixture("mcp-export-request.json")) as JsonObject
    val changed = JsonObject(original + ("futureField" to JsonPrimitive(true)))
    assertFailsWith<SerializationException> {
      strictJson.decodeFromJsonElement(McpRequestEnvelopeV1.serializer(), changed)
    }
  }

  test("required envelope fields cannot disappear") {
    assertFailsWith<SerializationException> {
      strictJson.decodeFromString(
        HttpRequestEnvelopeV1.serializer(),
        """{"schemaVersion":1,"requestId":"r","request":{"type":"listCatalogs"}}""",
      )
    }
  }

  test("actor identity is explicit at transport and nested command boundaries") {
    val request =
      strictJson.decodeFromString(
        HttpRequestEnvelopeV1.serializer(),
        fixture("http-commands-request.json"),
      )
    val command = (request.request as ApplyOperationRequestV1).submission as DesignCommandV1
    assertEquals(request.actorId, command.actorId)

    val listRequest =
      strictJson.decodeFromString(
        HttpRequestEnvelopeV1.serializer(),
        fixture("http-list-designs-request.json"),
      )
    val listResponse =
      strictJson.decodeFromString(
        HttpResponseEnvelopeV1.serializer(),
        fixture("http-list-designs-response.json"),
      )
    val requester = (listResponse.response as DesignsResponseV1).designs.single().requesterAccess
    assertEquals(listRequest.actorId, requester.actorId)
  }

  test("clients cannot supply reducer position keys") {
    assertFailsWith<SerializationException> {
      strictJson.decodeFromString(
        NodeLocationV1.serializer(),
        """{"afterNodeId":"anchor","positionKey":{"path":[10],"tieBreaker":"client"}}""",
      )
    }
  }

  test("schema version is encoded even when defaults are disabled") {
    val encoded =
      strictJson.encodeToJsonElement(
        McpRequestEnvelopeV1.serializer(),
        McpRequestEnvelopeV1(
          callId = "call",
          actorId = "actor",
          request = ListCatalogsRequestV1,
        ),
      ) as JsonObject
    assertEquals(JsonPrimitive(UI_BUILDER_SCHEMA_VERSION_V1), encoded["schemaVersion"])
  }

  /**
   * A component that came from a project's library records where from; one authored here records
   * nothing, and must canonicalize to exactly the bytes it did before the field existed.
   *
   * The second half is the load-bearing one. The cross-language document hash is taken over this
   * shape, so a `"source": null` appearing for every component ever written would move the hash of
   * every design in existence. `@EncodeDefault(NEVER)` is what prevents that, and an encoder asking
   * for defaults is the case that would catch its removal — the strict reader used everywhere else
   * in this class has `encodeDefaults = false` and would pass either way.
   */
  /**
   * A design already open can now gain a component, and an imported one carries its provenance.
   *
   * The `components` map arrived able to be carried but not authored: only a whole-document create
   * could hold one. These two mutations are what an import is made of, so their discriminators are
   * a contract — a reducer written against `declareComponent` must keep matching it — and the
   * source has to survive the round trip or the drift check has nothing to compare.
   */
  test("component declarations travel as mutations and keep their source") {
    val declare: DesignMutationV1 =
      DeclareComponentMutationV1(
        componentKey = "contribution-cell",
        declaration =
          DesignComponentV1(
            name = "ContributionCell",
            root = "cell",
            source =
              ComponentSourceV1(
                system = "m3-catalog",
                componentId = "contribution-cell",
                digest = "sha256:abc123",
              ),
          ),
      )
    val declareJson =
      strictJson.encodeToJsonElement(DesignMutationV1.serializer(), declare) as JsonObject
    assertEquals(JsonPrimitive("declareComponent"), declareJson["type"])
    assertEquals(
      declare,
      strictJson.decodeFromJsonElement(DesignMutationV1.serializer(), declareJson),
    )

    val remove: DesignMutationV1 = RemoveComponentMutationV1("contribution-cell")
    val removeJson =
      strictJson.encodeToJsonElement(DesignMutationV1.serializer(), remove) as JsonObject
    assertEquals(JsonPrimitive("removeComponent"), removeJson["type"])
    assertEquals(
      remove,
      strictJson.decodeFromJsonElement(DesignMutationV1.serializer(), removeJson),
    )

    // Editing what one placement passes keeps the placement: the node id is the address every
    // comment, selection and review holds, so changing an argument must not mint a new one.
    val arguments: DesignMutationV1 =
      SetComponentArgumentsMutationV1.Builder(
          nodeId = "cell-3",
          arguments = mapOf("label" to StringValueV1("Mon")),
        )
        .build()
    val argumentsJson =
      strictJson.encodeToJsonElement(DesignMutationV1.serializer(), arguments) as JsonObject
    assertEquals(JsonPrimitive("setComponentArguments"), argumentsJson["type"])
    assertEquals(
      arguments,
      strictJson.decodeFromJsonElement(DesignMutationV1.serializer(), argumentsJson),
    )
    // Passing nothing is a value, not an absence: it stays on the wire under strict encoding.
    val none: DesignMutationV1 =
      SetComponentArgumentsMutationV1.Builder("cell-3", emptyMap()).build()
    val noneJson = strictJson.encodeToJsonElement(DesignMutationV1.serializer(), none) as JsonObject
    assertEquals(JsonObject(emptyMap()), noneJson["arguments"])

    // A batch is atomic, which is why an import needs no operation of its own: the body's inserts
    // and the declaration that names it land together or not at all.
    val batch =
      DesignCommandV1(
        designId = "d",
        operationId = "o",
        actorId = "a",
        clientId = "c",
        baseRevision = 7,
        operations =
          listOf(
            InsertNodeMutationV1(
              node = DesignNodeV1(id = "cell", componentId = "m3/card"),
              location = NodeLocationV1(),
            ),
            declare,
          ),
      )
    assertEquals(
      batch,
      strictJson.decodeFromJsonElement(
        DesignCommandV1.serializer(),
        strictJson.encodeToJsonElement(DesignCommandV1.serializer(), batch),
      ),
    )
  }

  test("an imported component records its source and an authored one adds nothing") {
    // Both switches on: this is the encoder that would write `"source": null` for every
    // component ever authored, and so the one that catches `@EncodeDefault(NEVER)` going missing.
    // The strict reader used elsewhere in this class has `explicitNulls = false` and omits a null
    // whatever the annotation says, so it would pass either way.
    val eager = Json {
      classDiscriminator = "type"
      encodeDefaults = true
      explicitNulls = true
    }

    val authored = DesignComponentV1(name = "ContributionCell", root = "cell")
    val authoredKeys =
      (eager.encodeToJsonElement(DesignComponentV1.serializer(), authored) as JsonObject).keys
    // `source` specifically, not the whole key set: `description` predates this field and carries
    // no such annotation, so it does emit as null under this encoder. That it has done so
    // harmlessly
    // is the evidence that no hasher in practice runs with `explicitNulls` on — the annotation here
    // is belt and braces for the one that might, and this asserts only what it actually guarantees.
    assertEquals(false, "source" in authoredKeys)

    val imported =
      authored.copy(
        source =
          ComponentSourceV1(
            system = "m3-catalog",
            componentId = "contribution-cell",
            digest = "sha256:abc123",
          ),
      )
    val encoded = strictJson.encodeToJsonElement(DesignComponentV1.serializer(), imported)
    assertEquals(
      imported,
      strictJson.decodeFromJsonElement(DesignComponentV1.serializer(), encoded),
    )
    assertEquals(
      JsonPrimitive("sha256:abc123"),
      ((encoded as JsonObject)["source"] as JsonObject)["digest"],
    )
  }

  test("document hash tracks canonical content and survives serialization") {
    val firstHash = sha256("{\"revision\":42}")
    val secondHash = sha256("{\"revision\":43}")
    assertNotEquals(firstHash, secondHash)

    val outcome =
      AcceptedOutcomeV1(
        "operation",
        43,
        101,
        secondHash,
        false,
        documentUpdatedAtEpochMillis = 1_750_000_010_123,
      )
    val encoded = strictJson.encodeToString(AcceptedOutcomeV1.serializer(), outcome)
    assertEquals(
      JsonPrimitive(1_750_000_010_123),
      (strictJson.parseToJsonElement(encoded) as JsonObject)["documentUpdatedAtEpochMillis"],
    )
    assertEquals(outcome, strictJson.decodeFromString(AcceptedOutcomeV1.serializer(), encoded))
  }

  test("legacy delta without document timestamp still round trips") {
    val original = strictJson.parseToJsonElement(fixture("service-delta.json"))
    val decoded = strictJson.decodeFromJsonElement(ServiceDeltaV1.serializer(), original)

    assertEquals(null, decoded.operations.single().outcome.documentUpdatedAtEpochMillis)
    assertEquals(original, strictJson.encodeToJsonElement(ServiceDeltaV1.serializer(), decoded))
  }

  test("design homes use kind and legacy documents remain home less") {
    val homes =
      listOf<DesignHomeV1>(
        DesignHomeV1.Server(url = "http://127.0.0.1:8787", designId = "settings"),
        DesignHomeV1.Repo(path = "designs/settings.json"),
      )
    homes.forEach { home ->
      val encoded = strictJson.encodeToJsonElement(DesignHomeV1.serializer(), home) as JsonObject
      assertEquals(
        JsonPrimitive(if (home is DesignHomeV1.Server) "server" else "repo"),
        encoded["kind"],
      )
      assertEquals(false, "type" in encoded)
      assertEquals(home, strictJson.decodeFromJsonElement(DesignHomeV1.serializer(), encoded))
    }

    val legacy = strictJson.parseToJsonElement(fixture("materialized-confetti.json"))
    val document = strictJson.decodeFromJsonElement(DesignDocumentV1.serializer(), legacy)
    assertNull(document.home)
    assertEquals(legacy, strictJson.encodeToJsonElement(DesignDocumentV1.serializer(), document))
    val eager = Json {
      classDiscriminator = "type"
      encodeDefaults = true
      explicitNulls = true
    }
    val eagerLegacy =
      eager.encodeToJsonElement(DesignDocumentV1.serializer(), document) as JsonObject
    assertEquals(false, "home" in eagerLegacy)

    val withHome = document.copy(home = homes.first())
    val encoded =
      strictJson.encodeToJsonElement(DesignDocumentV1.serializer(), withHome) as JsonObject
    assertEquals(JsonPrimitive("server"), (encoded["home"] as JsonObject)["kind"])
    assertEquals(withHome, strictJson.decodeFromJsonElement(DesignDocumentV1.serializer(), encoded))
  }

  test("catalog upgrade preview binds an ordered diff to the exact candidate") {
    val envelope =
      strictJson.decodeFromString(
        HttpResponseEnvelopeV1.serializer(),
        fixture("http-catalog-upgrade-preview-response.json"),
      )
    val preview = (envelope.response as CatalogUpgradePreviewResponseV1).preview

    assertEquals(CatalogUpgradePreviewStatusV1.READY, preview.status)
    assertEquals(preview.targetCatalogPin, preview.candidateDocument?.catalogPin)
    assertEquals(
      "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
      preview.candidateDocumentHash,
    )
    assertEquals(preview.changes.map { it.path }.sorted(), preview.changes.map { it.path })
    assertEquals(
      listOf(
        ReplaceCatalogUpgradeChangeV1::class,
        ReplaceCatalogUpgradeChangeV1::class,
        RemoveCatalogUpgradeChangeV1::class,
        AddCatalogUpgradeChangeV1::class,
      ),
      preview.changes.map { it::class },
    )
  }

  test("blocked catalog upgrade has diagnostics without a candidate") {
    val envelope =
      strictJson.decodeFromString(
        HttpResponseEnvelopeV1.serializer(),
        fixture("http-catalog-upgrade-blocked-response.json"),
      )
    val preview = (envelope.response as CatalogUpgradePreviewResponseV1).preview

    assertEquals(CatalogUpgradePreviewStatusV1.BLOCKED, preview.status)
    assertNull(preview.candidateDocument)
    assertNull(preview.candidateDocumentHash)
    assertEquals(0, preview.changes.size)
    assertEquals(CatalogUpgradeIssueSeverityV1.ERROR, preview.issues.single().severity)
  }

  test("catalog rollback is an accepted compensating history event") {
    val delta =
      strictJson.decodeFromString(
        ServiceDeltaV1.serializer(),
        fixture("catalog-upgrade-delta.json"),
      )
    val upgrade =
      ((delta.operations[0].submission as DesignCommandV1).operations.single()
        as CatalogUpgradeMutationV1)
    val rollback =
      ((delta.operations[1].submission as DesignCommandV1).operations.single()
        as CatalogUpgradeMutationV1)

    assertEquals(upgrade.sourceCatalogPin, rollback.targetCatalogPin)
    assertEquals(upgrade.targetCatalogPin, rollback.sourceCatalogPin)
    assertEquals("catalog-upgrade-1", rollback.compensatesCatalogUpgradeOperationId)
    assertEquals(upgrade.targetDocumentHash, delta.operations[0].outcome.documentHash)
    assertEquals(rollback.targetDocumentHash, delta.operations[1].outcome.documentHash)
    assertEquals(listOf(14L, 15L), delta.operations.map { it.outcome.sequence })
  }

  val expectedHashes =
    mapOf(
      "materialized-confetti.json" to
        "7a19916f450c735be6ebecfad46498f994d33abcaebf196cac24b5d539eac517",
      "materialized-jetcaster.json" to
        "09b7af04ab546421f72b81b1c49564f044790b8f2db4d2304dc66ff73c148643",
    )
  for ((name, expectedHash) in expectedHashes) {
    test(
      "materialized benchmark documents retain canonical hashes and explicit zero edges: $name",
    ) {
      val original = strictJson.parseToJsonElement(fixture(name))
      val decoded = strictJson.decodeFromJsonElement(DesignDocumentV1.serializer(), original)
      val encoded = strictJson.encodeToJsonElement(DesignDocumentV1.serializer(), decoded)

      assertEquals(original, encoded, "materialized round-trip mismatch for $name")
      assertEquals(true, encoded.toString().contains("\"startDp\":0"))
      assertEquals(expectedHash, sha256(canonicalJson(original)), "source hash mismatch for $name")
      assertEquals(expectedHash, sha256(canonicalJson(encoded)), "encoded hash mismatch for $name")
    }
  }

  test("state authoring mutations round trip inside a command batch") {
    // They have to survive as `DesignMutationV1`, not just on their own: a client sends them inside
    // `DesignCommandV1.operations`, so the discriminator is what carries them.
    val wire =
      """
      {"type":"batch","designId":"d","operationId":"o","actorId":"a","clientId":"c",
       "baseRevision":7,
       "operations":[
         {"type":"setStateVariable","name":"expanded",
          "declaration":{"type":"value","valueType":"bool","initialValue":false,
                         "persistence":"preview"}},
         {"type":"setEventBinding","nodeId":"card","event":"click",
          "actions":[{"type":"toggle","variable":"expanded"}]},
         {"type":"setEventBinding","nodeId":"card","event":"longPress","actions":[]},
         {"type":"removeStateVariable","name":"stale"}
       ]}
      """
        .trimIndent()
        .replace("\n", "")
    val decoded = strictJson.decodeFromString(DesignSubmissionV1.serializer(), wire)
    val command = decoded as DesignCommandV1

    val declared = command.operations[0] as SetStateVariableMutationV1
    assertEquals("expanded", declared.name)
    assertEquals(StateVariableTypeV1.VALUE, declared.declaration.type)

    val bound = command.operations[1] as SetEventBindingMutationV1
    assertEquals(listOf(ToggleActionV1("expanded")), bound.actions)

    // An empty list is how an event is unbound, and it survives the round trip as empty rather
    // than vanishing into the default.
    val unbound = command.operations[2] as SetEventBindingMutationV1
    assertEquals(emptyList<DesignActionV1>(), unbound.actions)

    assertEquals("stale", (command.operations[3] as RemoveStateVariableMutationV1).name)
    assertEquals(
      strictJson.parseToJsonElement(wire),
      strictJson.encodeToJsonElement(DesignSubmissionV1.serializer(), decoded),
    )
  }

  test("host logic rides the document and is set and removed by its own mutations") {
    val legacy =
      strictJson.decodeFromString(
        DesignDocumentV1.serializer(),
        fixture("materialized-confetti.json"),
      )
    // A document written before the field has none, and re-encodes to the same bytes.
    assertNull(legacy.hostLogic)
    assertEquals(
      strictJson.parseToJsonElement(fixture("materialized-confetti.json")),
      strictJson.encodeToJsonElement(DesignDocumentV1.serializer(), legacy),
    )

    val logic =
      HostLogicV1.Builder(HostLogicLanguageV1.JAVASCRIPT, "export function init() {}").build()
    val withLogic = legacy.newBuilder().apply { hostLogic = logic }.build()
    val encoded = strictJson.encodeToJsonElement(DesignDocumentV1.serializer(), withLogic)
    assertEquals(
      strictJson.parseToJsonElement(
        """{"language":"javascript","source":"export function init() {}"}""",
      ),
      (encoded as JsonObject)["hostLogic"],
    )
    assertEquals(
      withLogic,
      strictJson.decodeFromJsonElement(DesignDocumentV1.serializer(), encoded),
    )
    // The `copy` of earlier releases keeps the logic rather than dropping it.
    assertEquals(logic, withLogic.copy(title = "Renamed").hostLogic)

    val set =
      strictJson.decodeFromString(
        DesignMutationV1.serializer(),
        """{"type":"setHostLogic",
            "hostLogic":{"language":"javascript","source":"export function init() {}"}}""",
      )
    assertEquals(SetHostLogicMutationV1.Builder(logic).build(), set)
    assertEquals(
      RemoveHostLogicMutationV1,
      strictJson.decodeFromString(DesignMutationV1.serializer(), """{"type":"removeHostLogic"}"""),
    )
    assertEquals(
      strictJson.parseToJsonElement("""{"type":"removeHostLogic"}"""),
      strictJson.encodeToJsonElement(DesignMutationV1.serializer(), RemoveHostLogicMutationV1),
    )
  }

  test("a host action carries a name and at most one value") {
    val wire =
      """
      {"type":"setEventBinding","nodeId":"key-7","event":"click",
       "actions":[{"type":"toggle","variable":"pressed"},
                  {"type":"hostAction","name":"calc.key","value":"7"},
                  {"type":"hostAction","name":"calc.digit","value":7},
                  {"type":"hostAction","name":"calc.clear"}]}
      """
        .trimIndent()
        .replace("\n", "")
    val bound =
      strictJson.decodeFromString(DesignMutationV1.serializer(), wire) as SetEventBindingMutationV1

    assertEquals(
      listOf(
        ToggleActionV1("pressed"),
        HostActionV1.Builder("calc.key").apply { value = JsonPrimitive("7") }.build(),
        HostActionV1.Builder("calc.digit").apply { value = JsonPrimitive(7) }.build(),
        HostActionV1.Builder("calc.clear").build(),
      ),
      bound.actions,
    )
    // No value is no field, not `"value": null`, so a bare action round-trips byte for byte.
    assertEquals(
      strictJson.parseToJsonElement(wire),
      strictJson.encodeToJsonElement(DesignMutationV1.serializer(), bound),
    )
    // A string stays a string and a number a number: the player sends them as different types.
    val digit = bound.actions[2] as HostActionV1
    assertEquals(false, digit.value!!.isString)
    assertEquals(
      HostActionV1.Builder("calc.key").build(),
      (bound.actions[1] as HostActionV1).newBuilder().apply { value = null }.build(),
    )
  }

  test("removing a state variable is not spelled as an absent declaration") {
    // Strict readers run with explicitNulls = false, so an absent field and a null one are the same
    // bytes. If removal were `declaration: null`, it would be indistinguishable from a malformed
    // declare — so a declare without one is rejected outright and removal has its own type.
    assertFailsWith<SerializationException> {
      strictJson.decodeFromString(
        DesignMutationV1.serializer(),
        """{"type":"setStateVariable","name":"expanded"}""",
      )
    }
  }

  test("unsetting a property has its own mutation and survives inside a command batch") {
    // The explicit spelling of what a null `setProperty` already means to the server (#480): a
    // property leaves the node. Inside `DesignCommandV1.operations`, because the discriminator is
    // what carries it, and beside the set it undoes.
    val wire =
      """
      {"type":"batch","designId":"d","operationId":"o","actorId":"a","clientId":"c",
       "baseRevision":7,
       "operations":[
         {"type":"setProperty","nodeId":"body","property":"verticalArrangement",
          "value":{"type":"enum","value":"spaceBetween"}},
         {"type":"removeNodeProperty","nodeId":"body","property":"verticalArrangement"}
       ]}
      """
        .trimIndent()
        .replace("\n", "")
    val decoded = strictJson.decodeFromString(DesignSubmissionV1.serializer(), wire)
    val command = decoded as DesignCommandV1

    val removed = command.operations[1] as RemoveNodePropertyMutationV1
    assertEquals("body", removed.nodeId)
    assertEquals("verticalArrangement", removed.property)
    assertEquals(
      strictJson.parseToJsonElement(wire),
      strictJson.encodeToJsonElement(DesignSubmissionV1.serializer(), decoded),
    )
    // Both fields are required: a removal that names no property is malformed, not a no-op.
    assertFailsWith<SerializationException> {
      strictJson.decodeFromString(
        DesignMutationV1.serializer(),
        """{"type":"removeNodeProperty","nodeId":"body"}""",
      )
    }
  }

  test("unbinding an event survives encoding rather than becoming an absent field") {
    // Strict readers run with encodeDefaults = false. When `actions` had a default of `emptyList()`
    // an unbind encoded to nothing at all, so the reducer could not tell "remove this handler" from
    // "I said nothing about handlers". Required, it is always on the wire.
    val unbind: DesignMutationV1 = SetEventBindingMutationV1("card", "click", emptyList())
    val encoded =
      strictJson.encodeToJsonElement(DesignMutationV1.serializer(), unbind) as JsonObject

    assertEquals(JsonArray(emptyList()), encoded["actions"])
    assertEquals(unbind, strictJson.decodeFromJsonElement(DesignMutationV1.serializer(), encoded))
  }

  test("a modifier chain round trips in order inside a command batch") {
    // Order is the contract for a modifier chain: padding-then-size is a different layout from
    // size-then-padding. A round trip that preserved the set and not the sequence would be wrong,
    // so this asserts the whole list positionally. That every *type* round trips is
    // `everyModifierTypeIsCarriedByTheLosslessFixture`, which reads the fixture rather than a
    // list here that a new modifier could quietly not join.
    val wire =
      """
      {"type":"batch","designId":"d","operationId":"o","actorId":"a","clientId":"c",
       "baseRevision":9,
       "operations":[
         {"type":"setModifiers","nodeId":"card","modifiers":[
           {"type":"padding","startDp":16,"topDp":8,"endDp":16,"bottomDp":8},
           {"type":"size","widthDp":240,"heightDp":96},
           {"type":"clip","shape":"medium"},
           {"type":"fillMaxWidth"},
           {"type":"fillMaxSize"},
           {"type":"matchParentSize"}]},
         {"type":"setModifiers","nodeId":"row","modifiers":[]}
       ]}
      """
        .trimIndent()
        .replace("\n", "")
    val decoded = strictJson.decodeFromString(DesignSubmissionV1.serializer(), wire)
    val command = decoded as DesignCommandV1

    assertEquals(
      listOf(
        PaddingModifierV1(JsonPrimitive(16), JsonPrimitive(8), JsonPrimitive(16), JsonPrimitive(8)),
        SizeModifierV1(JsonPrimitive(240), JsonPrimitive(96)),
        ClipModifierV1("medium"),
        FillMaxWidthModifierV1,
        FillMaxSizeModifierV1,
        MatchParentSizeModifierV1,
      ),
      (command.operations[0] as SetModifiersMutationV1).modifiers,
    )

    // An empty list clears the chain, and it survives as empty rather than as an absence.
    assertEquals(
      emptyList<DesignModifierV1>(),
      (command.operations[1] as SetModifiersMutationV1).modifiers,
    )
    assertEquals(
      strictJson.parseToJsonElement(wire),
      strictJson.encodeToJsonElement(DesignSubmissionV1.serializer(), decoded),
    )
  }

  test("clearing modifiers survives encoding rather than becoming an absent field") {
    // Same trap as SetEventBindingMutationV1.actions, and the reason `modifiers` has no default:
    // with encodeDefaults = false a defaulted empty list is dropped, so "this node has no
    // modifiers any more" would reach the reducer as "I said nothing about modifiers".
    val cleared: DesignMutationV1 = SetModifiersMutationV1("card", emptyList())
    val encoded =
      strictJson.encodeToJsonElement(DesignMutationV1.serializer(), cleared) as JsonObject

    assertEquals(JsonArray(emptyList()), encoded["modifiers"])
    assertEquals(cleared, strictJson.decodeFromJsonElement(DesignMutationV1.serializer(), encoded))
  }

  test("an environment without a typeface still decodes") {
    // The field is additive, so every document written before it existed must still read. With
    // explicitNulls = false the absent field and an explicit null are the same wire, and both mean
    // "the renderer's platform default" rather than "a face called null".
    val withoutTypeface =
      """
      {"widthDp":412,"heightDp":892,"density":2.625,"theme":"light","locale":"en-US",
       "fontScale":1.0,"layoutDirection":"ltr"}
      """
        .trimIndent()
    val decoded = strictJson.decodeFromString(DesignEnvironmentV1.serializer(), withoutTypeface)

    assertNull(decoded.typeface)
    // …and it does not reappear on the way out, or every stored document would gain a field.
    assertNull(
      (strictJson.encodeToJsonElement(DesignEnvironmentV1.serializer(), decoded) as JsonObject)[
        "typeface"],
    )
  }

  test("a typeface is carried as a bare family name") {
    // The value is a family name, never a file or a URL: the document says WHICH face, and the
    // renderer decides whether it vendors that family or downloads it. A fixture that let a URL
    // through here would make the document host-specific.
    val environment =
      strictJson.decodeFromString(
        DesignEnvironmentV1.serializer(),
        """
        {"widthDp":412,"heightDp":892,"density":2.625,"theme":"light","locale":"en-US",
         "fontScale":1.0,"layoutDirection":"ltr","typeface":"Space Grotesk"}
        """
          .trimIndent(),
      )

    assertEquals("Space Grotesk", environment.typeface)
    assertEquals(
      strictJson.parseToJsonElement(
        """{"widthDp":412,"heightDp":892,"density":2.625,"theme":"light","locale":"en-US","fontScale":1.0,"layoutDirection":"ltr","typeface":"Space Grotesk"}""",
      ),
      strictJson.encodeToJsonElement(DesignEnvironmentV1.serializer(), environment),
    )
  }

  test("setting and resetting a typeface round trip under their discriminators") {
    val set: EnvironmentChangeV1 = SetTypefaceEnvironmentChangeV1("Space Grotesk")
    val reset: EnvironmentChangeV1 = ResetTypefaceEnvironmentChangeV1

    val setWire =
      strictJson.encodeToJsonElement(EnvironmentChangeV1.serializer(), set) as JsonObject
    assertEquals(JsonPrimitive("setTypeface"), setWire["type"])
    assertEquals(JsonPrimitive("Space Grotesk"), setWire["value"])
    assertEquals(set, strictJson.decodeFromJsonElement(EnvironmentChangeV1.serializer(), setWire))

    val resetWire =
      strictJson.encodeToJsonElement(EnvironmentChangeV1.serializer(), reset) as JsonObject
    assertEquals(JsonPrimitive("resetTypeface"), resetWire["type"])
    assertEquals(
      reset,
      strictJson.decodeFromJsonElement(EnvironmentChangeV1.serializer(), resetWire),
    )

    assertEquals(EnvironmentFieldV1.TYPEFACE, set.field)
    assertEquals(EnvironmentFieldV1.TYPEFACE, reset.field)
  }

  test("a Remote profile round-trips under its serial names and is absent when unset") {
    assertEquals(
      listOf("wear-widgets", "launcher-widgets-v6", "launcher-widgets-v7", "androidx"),
      RemoteProfileTargetV1.entries.map {
        strictJson.encodeToJsonElement(RemoteProfileTargetV1.serializer(), it).let { wire ->
          (wire as JsonPrimitive).content
        }
      },
    )
    val profile =
      RemoteProfileV1.Builder(RemoteProfileTargetV1.LAUNCHER_WIDGETS_V7)
        .apply { experimental = true }
        .build()
    val environment =
      DesignEnvironmentV1(
        widthDp = 200,
        heightDp = 100,
        density = 2.0,
        theme = ThemeV1.DARK,
        locale = "en",
        fontScale = 1.0,
        layoutDirection = LayoutDirectionV1.LTR,
        remoteProfile = profile,
      )
    val wire =
      strictJson.encodeToJsonElement(DesignEnvironmentV1.serializer(), environment) as JsonObject
    assertEquals(
      JsonPrimitive("launcher-widgets-v7"),
      (wire["remoteProfile"] as JsonObject)["target"],
    )
    assertEquals(JsonPrimitive(true), (wire["remoteProfile"] as JsonObject)["experimental"])
    assertEquals(
      environment,
      strictJson.decodeFromJsonElement(DesignEnvironmentV1.serializer(), wire),
    )
    assertEquals(
      profile,
      RemoteProfileV1.Builder(RemoteProfileTargetV1.LAUNCHER_WIDGETS_V7)
        .apply { experimental = true }
        .build(),
    )
    assertEquals(profile, profile.newBuilder().build())

    // Unset, it is not on the wire at all, even for an encoder that asks for defaults, so a
    // document written before the field existed canonicalises as it did.
    val plain = environment.copy(remoteProfile = null)
    val eager = Json {
      encodeDefaults = true
      classDiscriminator = "type"
    }
    val plainWire = eager.encodeToJsonElement(DesignEnvironmentV1.serializer(), plain) as JsonObject
    assertEquals(false, "remoteProfile" in plainWire)
    val old = JsonObject(wire - "remoteProfile")
    assertEquals(
      null,
      strictJson.decodeFromJsonElement(DesignEnvironmentV1.serializer(), old).remoteProfile,
    )
  }

  test("the environment keeps the constructor and copy it had before remoteProfile") {
    // The positional shape released consumers compiled against: sixteen parameters, no profile.
    val environment =
      DesignEnvironmentV1(
        200,
        100,
        2.0,
        ThemeV1.DARK,
        null,
        "en",
        1.0,
        LayoutDirectionV1.LTR,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        emptyList(),
      )
    assertEquals(null, environment.remoteProfile)
    val profiled =
      environment.copy(
        remoteProfile = RemoteProfileV1.Builder(RemoteProfileTargetV1.WEAR_WIDGETS).build(),
      )
    // The old copy keeps the profile it does not name.
    val resized = profiled.copy(200, 120, 2.0, ThemeV1.DARK, null, "en", 1.0, LayoutDirectionV1.LTR)
    assertEquals(profiled.remoteProfile, resized.remoteProfile)
    assertEquals(120, resized.heightDp)
  }

  test("a WFF version defaults to 2, is absent at the default and round-trips otherwise") {
    val plain = wffEnvironment()
    assertEquals(2, plain.wffVersion)
    val eager = Json {
      encodeDefaults = true
      classDiscriminator = "type"
    }
    // Absent at the default, even for an encoder that asks for defaults, so a document written
    // before the field existed canonicalises as it did.
    val plainWire = eager.encodeToJsonElement(DesignEnvironmentV1.serializer(), plain) as JsonObject
    assertEquals(false, "wffVersion" in plainWire)

    val v4 = plain.newBuilder().apply { wffVersion = DesignEnvironmentV1.MAX_WFF_VERSION }.build()
    val wire = strictJson.encodeToJsonElement(DesignEnvironmentV1.serializer(), v4) as JsonObject
    assertEquals(JsonPrimitive(5), wire["wffVersion"])
    assertEquals(v4, strictJson.decodeFromJsonElement(DesignEnvironmentV1.serializer(), wire))

    // A document from before the field decodes to the default.
    val old = JsonObject(wire - "wffVersion")
    assertEquals(
      DesignEnvironmentV1.DEFAULT_WFF_VERSION,
      strictJson.decodeFromJsonElement(DesignEnvironmentV1.serializer(), old).wffVersion,
    )
    assertEquals(1, DesignEnvironmentV1.MIN_WFF_VERSION)
    assertEquals(5, DesignEnvironmentV1.MAX_WFF_VERSION)
  }

  test("a reader that predates the WFF version keeps working over a document that sets one") {
    val v3 = wffEnvironment().newBuilder().apply { wffVersion = 3 }.build()
    val wire = strictJson.encodeToJsonElement(DesignEnvironmentV1.serializer(), v3) as JsonObject
    // Old readers ignore unknown keys (the Json in service use does), and lose only the version.
    val lenient = Json {
      ignoreUnknownKeys = true
      classDiscriminator = "type"
    }
    val decoded = lenient.decodeFromJsonElement(DesignEnvironmentV1.serializer(), wire)
    assertEquals(192, decoded.widthDp)
    assertEquals(true, "wffVersion" in wire)
  }

  test("the environment keeps the constructor and copy it had before wffVersion") {
    // The positional shape released consumers compiled against: seventeen parameters.
    val environment =
      DesignEnvironmentV1(
        192,
        192,
        2.0,
        ThemeV1.DARK,
        null,
        "en",
        1.0,
        LayoutDirectionV1.LTR,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        emptyList(),
        null,
      )
    assertEquals(2, environment.wffVersion)
    val v4 = environment.newBuilder().apply { wffVersion = 4 }.build()
    // The old copy keeps the version it does not name.
    val resized =
      v4.copy(
        192,
        200,
        2.0,
        ThemeV1.DARK,
        null,
        "en",
        1.0,
        LayoutDirectionV1.LTR,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        emptyList(),
        null,
      )
    assertEquals(4, resized.wffVersion)
    assertEquals(200, resized.heightDp)
  }

  test("setting and resetting a WFF version round-trip under their discriminators") {
    val set: EnvironmentChangeV1 = SetWffVersionEnvironmentChangeV1.Builder(3).build()
    assertEquals(set, (set as SetWffVersionEnvironmentChangeV1).newBuilder().build())
    val reset: EnvironmentChangeV1 = ResetWffVersionEnvironmentChangeV1
    val setWire =
      strictJson.encodeToJsonElement(EnvironmentChangeV1.serializer(), set) as JsonObject
    assertEquals(JsonPrimitive("setWffVersion"), setWire["type"])
    assertEquals(JsonPrimitive(3), setWire["value"])
    assertEquals(set, strictJson.decodeFromJsonElement(EnvironmentChangeV1.serializer(), setWire))
    val resetWire =
      strictJson.encodeToJsonElement(EnvironmentChangeV1.serializer(), reset) as JsonObject
    assertEquals(JsonPrimitive("resetWffVersion"), resetWire["type"])
    assertEquals(
      reset,
      strictJson.decodeFromJsonElement(EnvironmentChangeV1.serializer(), resetWire),
    )
    assertEquals(EnvironmentFieldV1.WFF_VERSION, set.field)
    assertEquals(EnvironmentFieldV1.WFF_VERSION, reset.field)
  }

  test("single-value environment changes build through a Builder identically to the constructor") {
    val ser = EnvironmentChangeV1.serializer()
    fun check(
      built: EnvironmentChangeV1,
      constructed: EnvironmentChangeV1,
      rebuilt: EnvironmentChangeV1,
      expectedValue: JsonElement?,
    ) {
      assertEquals(constructed, built)
      assertEquals(rebuilt, built)
      val wire = strictJson.encodeToJsonElement(ser, built) as JsonObject
      assertEquals(strictJson.encodeToJsonElement(ser, constructed), wire)
      assertEquals(built, strictJson.decodeFromJsonElement(ser, wire))
      if (expectedValue != null) assertEquals(expectedValue, wire["value"])
      assertEquals(setOf("type", "value"), wire.keys)
    }
    check(
      SetWidthDpEnvironmentChangeV1.Builder(320).build(),
      SetWidthDpEnvironmentChangeV1(320),
      SetWidthDpEnvironmentChangeV1.Builder(320).build().newBuilder().build(),
      JsonPrimitive(320),
    )
    check(
      SetHeightDpEnvironmentChangeV1.Builder(480).build(),
      SetHeightDpEnvironmentChangeV1(480),
      SetHeightDpEnvironmentChangeV1.Builder(480).build().newBuilder().build(),
      JsonPrimitive(480),
    )
    check(
      SetDensityEnvironmentChangeV1.Builder(2.5).build(),
      SetDensityEnvironmentChangeV1(2.5),
      SetDensityEnvironmentChangeV1.Builder(2.5).build().newBuilder().build(),
      JsonPrimitive(2.5),
    )
    check(
      SetThemeEnvironmentChangeV1.Builder(ThemeV1.DARK).build(),
      SetThemeEnvironmentChangeV1(ThemeV1.DARK),
      SetThemeEnvironmentChangeV1.Builder(ThemeV1.DARK).build().newBuilder().build(),
      JsonPrimitive("dark"),
    )
    check(
      SetLocaleEnvironmentChangeV1.Builder("fr-FR").build(),
      SetLocaleEnvironmentChangeV1("fr-FR"),
      SetLocaleEnvironmentChangeV1.Builder("fr-FR").build().newBuilder().build(),
      JsonPrimitive("fr-FR"),
    )
    check(
      SetFontScaleEnvironmentChangeV1.Builder(1.5).build(),
      SetFontScaleEnvironmentChangeV1(1.5),
      SetFontScaleEnvironmentChangeV1.Builder(1.5).build().newBuilder().build(),
      JsonPrimitive(1.5),
    )
    check(
      SetLayoutDirectionEnvironmentChangeV1.Builder(LayoutDirectionV1.RTL).build(),
      SetLayoutDirectionEnvironmentChangeV1(LayoutDirectionV1.RTL),
      SetLayoutDirectionEnvironmentChangeV1.Builder(LayoutDirectionV1.RTL)
        .build()
        .newBuilder()
        .build(),
      JsonPrimitive("rtl"),
    )
    check(
      SetDynamicColorEnvironmentChangeV1.Builder(true).build(),
      SetDynamicColorEnvironmentChangeV1(true),
      SetDynamicColorEnvironmentChangeV1.Builder(true).build().newBuilder().build(),
      JsonPrimitive(true),
    )
    check(
      SetWindowPostureEnvironmentChangeV1.Builder(WindowPostureV1.BOOK).build(),
      SetWindowPostureEnvironmentChangeV1(WindowPostureV1.BOOK),
      SetWindowPostureEnvironmentChangeV1.Builder(WindowPostureV1.BOOK)
        .build()
        .newBuilder()
        .build(),
      JsonPrimitive("book"),
    )
    check(
      SetBrowserZoomPercentEnvironmentChangeV1.Builder(125).build(),
      SetBrowserZoomPercentEnvironmentChangeV1(125),
      SetBrowserZoomPercentEnvironmentChangeV1.Builder(125).build().newBuilder().build(),
      JsonPrimitive(125),
    )
    check(
      SetFixedTimeEnvironmentChangeV1.Builder("2026-01-01T10:00:00Z").build(),
      SetFixedTimeEnvironmentChangeV1("2026-01-01T10:00:00Z"),
      SetFixedTimeEnvironmentChangeV1.Builder("2026-01-01T10:00:00Z").build().newBuilder().build(),
      JsonPrimitive("2026-01-01T10:00:00Z"),
    )
    check(
      SetAnimationsEnvironmentChangeV1.Builder(AnimationStateV1.RUNNING).build(),
      SetAnimationsEnvironmentChangeV1(AnimationStateV1.RUNNING),
      SetAnimationsEnvironmentChangeV1.Builder(AnimationStateV1.RUNNING)
        .build()
        .newBuilder()
        .build(),
      JsonPrimitive("running"),
    )
    check(
      SetNetworkAccessEnvironmentChangeV1.Builder(true).build(),
      SetNetworkAccessEnvironmentChangeV1(true),
      SetNetworkAccessEnvironmentChangeV1.Builder(true).build().newBuilder().build(),
      JsonPrimitive(true),
    )
    check(
      SetBackgroundEnvironmentChangeV1.Builder(StringValueV1("x")).build(),
      SetBackgroundEnvironmentChangeV1(StringValueV1("x")),
      SetBackgroundEnvironmentChangeV1.Builder(StringValueV1("x")).build().newBuilder().build(),
      null,
    )
    check(
      SetTypefaceEnvironmentChangeV1.Builder("Inter").build(),
      SetTypefaceEnvironmentChangeV1("Inter"),
      SetTypefaceEnvironmentChangeV1.Builder("Inter").build().newBuilder().build(),
      JsonPrimitive("Inter"),
    )
    check(
      SetExportDevicesEnvironmentChangeV1.Builder(listOf("a", "b")).build(),
      SetExportDevicesEnvironmentChangeV1(listOf("a", "b")),
      SetExportDevicesEnvironmentChangeV1.Builder(listOf("a", "b")).build().newBuilder().build(),
      JsonArray(listOf(JsonPrimitive("a"), JsonPrimitive("b"))),
    )
    check(
      SetRemoteProfileEnvironmentChangeV1.Builder(
          RemoteProfileV1.Builder(RemoteProfileTargetV1.LAUNCHER_WIDGETS_V6).build(),
        )
        .build(),
      SetRemoteProfileEnvironmentChangeV1(
        RemoteProfileV1.Builder(RemoteProfileTargetV1.LAUNCHER_WIDGETS_V6).build(),
      ),
      SetRemoteProfileEnvironmentChangeV1.Builder(
          RemoteProfileV1.Builder(RemoteProfileTargetV1.LAUNCHER_WIDGETS_V6).build(),
        )
        .build()
        .newBuilder()
        .build(),
      null,
    )
    // A Builder var is mutable and newBuilder() derives a modified copy without touching the
    // source.
    val width = SetWidthDpEnvironmentChangeV1.Builder(320).build()
    val wider = width.newBuilder().apply { value = 640 }.build()
    assertEquals(320, width.value)
    assertEquals(640, wider.value)
  }

  test("setting and resetting a Remote profile round-trip under their discriminators") {
    val set: EnvironmentChangeV1 =
      SetRemoteProfileEnvironmentChangeV1(
        RemoteProfileV1.Builder(RemoteProfileTargetV1.LAUNCHER_WIDGETS_V6).build(),
      )
    val reset: EnvironmentChangeV1 = ResetRemoteProfileEnvironmentChangeV1
    val setWire =
      strictJson.encodeToJsonElement(EnvironmentChangeV1.serializer(), set) as JsonObject
    assertEquals(JsonPrimitive("setRemoteProfile"), setWire["type"])
    assertEquals(set, strictJson.decodeFromJsonElement(EnvironmentChangeV1.serializer(), setWire))
    val resetWire =
      strictJson.encodeToJsonElement(EnvironmentChangeV1.serializer(), reset) as JsonObject
    assertEquals(JsonPrimitive("resetRemoteProfile"), resetWire["type"])
    assertEquals(
      reset,
      strictJson.decodeFromJsonElement(EnvironmentChangeV1.serializer(), resetWire),
    )
    assertEquals(EnvironmentFieldV1.REMOTE_PROFILE, set.field)
    assertEquals(EnvironmentFieldV1.REMOTE_PROFILE, reset.field)
  }

  test("every modifier type is carried by the lossless fixture") {
    // The vocabulary and the fixture are two halves of one promise: the fixture is what proves a
    // type survives a strict round trip, and a modifier that is not in it is a type nothing has
    // ever encoded. Reflected over the sealed hierarchy rather than listed, so the next modifier
    // added to `DesignModifierV1` fails here until the fixture carries it.
    val document =
      strictJson
        .decodeFromString(
          LosslessProtocolFixtureV1.serializer(),
          fixture("lossless-document-command.json"),
        )
        .document
    val carried =
      document.nodes.values
        .flatMap(DesignNodeV1::modifiers)
        .map { modifier ->
          (strictJson.encodeToJsonElement(DesignModifierV1.serializer(), modifier) as JsonObject)
            .getValue("type")
            .let { (it as JsonPrimitive).content }
        }
        .toSet()

    assertEquals(modifierSerialNames(), carried)
  }

  test("a scoped modifier names the axis its scope aligns") {
    // Three alignment modifiers rather than one with every value: a Row aligns vertically and a
    // Column horizontally, so a single `align` would carry values half its uses must ignore, and
    // a document could say "align this row child to the start" and mean nothing.
    val box: DesignModifierV1 = AlignModifierV1(AlignmentV1.BOTTOM_END)
    val column: DesignModifierV1 = AlignHorizontalModifierV1(HorizontalAlignmentV1.END)
    val row: DesignModifierV1 = AlignVerticalModifierV1(VerticalAlignmentV1.CENTER_VERTICALLY)

    listOf(box, column, row).forEach { modifier ->
      val encoded =
        strictJson.encodeToJsonElement(DesignModifierV1.serializer(), modifier) as JsonObject
      assertEquals(
        modifier,
        strictJson.decodeFromJsonElement(DesignModifierV1.serializer(), encoded),
      )
    }
    assertEquals(
      "bottomEnd",
      (strictJson.encodeToJsonElement(DesignModifierV1.serializer(), box) as JsonObject)[
          "alignment"]
        ?.let { (it as JsonPrimitive).content },
    )
  }

  test("the fills stay fieldless so stored documents keep their bytes") {
    // `fillMaxWidth(0.5f)` is deliberately absent: these three are data objects whose encoded form
    // is the discriminator and nothing else, and giving them a fraction would change the bytes of
    // every document already stored — and every canonical hash taken over one.
    listOf(FillMaxSizeModifierV1, FillMaxWidthModifierV1, FillMaxHeightModifierV1).forEach {
      modifier ->
      val encoded =
        strictJson.encodeToJsonElement(DesignModifierV1.serializer(), modifier) as JsonObject
      assertEquals(setOf("type"), encoded.keys)
    }
  }

  test("every environment field has a change that names it") {
    // The enum and the change set are two halves of one vocabulary. A field with no change is a
    // value a client can read and never write — which is exactly how `typeface` would have shipped
    // if only the document class had been touched.
    val named =
      setOf(
        SetWidthDpEnvironmentChangeV1(0).field,
        SetHeightDpEnvironmentChangeV1(0).field,
        SetDensityEnvironmentChangeV1(1.0).field,
        SetThemeEnvironmentChangeV1(ThemeV1.LIGHT).field,
        SetDynamicColorEnvironmentChangeV1(true).field,
        SetLocaleEnvironmentChangeV1("en").field,
        SetFontScaleEnvironmentChangeV1(1.0).field,
        SetLayoutDirectionEnvironmentChangeV1(LayoutDirectionV1.LTR).field,
        SetWindowPostureEnvironmentChangeV1(WindowPostureV1.FLAT).field,
        SetBrowserZoomPercentEnvironmentChangeV1(100).field,
        SetFixedTimeEnvironmentChangeV1("10:10").field,
        SetAnimationsEnvironmentChangeV1(AnimationStateV1.SETTLED).field,
        SetNetworkAccessEnvironmentChangeV1(false).field,
        SetBackgroundEnvironmentChangeV1(StringValueV1("x")).field,
        SetTypefaceEnvironmentChangeV1("Inter").field,
        SetExportDevicesEnvironmentChangeV1(listOf("id:pixel_6")).field,
        SetRemoteProfileEnvironmentChangeV1(
            RemoteProfileV1.Builder(RemoteProfileTargetV1.ANDROIDX).build(),
          )
          .field,
        SetWffVersionEnvironmentChangeV1.Builder(2).build().field,
      )

    assertEquals(EnvironmentFieldV1.entries.toSet(), named)
  }

  test("asset size and provenance are never encoded when absent") {
    val plain =
      AssetBindingV1("image/png", "sha256:abc", UploadedAssetSourceV1("assets/a.png"), 8, 8)
    val encoded = strictJson.encodeToJsonElement(AssetBindingV1.serializer(), plain) as JsonObject
    // The cross-language document hash is over this shape, so a binding written before these
    // fields existed has to canonicalize to exactly what it did then, even for an encoder that
    // asks for defaults.
    val withDefaults =
      Json {
          encodeDefaults = true
          explicitNulls = false
        }
        .encodeToJsonElement(AssetBindingV1.serializer(), plain) as JsonObject
    assertEquals(encoded.keys, withDefaults.keys)
    assertNull(encoded["sizeBytes"])
    assertNull(encoded["provenance"])

    val described =
      plain.copy(
        sizeBytes = 2048,
        provenance = AssetProvenanceV1("github:alice", 1_700_000_000_000, "logo.png"),
      )
    val roundTrip =
      strictJson.decodeFromJsonElement(
        AssetBindingV1.serializer(),
        strictJson.encodeToJsonElement(AssetBindingV1.serializer(), described),
      )
    assertEquals(described, roundTrip)
  }

  test("an asset quota rides on the design state and its rejection code is named") {
    val quota = AssetQuotaV1(usedBytes = 900, limitBytes = 1_000, maxAssetBytes = 500)
    val encoded = strictJson.encodeToJsonElement(AssetQuotaV1.serializer(), quota) as JsonObject
    assertEquals(setOf("usedBytes", "limitBytes", "maxAssetBytes"), encoded.keys)
    assertEquals(
      "assetQuotaExceeded",
      (strictJson.encodeToJsonElement(
          RejectionCodeV1.serializer(),
          RejectionCodeV1.ASSET_QUOTA_EXCEEDED,
        ) as JsonPrimitive)
        .content,
    )
  }

  test("a conflict explanation is optional and round trips") {
    val bare = CommandConflictV1(ConflictCodeV1.STALE_PROPERTY_WRITE, "card", "text", 4)
    val bareJson =
      strictJson.encodeToJsonElement(CommandConflictV1.serializer(), bare) as JsonObject
    assertNull(bareJson["explanation"])

    val explained =
      bare.copy(explanation = "bob changed this text at revision 5; that edit was kept")
    val roundTrip =
      strictJson.decodeFromJsonElement(
        CommandConflictV1.serializer(),
        strictJson.encodeToJsonElement(CommandConflictV1.serializer(), explained),
      )
    assertEquals(explained, roundTrip)
  }

  /**
   * A jar compiled against an earlier release calls the synthetic `(..., Int,
   * DefaultConstructorMarker)` constructor whenever it leaves a defaulted argument out. A primary
   * constructor that only gains a parameter has no such constructor, so those jars fail with
   * `NoSuchMethodError` at runtime, the first time they build the type: contracts 3.13.0 shipped
   * that break, and compose-preview-server's tests found it (86 failures). These are the
   * descriptors 3.12.0 exposed, and they must keep existing.
   */
  test("constructors that earlier releases call keep their default-argument form") {
    val marker = Class.forName("kotlin.jvm.internal.DefaultConstructorMarker")
    fun hasDefaultsConstructor(type: Class<*>, vararg leading: Class<*>) {
      val parameters = leading.toList() + Int::class.javaPrimitiveType!! + marker
      type.getDeclaredConstructor(*parameters.toTypedArray())
    }
    hasDefaultsConstructor(
      DesignStateV1::class.java,
      Int::class.javaPrimitiveType!!,
      Long::class.javaPrimitiveType!!,
      DesignDocumentV1::class.java,
    )
    hasDefaultsConstructor(
      AssetBindingV1::class.java,
      String::class.java,
      String::class.java,
      AssetSourceV1::class.java,
      Int::class.javaObjectType,
      Int::class.javaObjectType,
    )
    hasDefaultsConstructor(
      CommandConflictV1::class.java,
      ConflictCodeV1::class.java,
      String::class.java,
      String::class.java,
      Long::class.javaPrimitiveType!!,
      EnvironmentFieldV1::class.java,
    )
    // And the copy() of earlier releases, which Kotlin callers reach through copy$default.
    DesignStateV1::class
      .java
      .getDeclaredMethod(
        "copy",
        Int::class.javaPrimitiveType!!,
        Long::class.javaPrimitiveType!!,
        DesignDocumentV1::class.java,
      )
  }

  test("the design environment has a builder that carries every field") {
    val profile =
      RemoteProfileV1.Builder(RemoteProfileTargetV1.WEAR_WIDGETS)
        .also { it.experimental = true }
        .build()
    val built =
      DesignEnvironmentV1.Builder(
          widthDp = 192,
          heightDp = 192,
          density = 2.0,
          theme = ThemeV1.DARK,
          locale = "en-US",
          fontScale = 1.0,
          layoutDirection = LayoutDirectionV1.LTR,
        )
        .also {
          it.typeface = "Roboto Flex"
          it.exportDevices = listOf("wearos_small_round")
          it.remoteProfile = profile
        }
        .build()
    assertEquals(
      DesignEnvironmentV1(
        widthDp = 192,
        heightDp = 192,
        density = 2.0,
        theme = ThemeV1.DARK,
        locale = "en-US",
        fontScale = 1.0,
        layoutDirection = LayoutDirectionV1.LTR,
        typeface = "Roboto Flex",
        exportDevices = listOf("wearos_small_round"),
        remoteProfile = profile,
      ),
      built,
    )
    assertEquals(built, built.newBuilder().build())
    assertEquals(null, built.newBuilder().also { it.remoteProfile = null }.build().remoteProfile)
  }

  test("builders construct and derive the types that keep gaining fields") {
    val binding =
      AssetBindingV1.Builder("image/png", "sha256:abc", UploadedAssetSourceV1("assets/a.png"))
        .also {
          it.widthPx = 8
          it.sizeBytes = 2048
          it.provenance = AssetProvenanceV1("github:alice")
        }
        .build()
    assertEquals(2048L, binding.sizeBytes)
    assertEquals(binding, binding.newBuilder().build())
    val wider = binding.newBuilder().also { it.widthPx = 16 }.build()
    assertEquals(16, wider.widthPx)
    // A derived value keeps everything but what was changed.
    assertEquals(binding.provenance, wider.provenance)

    val conflict =
      CommandConflictV1.Builder(ConflictCodeV1.STALE_PROPERTY_WRITE, 4)
        .also {
          it.nodeId = "card"
          it.field = "text"
          it.explanation = "bob changed this text first"
        }
        .build()
    assertEquals("bob changed this text first", conflict.explanation)
    assertEquals(conflict, conflict.newBuilder().build())

    val document =
      strictJson.decodeFromString(
        DesignDocumentV1.serializer(),
        fixture("materialized-components.json"),
      )
    val state =
      DesignStateV1.Builder(7, document)
        .also { it.assetQuota = AssetQuotaV1(usedBytes = 1, limitBytes = 10) }
        .build()
    assertEquals(state, state.newBuilder().build())
    assertEquals(10L, state.assetQuota?.limitBytes)
  }

  test("a batch carries the revision its author saw only when it differs") {
    val ops =
      listOf<DesignMutationV1>(
        InsertNodeMutationV1(
          node = DesignNodeV1(id = "cell", componentId = "m3/card"),
          location = NodeLocationV1(),
        ),
      )
    val live = DesignCommandV1.Builder("d", "o1", "a", "c", 9, ops).build()
    assertNull(live.stalenessBaseRevision)
    // Absent on the wire, so a service that predates the field reads exactly what it always did.
    val liveJson = strictJson.encodeToJsonElement(DesignCommandV1.serializer(), live) as JsonObject
    assertEquals(false, "stalenessBaseRevision" in liveJson)
    assertEquals(live, DesignCommandV1("d", "o1", "a", "c", 9, ops))

    val replayed =
      DesignCommandV1.Builder("d", "o2", "a", "c", 12, ops)
        .apply { stalenessBaseRevision = 4 }
        .build()
    val replayedJson =
      strictJson.encodeToJsonElement(DesignCommandV1.serializer(), replayed) as JsonObject
    assertEquals(JsonPrimitive(4L), replayedJson["stalenessBaseRevision"])
    assertEquals(
      replayed,
      strictJson.decodeFromJsonElement(DesignCommandV1.serializer(), replayedJson),
    )

    // newBuilder and the released copy both keep the field.
    assertEquals(replayed, replayed.newBuilder().build())
    assertEquals(4L, replayed.copy(baseRevision = 13).stalenessBaseRevision)
    assertEquals(13L, replayed.newBuilder().apply { baseRevision = 13 }.build().baseRevision)
  }

  test("a host input's declaration decodes and keeps its persistence") {
    // The editor has written `"persistence": "host"` since host inputs shipped; a service decoding
    // the document refused it until StatePersistenceV1 named it.
    val wire =
      """{"type":"text","valueType":"string","nullable":false,"initialValue":"0","persistence":"host"}"""
    val declaration = strictJson.decodeFromString(StateVariableV1.serializer(), wire)
    assertEquals(StatePersistenceV1.HOST, declaration.persistence)
    assertEquals(
      strictJson.parseToJsonElement(wire),
      strictJson.encodeToJsonElement(StateVariableV1.serializer(), declaration),
    )
  }
}

private val strictJson = Json {
  classDiscriminator = "type"
  encodeDefaults = false
  explicitNulls = false
  ignoreUnknownKeys = false
}

private val fixtures: Map<String, KSerializer<Any>> =
  mapOf(
    fixtureSerializer("catalog.json", CatalogCapabilityV1.serializer()),
    fixtureSerializer("catalog-templates.json", CatalogTemplateDocumentsV1.serializer()),
    fixtureSerializer("catalog-upgrade-delta.json", ServiceDeltaV1.serializer()),
    // A design home is a sealed reference rather than a document field: pin both concrete wire
    // forms independently so another implementation gets canonical bytes for each discriminator.
    fixtureSerializer("design-home-server.json", DesignHomeV1.serializer()),
    fixtureSerializer("design-home-repo.json", DesignHomeV1.serializer()),
    fixtureSerializer("lossless-document-command.json", LosslessProtocolFixtureV1.serializer()),
    fixtureSerializer("materialized-confetti.json", DesignDocumentV1.serializer()),
    fixtureSerializer("materialized-jetcaster.json", DesignDocumentV1.serializer()),
    // A design that defines a component and places it, which is the only fixture where a body
    // hangs outside `roots` and a value reads a parameter rather than saying one.
    fixtureSerializer("materialized-components.json", DesignDocumentV1.serializer()),
    fixtureSerializer("design-state.json", DesignStateV1.serializer()),
    fixtureSerializer("http-access-conflict-response.json", HttpResponseEnvelopeV1.serializer()),
    fixtureSerializer("http-commands-request.json", HttpRequestEnvelopeV1.serializer()),
    fixtureSerializer(
      "http-catalog-upgrade-blocked-response.json",
      HttpResponseEnvelopeV1.serializer(),
    ),
    fixtureSerializer(
      "http-catalog-upgrade-preview-request.json",
      HttpRequestEnvelopeV1.serializer(),
    ),
    fixtureSerializer(
      "http-catalog-upgrade-preview-response.json",
      HttpResponseEnvelopeV1.serializer(),
    ),
    fixtureSerializer("http-conflict-response.json", HttpResponseEnvelopeV1.serializer()),
    fixtureSerializer("http-list-designs-request.json", HttpRequestEnvelopeV1.serializer()),
    fixtureSerializer("http-list-designs-response.json", HttpResponseEnvelopeV1.serializer()),
    fixtureSerializer("service-delta.json", ServiceDeltaV1.serializer()),
    fixtureSerializer("mcp-design-access-response.json", McpResponseEnvelopeV1.serializer()),
    fixtureSerializer("mcp-export-request.json", McpRequestEnvelopeV1.serializer()),
    fixtureSerializer("mcp-export-response.json", McpResponseEnvelopeV1.serializer()),
    fixtureSerializer("mcp-get-design-access-request.json", McpRequestEnvelopeV1.serializer()),
    fixtureSerializer(
      "mcp-update-design-access-request.json",
      McpRequestEnvelopeV1.serializer(),
    ),
    fixtureSerializer("session-presence.json", DesignUpdateEnvelopeV1.serializer()),
    // The three records that sit beside a design rather than inside it. Pinned here for the
    // reason every other fixture is: a shipped host has these bytes on disk already, and the
    // shape may gain a field but may never rename one.
    fixtureSerializer("sidecar-links.json", DesignLinksV1.serializer()),
    fixtureSerializer("sidecar-reference.json", DesignReferenceV1.serializer()),
    fixtureSerializer("sidecar-comment-board.json", DesignCommentBoardV1.serializer()),
    // The notification a host sends about one change to a board. Its `plain` format is parsed by
    // receivers outside this codebase, which is what makes it a contract rather than a detail.
    fixtureSerializer(
      "comment-webhook-event.json",
      DesignCommentWebhookEventV1.serializer(),
    ),
  )

/**
 * Every subclass discriminator the sealed hierarchy declares, read from the serializer.
 *
 * From the descriptor rather than `sealedSubclasses`, which needs `kotlin-reflect` on the test
 * classpath — and this asks the better question anyway: what a client sees is the serial name, not
 * the Kotlin class.
 */
@OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
private fun modifierSerialNames(): Set<String> =
  DesignModifierV1.serializer().descriptor.getElementDescriptor(1).elementNames.toSet()

private fun fixture(name: String): String = File(fixturesDir(), name).readText()

private fun sha256(value: String): String =
  MessageDigest.getInstance("SHA-256").digest(value.encodeToByteArray()).joinToString("") { byte ->
    "%02x".format(byte)
  }

private fun canonicalJson(element: JsonElement): String =
  when (element) {
    is JsonObject ->
      element.entries
        .sortedBy { it.key }
        .joinToString(separator = ",", prefix = "{", postfix = "}") { (key, value) ->
          "${JsonPrimitive(key)}:${canonicalJson(value)}"
        }
    is JsonArray ->
      element.joinToString(
        separator = ",",
        prefix = "[",
        postfix = "]",
        transform = ::canonicalJson,
      )
    is JsonPrimitive -> {
      val number = element.takeUnless { it.isString }?.doubleOrNull
      if (number != null && number % 1.0 == 0.0) number.toLong().toString() else element.toString()
    }
  }

@Suppress("UNCHECKED_CAST")
private fun <T : Any> fixtureSerializer(
  name: String,
  serializer: KSerializer<T>,
): Pair<String, KSerializer<Any>> = name to serializer as KSerializer<Any>

private fun fixturesDir(): File {
  var directory: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
  while (directory != null) {
    val candidate = File(directory, "docs/ui-builder/protocol-fixtures/v1")
    if (candidate.isDirectory) return candidate
    directory = directory.parentFile
  }
  error("could not locate UI builder v1 fixtures from ${System.getProperty("user.dir")}")
}

private fun wffEnvironment() =
  DesignEnvironmentV1(
    widthDp = 192,
    heightDp = 192,
    density = 2.0,
    theme = ThemeV1.DARK,
    locale = "en",
    fontScale = 1.0,
    layoutDirection = LayoutDirectionV1.LTR,
  )

@Serializable
private data class LosslessProtocolFixtureV1(
  val document: DesignDocumentV1,
  val values: List<UiValueV1>,
  val assetSources: List<AssetSourceV1>,
  val submissions: List<DesignSubmissionV1>,
  val outcomes: List<CommandOutcomeV1>,
  val componentKinds: List<ComponentKindV1>,
  val propertyValueKinds: List<PropertyValueKindV1>,
  val dimensionUnits: List<DimensionUnitV1>,
  val jsonValueTypes: List<JsonValueTypeV1>,
  val wasmStatuses: List<WasmAdapterStatusV1>,
  val svgStatuses: List<SvgCapabilityStatusV1>,
  val svgFallbacks: List<SvgFallbackV1>,
  val themes: List<ThemeV1>,
  val layoutDirections: List<LayoutDirectionV1>,
  val windowPostures: List<WindowPostureV1>,
  val animationStates: List<AnimationStateV1>,
  val stateVariableTypes: List<StateVariableTypeV1>,
  val stateValueTypes: List<StateValueTypeV1>,
  val statePersistences: List<StatePersistenceV1>,
  val conflictCodes: List<ConflictCodeV1>,
  val rejectionCodes: List<RejectionCodeV1>,
)
