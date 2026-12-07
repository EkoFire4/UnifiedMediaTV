# **VELORA — Complete Premium APK Feature Specification**

**Project:** EkoFire4/UnifiedMediaTV\
**Consumer brand:** Velora\
**Platform:** Amazon Firestick, Fire TV and Android TV\
**Foundation:** Actual NuvioTV + OwnTV source integration

The agreed vision is for Velora to become a premium, standalone, all-in-one entertainment, sports and IPTV application, rather than simply a modified Nuvio APK with additional IPTV functionality.

Below is the consolidated master feature list, including features agreed during earlier development discussions. It is the intended product specification, not a declaration that every feature has been completed.

## **1. Premium Velora branding**

- Permanent Velora consumer name.
- Original geometric Velora logo.
- Premium violet and midnight colour scheme.
- Consistent visual identity throughout the application.
- Custom application icon.
- Firestick launcher icon.
- Android TV launcher banner.
- Animated splash screen.
- Animated logo reveal.
- Modern typography.
- Removal of legacy consumer-facing application branding.
- Consistent branding across settings, profiles and authentication.
- Retention of UnifiedMediaTV repository and package identity.
- Preservation of upstream GPL licensing and attribution.

## **2. Premium cinematic interface**

- Modern streaming-platform-inspired design.
- Cinematic backgrounds.
- Large landscape artwork.
- High-resolution movie and series posters.
- Rounded content cards.
- Subtle gradients.
- Premium dark interface.
- Smooth navigation transitions.
- Animated focus indicators.
- Card enlargement when selected.
- Intelligent long-title truncation.
- Consistent spacing and typography.
- Customisable card sizes.
- Configurable poster layouts.
- Responsive television layouts.
- Remote-control-first navigation.
- Visually consistent Sports, Movies, Series and Live TV pages.

## **3. Intelligent homepage**

- Sports-first homepage.
- Large featured match cards.
- Cinematic featured-content carousel.
- Live sports prioritisation.
- Upcoming sporting events.
- Major sporting events.
- Fight Night spotlight.
- Stadium backgrounds.
- Team crests and competition artwork.
- Live television recommendations using actual configured channels.
- Movie and series recommendations.
- Continue Watching.
- Personalised content based on the active profile.
- Automatic featured-content trailers.
- Expandable content browsing.
- Configurable homepage appearance.
- Functional navigation from homepage cards directly to relevant content.

## **4. Premium animated sidebar**

- Collapsible sidebar.
- Animated expansion and contraction.
- Modern navigation icons.
- Velora branding.
- Profile avatar integration.
- Clear active-page highlighting.
- Smooth D-pad focus transitions.
- Compact icon-only mode.
- Expanded navigation mode.
- Sports-first navigation hierarchy.
- Direct access to Home, Sports, Live TV, Movies, Series, Search and Settings.
- Access to competition hubs and sports networks without unnecessarily overcrowding the sidebar.

## **5. Premium animation system**

All the previously agreed animations include:

- Animated application startup.
- Animated logo reveal.
- Cinematic homepage transitions.
- Sidebar expansion animations.
- Sports-card enlargement.
- Smooth card-to-card focus transitions.
- Pulsating LIVE indicators.
- Animated loading indicators.
- Automatic trailer transitions.
- Lightweight animations optimised for Firestick.
- Approximately two-second startup target.
- Global animation toggle.
- Reduced-motion support.
- Independent automatic trailer toggle.
- No unnecessary animations during active video playback.

## **6. Actual NuvioTV and OwnTV integration**

This is one of the most important foundations of Velora.

- Actual NuvioTV source integration.
- Actual OwnTV source integration.
- Native entertainment playback engine.
- Native IPTV playback engine.
- Independent native player libraries.
- Verified native dependency isolation.
- Compatible native library packaging.
- Pinned upstream dependencies.
- Preservation of existing Nuvio functionality.
- Preservation of OwnTV functionality required for IPTV.
- Shared Velora navigation and interface.
- Actual OwnTV channel database integration.
- Actual OwnTV source configuration APIs.
- Actual OwnTV programme guide APIs.
- Actual OwnTV playback APIs.
- No dependency on placeholder IPTV interfaces.
- No requirement to install a separate IPTV addon for native Live TV.
- One unified installable APK.

