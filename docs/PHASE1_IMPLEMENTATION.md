# Phase 1 implementation notes

The app now has a real offline map-data pipeline and a local walking-route preview. It is still an early city-guide product, not a complete or physically validated navigation system.

## Included
- Five-section navigation: Home, Temples, Explore, Journey and More.
- Search input and directory category filters.
- SharedPreferences local storage for language preference, saved-place list, itinerary list and community drafts.
- Community form saves drafts on-device only; it does not upload them.
- Ghats, heritage, visitor essentials and privacy/data-principle screens.
- Mapsforge Android vector renderer with a generated Varanasi .map package.
- Offline OSM place records with search and map marker overlays (up to 250 markers drawn at a time).
- Local A* walking-route preview over a compact binary pedestrian graph, including directed foot-only one-way segments.
- India-wide transport guide with offline planning/safety guidance, operator links for rail, buses, domestic aviation, metro/RRTS and local transport, plus local-only saved travel notes.

## Map and routing data pipeline
- Controlled GitHub Actions workflow downloads the Movisda N25E082 one-degree OSM PBF tile; Geofabrik Northern Zone is configured as a fallback.
- The workflow clips the Varanasi urban coverage envelope, creates a Mapsforge .map file, a named-place JSON file and a compressed binary walking graph, then publishes them as GitHub release assets.
- The binary graph uses a compact versioned format and directed edges. The Android route engine loads it into compact adjacency arrays to reduce memory use.
- OSM data attribution: © OpenStreetMap contributors, ODbL 1.0. Movisda/Geofabrik extracts are source data, not a guarantee of completeness or correctness.
- Coverage envelope is based on a published Varanasi boundary sample derived from Who's On First / Mesoshapes (CC BY). It is a practical coverage envelope, not a legal municipal boundary.
- The walking route is a route preview, not turn-by-turn guidance. It does not yet account for every local closure, accessibility need, crossing condition or temporary restriction.
- Physical-device validation is still required: import/download, pan/zoom, offline restart, place search, marker positioning, route calculation, memory use and battery behavior.

## Not yet included
- Full verified temple/ghat catalogue, custom curated place-coordinate cross-checking and all lesser-known shrines.
- Turn-by-turn route instructions, route alternatives, wheelchair/accessibility profiles or live closures.
- Live transport data, backend, account system or public community sync.
- Full translations of place content and all secondary screens.

## Next engineering gates
1. Test the released map, place and graph assets on physical Android devices with internet disabled after download.
2. Review OSM POI names/positions and reconcile important temples/ghats with trusted sources; never label an OSM point as officially verified without review.
3. Test route output against real pedestrian journeys; add route instructions and accessibility handling only after validation.
4. Expand the source-reviewed place and visitor-service catalogue.
5. Expand the national transport directory with state-by-state source review; current live status/fare/availability remains external.
6. Add professionally reviewed language resources in small offline packs.
7. Add export/import backup for local user data and tests for persistence.
8. Run Gradle assembleDebug, lint and device accessibility/navigation checks before release.
