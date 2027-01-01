# Phase 1 implementation notes

The app is an interactive foundation with a working offline-map rendering path, but it is not yet a complete city-data or navigation product.

## Included
- Five-section navigation: Home, Temples, Explore, Journey and More.
- Search input and directory category filters.
- SharedPreferences local storage for language preference, saved-place list, itinerary list and community drafts.
- Community form saves drafts on-device only; it does not upload them.
- Ghats, heritage, visitor essentials and privacy/data-principle screens.
- Mapsforge offline vector renderer integration. Users can import a compatible .map file or download the project's Varanasi map release asset when published.
- India-wide transport guide with offline planning/safety guidance and official operator links for rail, buses, domestic aviation, metro/RRTS and local transport.

## Map data pipeline
- A separate manual/controlled GitHub Actions workflow downloads the public Geofabrik Northern Zone OSM extract, clips a Varanasi urban coverage envelope and writes a Mapsforge .map file.
- The workflow publishes the map file and metadata as a GitHub release asset.
- OSM data attribution: © OpenStreetMap contributors, ODbL 1.0. Geofabrik public extracts are free to download; derived OSM databases retain ODbL obligations.
- Coverage envelope is based on a published Varanasi boundary sample derived from Who's On First / Mesoshapes (CC BY). It is a practical coverage envelope, not a legal municipal boundary.
- A map file being generated is not sufficient by itself: validate the release asset, open it in the app and test pan/zoom and offline behavior on a physical device.

## Not yet included
- Verified temple/ghat coordinate records and custom map markers.
- Offline geocoding/place search against a reviewed POI dataset.
- Offline pedestrian route graph, route engine, route drawing and turn instructions.
- Live transport data, backend, account system or public community sync.
- Full translations of place content and all secondary screens.

## Next engineering gates
1. Complete the map generation workflow and validate the release asset.
2. Add reviewed place coordinates and stable marker records; never infer pins from approximate addresses.
3. Select and integrate an offline pedestrian router only after proving Android compatibility, licence, graph size and route correctness.
4. Expand the source-reviewed place and visitor-service catalogue.
5. Add a downloadable, versioned national transport static dataset with state-by-state source register; keep live status external unless a sustainable official source exists.
6. Add professionally reviewed language resources in small offline packs.
7. Add export/import backup for local user data and tests for persistence.
8. Run Gradle sync, assembleDebug, lint and device accessibility/navigation checks before release.