## **7. Premium native IPTV engine**

- M3U playlist support.
- M3U URL configuration.
- Xtream Codes support.
- Stalker Portal support.
- Multiple IPTV playlists.
- Multiple IPTV providers.
- Playlist priority management.
- Support for Original IPTV and Merged IPTV sources.
- Automatic channel organisation.
- Channel groups and categories.
- Channel logos.
- Channel search.
- Favourite channels.
- Live television playback.
- HLS playback.
- HD, Full HD and supported 4K/UHD streams.
- Fast channel switching.
- Low-buffering playback target.
- Playback recovery.
- Alternative stream selection.
- Stream reliability ranking.
- Configurable IPTV playback settings.
- Playlist refresh.
- Catch-up television where supported by the provider.
- Timeshift where supported by the provider and engine.
- Remote IPTV source configuration.
- Secure storage of IPTV credentials.
- IPTV configuration backup and restoration.

## **8. Advanced electronic programme guide (EPG)**

- Native electronic programme guide.
- XMLTV EPG support.
- External EPG URL configuration.
- Programme schedules.
- Now and Next information.
- Current programme progress.
- Upcoming programme information.
- Channel-to-EPG matching.
- Intelligent channel identity resolution.
- Regional channel matching.
- Channel name normalisation.
- Automatic EPG refresh.
- Remote EPG configuration.
- Sports programme identification.
- Live sporting event identification.
- EPG-based sports discovery.
- Programme information integrated into Live TV.
- Programme information integrated into the channel overlay.
- Matching across multiple authorised IPTV sources.
- Improved handling of ambiguous and unmatched channels.
- Plug-and-play EPG configuration where possible.

## **9. Premium Live TV experience**

- Dedicated Live TV page.
- Real channels populated from the OwnTV database.
- Channel categories.
- Channel logos and artwork.
- Favourite channel browsing.
- Programme guide navigation.
- Direct channel playback.
- Live programme information.
- Remote-control-friendly channel selection.
- Integrated channel information overlay.
- Now and Next programme overlay.
- Channel switching without unnecessarily leaving playback.
- Functional navigation between channel lists, guide and player.
- Playback recovery when a stream fails.
- Reliable return from playback to the previous screen.

## **10. Premium Multiview**

- Multiple live channels displayed simultaneously.
- Simultaneous sporting event viewing.
- Multiview integrated into the native IPTV experience.
- Selection of real configured IPTV channels.
- Remote-control-friendly Multiview navigation.
- Performance-conscious implementation for supported devices.

Multiview must not compromise ordinary single-channel playback or Firestick stability.

## **11. Intelligent sports engine**

- Dedicated sports discovery engine.
- Live sporting events.
- Upcoming sporting events.
- Sports fixture information.
- Competition information.
- Team information.
- ESPN sports metadata integration.
- OpenF1 integration.
- Automatic sports event discovery.
- Event-to-channel matching.
- Intelligent sports channel recommendations.
- EPG-assisted sports matching.
- Matching across configured IPTV playlists.
- Regional sports broadcaster identification.
- Alternative broadcasting sources.
- Stream reliability ranking.
- Prioritisation of currently live events.
- Dedicated event and PPV channel discovery.
- Intelligent matching of authorised IPTV channels.
- Direct playback from sporting event cards.
- Automatic sports artwork discovery.

## **12. Tivra-inspired premium sports dashboard**

- Large featured sporting event cards.
- Event-first presentation.
- Cinematic stadium backgrounds.
- Official team crests where available.
- Competition logos.
- Match artwork.
- Live event indicators.
- Upcoming match cards.
- Featured match carousel.
- Intelligent sports recommendations.
- Dedicated football discovery.
- Competition-based browsing.
- Regional sports discovery.
- International sports discovery.
- Live event-to-channel playback.
- Alternative channel selection.
- Premium sports presentation without relying solely on conventional IPTV channel lists.

