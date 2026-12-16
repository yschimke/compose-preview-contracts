package ee.schimke.composeai.agentgrants

/**
 * What a grant may do **beside** its scope rung — see
 * [docs/design/AGENT_ACCESS_GRANTS.md](../../../../../../../../docs/design/AGENT_ACCESS_GRANTS.md).
 *
 * [AgentGrantScope] is a ladder: each rung implies the ones below it, because each names a strictly
 * larger amount of this box's CPU and trust. A capability is the other shape — an **independent**
 * permission that does not sit anywhere on that ladder and must not be dragged along by it.
 *
 * [IMAGES] is the worked example, and the reason this type exists rather than a fourth rung.
 * Uploading a PNG is not "more" than opening a render daemon and not "less" than running a Kotlin
 * snippet; it is sideways from both. As a rung between `live` and `playground` it would have made
 * every playground grant an uploader and every uploader a daemon-starter, neither of which anyone
 * asked for. So scope answers *how much of this machine may the agent spend*, and a capability
 * answers *may it also do this specific thing* — and the two are chosen separately, by the same
 * human, on the same page.
 *
 * The set is therefore unordered and non-cumulative, which is also why the approval page draws
 * these as checkboxes where the scopes are radios: independent boxes describe independent
 * permissions honestly.
 */
public enum class AgentGrantCapability(
  /** The wire/CLI name — lowercase, stable, what `--capability` and the JSON carry. */
  public val wire: String,
  /** One line for the approval page: what the human is actually agreeing to. */
  public val humanDescription: String,
) {
  /**
   * Upload rendered images through the image lane (`POST /images`), so the returned URLs can be
   * embedded in a pull-request body.
   *
   * Only meaningful on a box that runs that lane at all (`--accept-images`); `serve` refuses to
   * offer this capability otherwise, rather than minting grants for a route that does not exist.
   *
   * Note what an upload actually publishes: the image is served from an unguessable but
   * **unauthenticated** URL, because GitHub's camo proxy fetches a PR body's images anonymously. So
   * this is a publication right on the operator's origin, which is why it is off unless the
   * operator opts in and a human ticks it.
   */
  IMAGES(
    "images",
    // No lifetime in this sentence: `--image-ttl` is an operator setting, so a hard-coded "for 7
    // days" would understate the exposure on any box configured for longer — on the one page whose
    // job is to state accurately what is being agreed to.
    "Upload rendered preview images, published at unlisted URLs on this server until they expire",
  ),

  /** Read catalogs, design listings, snapshots and deltas without persistent mutation rights. */
  UI_BUILDER_READ("ui-builder-read", "Read UI builder catalogs and persistent designs"),

  /** Create and mutate persistent designs, including their owner-controlled sharing policy. */
  UI_BUILDER_WRITE(
    "ui-builder-write",
    "Create and edit persistent UI builder designs and manage their sharing",
  ),

  /** Request revision-pinned Compose, SVG or PNG exports from persistent designs. */
  UI_BUILDER_EXPORT(
    "ui-builder-export",
    "Export revision-pinned UI builder designs as Compose, SVG or PNG",
  ),

  /**
   * Delete persistent designs the grant's principal owns, on that principal's behalf.
   *
   * Without it an agent acting for a human deletes only the designs it created itself under the
   * same grant. A delete moves the design to the trash, where its owner can restore it until the
   * trash retention runs out, but it still removes the design from every listing and closes every
   * stream on it, so it is a separate box rather than part of [UI_BUILDER_WRITE]. Sharing and
   * ownership transfer stay with the owner's own credential either way.
   */
  UI_BUILDER_DESTRUCTIVE(
    "ui-builder-destructive",
    "Delete UI builder designs you own (they stay restorable from the trash for a day)",
  ),

  /**
   * Publish the principal's watch faces to watches — including, for a design whose sharing policy
   * is public, to every watch.
   *
   * This reaches outside the builder: a published watch face lands on a device someone is wearing,
   * and a public one on devices nobody here owns. Neither [UI_BUILDER_WRITE] (editing a design) nor
   * [UI_BUILDER_DESTRUCTIVE] (removing one) says anything about that, so it is its own box and is
   * never implied by either.
   */
  UI_BUILDER_PUBLISH(
    "ui-builder-publish",
    "Publish this account's watch faces to watches, including to every watch for public designs",
  ),

  /**
   * Repair the principal's designs that the server cannot read: copy out a damaged design's stored
   * files and put them back, cutting a damaged journal back to its last whole record.
   *
   * Recovery, not editing. It only ever reaches a design the server has quarantined because its
   * stored files would not read, never one it serves, and only one the principal owns. What it can
   * cost is the edits recorded after the damage (a salvage drops them, and says how much), so it is
   * a box of its own rather than part of [UI_BUILDER_WRITE], which edits through the design
   * service's history and loses nothing, or [UI_BUILDER_DESTRUCTIVE], which removes a design whole.
   */
  UI_BUILDER_REPAIR(
    "ui-builder-repair",
    "Repair UI builder designs you own that the server cannot read, dropping edits the damage lost",
  ),

  /**
   * Repair or permanently delete **any** design the server cannot serve, whoever owns it: one whose
   * stored files would not read, or one whose document no longer opens (its catalog, say).
   *
   * The operator's recovery, handed to an agent, so the server honours it only on a grant a
   * configured UI-builder administrator approved; anybody else's approval of it does nothing. It
   * still never reaches a design the server serves, so it cannot read, edit or delete working
   * designs, however they are shared. It is apart from [UI_BUILDER_REPAIR], which repairs only the
   * principal's own designs, and from [UI_BUILDER_DESTRUCTIVE], which deletes only theirs and only
   * to the trash: a delete here is permanent, because a design nobody can open has nothing to
   * restore into.
   */
  UI_BUILDER_ADMIN_REPAIR(
    "ui-builder-admin-repair",
    "As a UI builder administrator, repair or permanently delete any design the server cannot open",
  );

  public companion object {
    /** Parse one wire name, case-insensitively; null when it names nothing. */
    public fun parse(value: String?): AgentGrantCapability? {
      val wanted = value?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return null
      return entries.firstOrNull { it.wire == wanted }
    }

    /**
     * Parse a comma/space-separated list, ignoring blanks.
     *
     * **Throws** on a name that means nothing, so a typo in `--agent-grant-capabilities` fails the
     * server's startup instead of silently withholding a capability the operator believes they
     * enabled — the same trade [AgentGrantScope.parseHighest] makes, for the same reason.
     */
    public fun parseAll(list: String?): Set<AgentGrantCapability> {
      val names =
        list
          ?.split(',', ' ')
          ?.map { it.trim() }
          ?.filter { it.isNotEmpty() }
          .orEmpty()
          .ifEmpty {
            return emptySet()
          }
      return names
        .map {
          parse(it)
            ?: throw IllegalArgumentException(
              "unknown agent-grant capability '$it' (known: ${entries.joinToString(", ") { c -> c.wire }})",
            )
        }
        .toSet()
    }

    /** Wire names, in declaration order — for JSON, the CLI and the audit line. */
    public fun wireNames(capabilities: Set<AgentGrantCapability>): List<String> =
      entries.filter { it in capabilities }.map { it.wire }
  }
}
