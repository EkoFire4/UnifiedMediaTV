# Velora feature status (honest audit, 7 Dec 2026)

Basis: file sizes on `integration/velora` (most feature files are 20 to 110 lines, i.e. scaffolds, not finished
features) plus this branch. Nothing below is device-verified. "Scaffold" means a small file exists that has not
been shown to work end to end.

| Package | State | What exists | Missing |
|---|---|---|---|
| A IPTV | In progress (this branch) | Native isolation (done, CI-verified); pure logic with tests; OwnTV Koin runtime; source form and channel list (first compile pending) | Groups, favourites, recents UI; playback through LiveTuneController; XMLTV now/next UI; catch-up; headers/DRM; reconnection and buffer settings; engine switching UI |
| B Player and Multiview | Scaffold | IptvInfoBar, Multiview* (state, capacity, admission, picker, host, playback, screen) | Real decoder-capacity and provider connection-limit enforcement, PiP, audio selection, release and leak testing; overlay entry point (not sidebar) |
| C Sports | Scaffold | Providers (ESPN, ApiSports, FootballData, OpenF1, OpenLigaDb, TheSportsDb, CricketData), EventMatcher, dashboard, details | Matching against the user's real channels and EPG, crests/artwork, regional filter, countdowns, outage handling, Fight Night / Major Events |
| D Entertainment | Scaffold | CatalogueClassifier, EntertainmentCatalogueView, home spotlight | Single rotating hero, trailers and settings, notification verification, regression testing of Nuvio features |
| E Portal | Scaffold | portal/web/index.html (22 lines), config schema, avatars | Backend, accounts, email verification, QR pairing, sync, device revocation, access policies. Needs owner decisions: host, domain, database |
| F Interface | Scaffold | VeloraSplash, VeloraMotion, VeloraSidebar, avatar picker | Branding removal (keeping legal attribution), icon/banner, theme, settings restyle, focus audit |
| G Release | Not started | Native verifier, combined CI | Signing, updater, permanent URL, Downloader code, channels, release notes |

## Cannot be done by me
- Verification on Firestick/Android TV hardware (all 21 checklist items need a device).
- Production signing keys (I will not request or generate them), hosting/domain/database accounts, the permanent
  download URL and Downloader short code.
- Authorised IPTV test streams and DRM licences.

## Order of work (agreed priorities, see docs/master-feature-spec.md, 31 sections)
1. Stable Nuvio + OwnTV integration: done (native isolation, CI-verified, not device-tested).
2. Functional Live TV, IPTV configuration, guide and playback: IN PROGRESS (Package A, spec sections 6 to 9).
3. Channel overlay and sports-to-channel playback (Package B overlay, Package C matching; sections 9, 11).
4. Installable core APK and Firestick acceptance testing: needs the owner's device.
5. Consolidate cinematic interface and entertainment (D, F; sections 1 to 5, 18 to 21, 26).
6. Remote configuration, QR pairing, profiles (E; sections 22 to 25). Needs owner decisions.
7. Multiview, trailers, remaining enhancements (sections 10, 21).
8. Final regression testing and production release (G; sections 30, 31).

Per the spec's own scope note, some inherited capabilities are unconfirmed against current source; no new features
or branding changes are authorised by it.