## **13. Competition hubs**

- Dedicated competition pages.
- Premier League hub.
- Competition-specific artwork.
- League branding.
- Team crests.
- Fixtures.
- Live matches.
- Upcoming matches.
- Relevant broadcasting channels.
- Competition-specific channel recommendations.
- Direct access to matched live streams.
- Intelligent organisation of sporting events by competition.

## **14. League and sports networks**

- Dedicated League Networks experience.
- UK and Ireland sports networks.
- European sports networks.
- International sports networks.
- Sky Sports channel discovery.
- TNT Sports channel discovery.
- Competition-specific networks.
- Regional broadcaster organisation.
- Alternative sports channels.
- Intelligent network-to-event matching.
- Reliable navigation without intermittent crashes.

## **15. Fight Night and Major Events**

- Dedicated Fight Night section.
- UFC event discovery.
- Boxing event discovery.
- Major sporting event spotlight.
- PPV event discovery.
- Dedicated event-channel identification.
- Upcoming fight cards.
- Event artwork.
- Live event indicators.
- Alternative authorised broadcasting sources.
- Direct event playback through matched channels.

## **16. Formula 1 experience**

- OpenF1 metadata integration.
- Formula 1 event discovery.
- Race-related sports information.
- Formula 1 event presentation.
- Integration with the wider sports dashboard.
- Relevant channel matching and playback through configured IPTV sources.

## **17. My Sports and personalisation**

- Personalised sports discovery.
- Dedicated My Sports experience.
- Relevant sporting events based on user interests.
- Personalised competition discovery.
- Sports recommendations.
- Access to live and upcoming events.
- Integration with the sports homepage.
- Functional content population rather than an empty page.
- Stable navigation without crashes.

## **18. Premium Movies experience**

- Dedicated Movies page.
- Cinematic movie posters.
- Landscape featured movie cards.
- High-resolution movie backgrounds.
- Movie descriptions and metadata.
- Addon-powered movie catalogues.
- Intelligent movie classification.
- Movie discovery.
- Movie search.
- Continue Watching.
- Watch history.
- Personalised movie libraries.
- Automatic movie trailers.
- Direct movie playback.
- Alternative playback sources.
- Preservation of existing Nuvio movie functionality.

## **19. Premium Series experience**

- Dedicated Series page.
- Cinematic series artwork.
- Series discovery.
- Intelligent series classification.
- Addon-powered series catalogues.
- Season selection.
- Episode selection.
- Episode descriptions and artwork.
- Continue Watching.
- Episode playback progress.
- Automatic series trailers.
- Personalised series libraries.
- Direct episode playback.
- Preservation of existing Nuvio series functionality.

## **20. Intelligent catalogue organisation**

- Automatic separation of Movies and Series catalogues.
- Intelligent content-type detection.
- Mixed-content catalogues retained within Discover.
- Preservation of original addon catalogue IDs.
- Preservation of original content artwork.
- Preservation of original playback callbacks.
- Expandable catalogue browsing.
- Smart Catalogue addon compatibility.
- Intelligent Sports addon compatibility.
- Stremio-compatible addon support.
- Multiple addon support.
- Existing Nuvio addon compatibility.
- Intelligent content organisation without breaking existing addons.

## **21. Automatic cinematic trailers**

- Automatic movie trailers.
- Automatic series trailers.
- Featured homepage trailers.
- Trailer playback when browsing supported content.
- Smooth transitions between artwork and trailers.
- Independent trailer enable/disable setting.
- Performance-conscious trailer loading.
- No interference with active IPTV or entertainment playback.

## **22. Premium multi-profile system**

