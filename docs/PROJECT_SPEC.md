# Product specification

## Product
Varanasi - The Guide. A free, offline-first Android companion for pilgrims and visitors to Varanasi/Kashi.

## Confirmed decisions
- Android first.
- Offline + optional online updates.
- All major Indian languages, delivered in manageable language packs.
- Comprehensive coverage including small and lesser-known temples.
- Sources: official sources, historical references and community contributions.
- No advertisements, subscriptions, paid APIs, paid SDKs, paid hosting or features requiring payment.
- No mandatory login.
- Community content must be moderated and clearly labelled; official facts and user reports must never be conflated.

## Navigation
1. Home
2. Temples
3. Explore Map
4. My Journey
5. Community & More

## Main modules
- Temple directory: name variants, address, coordinates, deity/tradition, history, significance, accessibility, facilities, darshan/timing notes, official links, sources, verification date.
- Ghats and riverfront: history, access, facilities, safety notes, aarti information with freshness labels.
- Heritage and knowledge: history, architecture, traditions; distinguish documented history from religious belief and local tradition.
- Map: downloadable city/area packages, offline place search, map attribution, walking routes only when routing data supports them.
- Journey planner: user-created itineraries, favourites, visited checklist, local-only data.
- Visitor guide: food, accommodation, transport, hospitals, toilets, drinking water and parking; time-sensitive entries carry last-verified timestamps.
- Community: local draft queue, contribution metadata, review workflow, corrections and abuse reporting. Public publishing requires a no-cost, sustainable distribution channel; no instant-sync promise without a backend.
- Languages: Hindi, English and other major Indian languages, with review workflow for religious/historical terminology.

## Data principles
- Every factual record has a source, source type, date checked and confidence/review status.
- Opening hours, prices, crowd conditions and schedules are volatile and must show a last-checked date.
- Never fabricate temple listings, coordinates, opening hours or official relationships.
- User-submitted claims remain labelled as community reports until verified.
- Store personal favourites and itineraries locally by default.

## Permissions
Phase 1: INTERNET and ACCESS_NETWORK_STATE only.
Later, request foreground coarse/fine location only after a user starts nearby search or navigation. Request notifications only if a user enables alerts. No background location, contacts, SMS, microphone or broad storage access.

## Zero-cost guardrails
- Prefer offline bundled data and user-initiated updates.
- Do not depend on free-tier quotas for core app operation.
- No use of public OSM tile servers for bulk/offline downloads; comply with OSM attribution and tile usage policies.
- If a free service changes terms or imposes payment, disable or replace the optional feature rather than incur charges.