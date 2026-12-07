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

## Order of work
A (in progress) -> B -> C -> D -> F -> E (after owner decisions) -> G.