- Support for up to six individual profiles.
- Profile creation.
- Profile editing.
- Profile deletion.
- Profile selection.
- Individual profile names.
- Individual profile avatars.
- Profile PIN protection.
- Profile switching.
- Personalised viewing preferences.
- Individual viewing history.
- Individual Continue Watching experience.
- Individual content libraries.
- Profile-specific settings where supported.
- Cloud profile synchronisation.
- Remote profile management through the web portal.
- Integration with the Velora sidebar.

## **23. Animated profile avatars**

We agreed on a selectable animated avatar system, with an initial collection including:

# **🦁**

**Lion**

# **🐺**

**Wolf**

# **🦊**

**Fox**

# **🐉**

**Dragon**

# **🤖**

**Robot**

# **🦉**

**Owl**

# **🐼**

**Panda**

# **👨‍🚀**

**Astronaut**

Additional agreed avatar functionality:

- Selectable animated characters.
- Premium profile selection screen.
- Animated avatar presentation.
- Avatar customisation through the web portal.
- Avatar synchronisation across devices.
- Lightweight animations suitable for Firestick.
- Compatibility with reduced-motion settings.

The icons above represent the agreed characters, not the final Velora avatar artwork.

## **24. Velora remote configuration web portal**

A dedicated web portal allowing users to configure their APK from a phone, tablet or computer without entering lengthy information using a television remote.

- Velora-branded website.
- Secure account registration.
- Email confirmation.
- Account login.
- Account logout.
- Remote profile creation.
- Remote profile editing.
- Remote profile PIN management.
- Remote avatar selection.
- Remote addon installation.
- Remote addon manifest URL configuration.
- Bulk addon installation.
- Remote plugin configuration where supported.
- Remote M3U playlist configuration.
- Remote Xtream Codes configuration.
- Remote Stalker Portal configuration.
- Remote EPG URL configuration.
- Multiple IPTV source management.
- Remote playlist updates.
- Remote EPG updates.
- Remote animation preferences.
- Remote trailer preferences.
- Cloud configuration storage.
- Automatic synchronisation with the APK.
- Device confirmation when configuration changes are applied.
- Secure credential handling.
- Stable configuration forms that do not unexpectedly switch pages while entering information.

## **25. QR authentication and device pairing**

- QR code displayed on the television.
- Scan using a mobile phone.
- Secure mobile authentication.
- Device pairing codes.
- Account linking.
- Automatic device session approval.
- Secure session exchange.
- Expiring pairing sessions.
- Protection against pairing-code replay.
- Device authentication confirmation.
- Automatic configuration synchronisation after pairing.
- QR-based IPTV configuration.
- No requirement to manually enter long IPTV URLs on Firestick.
- Velora-specific authentication rather than unintended redirection to legacy IPTV login pages.

## **26. Premium Settings interface**

- Completely restyled Settings page.
- Modern settings categories.
- Premium settings icons.
- Consistent Velora branding.
- Account settings.
- Profile settings.
- Appearance settings.
- Homepage settings.
- Sidebar settings.
- Card size settings.
- Poster layout settings.
- Animation settings.
- Reduced-motion settings.
- Automatic trailer settings.
- IPTV source settings.
- EPG settings.
- Playback settings.
- Addon management.
- Plugin management where supported.
- Cloud synchronisation settings.
- Persistent user preferences.
- Remote configuration support.

## **27. Unified search**

- Search for movies.
- Search for series.
- Search for IPTV channels.
- Search for sporting events.
- Search across supported content catalogues.
- Search across configured IPTV sources.
- Remote-control-friendly search interface.
- Direct navigation from search results to content or playback.

## **28. Firestick and Android TV optimisation**

- Native television interface.
- Amazon Firestick compatibility.
- Android TV compatibility.
- D-pad navigation throughout the application.
- Remote-control-friendly buttons.
- Correct focus restoration.
- Smooth scrolling.
- Lightweight animations.
- Fast application startup target.
- Efficient artwork loading.
- Stable playback.
- Reduced buffering.
- Reliable channel switching.
- Memory-conscious operation.
- Stable navigation between application sections.
- Prevention of recurring League Networks crashes.
- Prevention of recurring My Sports crashes.
- Prevention of channel-selection crashes.
- Compatibility with supported ARM architectures.
- No Linux terminal requirement for the end user.

