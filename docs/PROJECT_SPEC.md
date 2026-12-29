# Product specification and implementation status

## Product
Varanasi - The Guide: a free, offline-first Android companion for pilgrims and visitors to Varanasi/Kashi.

## Confirmed decisions
- Android first; Kotlin + Jetpack Compose.
- Offline-first with optional user-initiated online updates.
- All major Indian languages are planned; language packs must be reviewed before release.
- Comprehensive temple coverage, including smaller and lesser-known temples.
- Sources: official sources, historical references and clearly labelled community contributions.
- No ads, subscriptions, premium tier, mandatory login, paid APIs/SDKs/hosting or paid feature dependencies.
- No recurring or one-time spending by the user without explicit approval. Replace paid dependencies with free/offline alternatives or omit them.
- No instant public community sync promise without a sustainable, zero-cost moderated publishing path.

## National transportation module
- India-wide transport guide, separate from the Varanasi city map.
- Coverage: Indian Railways, state/intercity buses, domestic aviation, metro/urban rail and local transport.
- Offline: general travel guidance, terminology, station/airport/metro planning basics and safety advice.
- Online: link to official operator services for live status, current schedules, fares, availability and booking.
- No paid live-data API or recurring hosting. Do not present live information as cached/offline data.
- Operator directories and links require periodic source review; route, fare and timetable datasets are not yet included.

## Navigation
1. Home
2. Temples
3. Explore Map
4. My Journey
5. More (ghats, heritage, visitor essentials, community and about)

## Module requirements
- Temple directory: canonical name and variants, address, coordinates, deity/tradition, history, significance, accessibility, facilities, darshan/timing notes, official links, source, source type, checked date and review status.
- Ghats and riverfront: history, access, facilities, safety notes and aarti information with freshness labels.
- Heritage and knowledge: references for history/architecture; distinguish documented history, interpretation, religious belief and local tradition.
- Map: downloadable city/area packages, offline place search, attribution and local routing only when routing data is included.
- Journey planner: local favourites, user-created itinerary and visited checklist; no account required.
- Visitor guide: food, accommodation, transport, hospitals, toilets, drinking water and parking; time-sensitive details carry last-checked timestamps.
- Community: local drafts, contribution metadata, review workflow, correction and abuse-reporting process. Drafts are not published automatically.
- Languages: English and major Indian languages with review workflow for religious and historical terminology.

## Data quality and privacy
- Every factual record requires a source/source type, checked date, confidence and review status.
- Opening hours, prices, crowd conditions and schedules are volatile and must show a last-checked date.
- Never fabricate listings, coordinates, opening hours, official relationships or current arrangements.
- Community reports remain clearly labelled until independently reviewed.
- Personal favourites, itinerary and contribution drafts are stored locally by default.
- No mandatory account. No background location, contacts, SMS, microphone or broad storage permission.
- Ask for foreground location only when a user explicitly starts a nearby or navigation feature.

## Zero-cost map policy
- Prefer bundled or user-downloaded map packages with a licence permitting the intended use.
- MapLibre is a renderer, not a map-data provider. OpenStreetMap data requires attribution and ODbL compliance.
- Do not bulk-download from public OSM tile servers.
- Offline turn-by-turn/walking navigation requires local road graph/routing data, not merely a static map image.
- Live traffic, live weather and real-time availability may be omitted if a sustainable free source is unavailable.

## Implementation status (2026-12-28)
- [x] Compose app shell and five-section navigation.
- [x] Home entry points for temples, ghats, heritage, map, journey and visitor essentials.
- [x] Directory search and category filters with 10 initial temple records and 5 initial ghat records, each carrying source attribution and a checked date. See `docs/INITIAL_CONTENT_SOURCES.md`.
- [x] Place records can be saved locally or added to the local journey list.
- [x] Local-device persistence for language preference, saved-place list, itinerary list and community drafts.
- [x] Community contribution form with local-only/no-publishing disclosure.
- [x] Map screen explains that map tiles/routing are not yet bundled and states OSM attribution constraints.
- [x] Ghats, heritage, visitor essentials and privacy/data-principle information screens.
- [ ] Expand the initial sourced temple/ghat set into comprehensive coverage, including neighbourhood shrines and additional faith traditions; add sourced heritage/visitor-service records.
- [ ] Translate content and UI into the selected Indian languages; the current selector only stores a preference.
- [ ] Downloadable offline vector map package for the full Varanasi urban area; renderer, package format, size and licence still require validation.
- [ ] Verified place coordinates and map markers; no guessed pins.
- [ ] Offline pedestrian routing graph and route engine; separate from map rendering and not yet included.
- [x] India-wide transport guide screen with offline travel guidance and official online operator links; live schedules/fares/availability are not embedded.
- [ ] Select and integrate a compliant offline vector renderer/package format after compatibility and licence validation; do not add map claims until a real map package is bundled or downloaded and tested.
- [ ] Moderated public contribution distribution; no backend or public sync is enabled.
- [ ] Automated tests, Android Gradle build and device testing.

## Release gate
Do not describe the app as having a working offline map, navigation, verified directory, translated content or public community publishing until those components and source data are implemented and tested. Build and test the APK/AAB before any Play Store release.
