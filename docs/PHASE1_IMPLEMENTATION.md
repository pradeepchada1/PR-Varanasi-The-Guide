# Phase 1 implementation notes

The app is an interactive foundation, not yet a completed city-data product.

## Included
- Five-section navigation: Home, Temples, Explore, Journey and More.
- Search input and directory category filters.
- SharedPreferences local storage for language preference, saved-place list, itinerary list and community drafts.
- Community form saves drafts on-device only; it does not upload them.
- Ghats, heritage, visitor essentials and privacy/data-principle screens.
- Offline map status and OpenStreetMap attribution guidance.

## Added in the current implementation\n- India-wide transport guide entry under More: railways, state/intercity buses, domestic flights, metro/urban rail and local transport.\n- Practical guidance is static and available offline; official operator/government links open when internet is available.\n- This is a guide, not a live transport-data integration: current fares, running status, schedules, availability and booking are not displayed in-app.\n\n## Not yet included
- No temple or ghat records are marked verified until source metadata is supplied.
- Language selection stores a preference; it does not yet translate every screen.
- No map tiles, downloadable map archive, geocoder or offline routing graph are included; the map screen remains a status/roadmap screen, not a working map.
- No live data, backend, account system or public community sync is enabled.

## Next engineering gates
1. Create a reviewed, versioned place dataset with provenance fields and a repeatable validation script.
2. Add detail screens and connect save/itinerary actions to stable place IDs.
3. Package an OSM-derived offline region only after validating licence, attribution, update and storage requirements; add local routing data separately.
4. Add professionally reviewed language resources in small offline packs.
5. Add export/import backup for local user data and tests for persistence.
6. Run Gradle sync, assembleDebug, lint and device accessibility/navigation checks before release.