## **29. Security and configuration protection**

- Secure authentication.
- Protected user profiles.
- Secure profile PIN handling.
- Secure IPTV credential storage.
- User-specific cloud configuration.
- Protected device pairing.
- Session expiry.
- Session replay protection.
- No exposed credentials in GitHub.
- No hardcoded private IPTV credentials.
- No unauthorised IPTV source discovery.
- Sports playback restricted to appropriately configured sources.
- Preservation of user privacy.

## **30. Premium installation and update experience**

- One combined Velora APK.
- Verified installable Android release builds.
- Direct APK download link.
- Firestick Downloader-compatible installation.
- Stable Downloader code where hosting permits.
- Straightforward application updates.
- Preservation of existing configuration where compatible.
- Preservation of the last working APK.
- Verified APK package integrity.
- No debug artifacts presented as production releases.
- No unverified APK publication.
- Physical Firestick acceptance testing before declaring the application production-ready.

## **31. Development quality and long-term stability**

Although these are not visible interface features, they are essential to making Velora a reliable premium application.

- Actual functional source integration.
- No placeholder pages presented as completed features.
- Independent development branches.
- Controlled feature consolidation.
- Automated GitHub builds.
- Automated regression testing.
- Sports metadata tests.
- EPG matching tests.
- Native dependency verification.
- APK integrity verification.
- Playback compatibility testing.
- Preservation of existing working functionality.
- Pinned upstream dependencies.
- GPL source preservation.
- Upstream developer attribution.
- Evidence-based bug corrections.
- Protection of unrelated repositories.
- No bypassing failed tests to generate an APK.

# **The complete Velora ecosystem**

# **V E L O R A**

Unified premium entertainment

**Sports**

Live events and intelligent matching

**Live TV**

Native OwnTV engine and EPG

**Movies**

Nuvio entertainment engine

**Series**

Seasons, episodes and trailers

**Multiview**

Simultaneous live channels

**Profiles**

Six personalised profiles

**Web portal**

Remote cloud configuration

**QR pairing**

Secure device authentication

**Unified search**

Discover across content types

**Customisation**

Appearance and playback controls

**Actual NuvioTV + OwnTV source integration**

Independent native engines · Unified interface · Firestick optimisation

Conceptual representation of the agreed ecosystem, not a screenshot of the current APK or a new branding proposal.

# **Agreed development priorities**

The latest instruction freezes additional features, branding experiments and mockups. That does **not** cancel the previously agreed premium features. It changes the order in which they should be completed.

| Stage | Development priority                                                     |
| ----- | ------------------------------------------------------------------------ |
| 1     | Stable NuvioTV + OwnTV integration                                       |
| 2     | Functional Live TV, IPTV configuration, guide and playback               |
| 3     | Channel overlay and sports-to-channel playback                           |
| 4     | Installable core APK and Firestick acceptance testing                    |
| 5     | Consolidation of existing cinematic interface and entertainment features |
| 6     | Remote configuration, QR pairing and profiles                            |
| 7     | Multiview, automatic trailers and remaining premium enhancements         |
| 8     | Final regression testing and production release                          |

**Scope clarification:** This master list consolidates the recoverable Velora agreements and relevant features carried forward from our earlier NuvioSportsPlus and Sportiva discussions. Some individual inherited capabilities have not been independently confirmed against the current Velora source. The development sequence above is a consolidation of our priorities, rather than a newly approved roadmap.

No new features or branding changes are being authorised by this list, and no repository changes have been made in preparing it.

The ultimate objective remains a single premium APK combining the entertainment capabilities of NuvioTV, the native IPTV capabilities of OwnTV, the sports presentation of Tivra, and Velora's own cinematic interface, intelligent sports discovery and remote configuration ecosystem.