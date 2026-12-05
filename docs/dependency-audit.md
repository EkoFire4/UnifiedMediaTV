# Dependency audit

NuvioTV dev: AGP 8.13.2, Kotlin 2.3.0, Media3 1.8.0, Compose BOM 2026.05.01, KSP 2.3.0.
OwnTV main and OwnTV_Core: AGP 9.4.0, Kotlin 2.4.20, Media3 1.11.1, Compose BOM 2026.08.00, KSP 2.3.11.

Sources: https://github.com/NuvioMedia/NuvioTV/blob/dev/gradle/libs.versions.toml and https://github.com/ahXN00/OwnTV/blob/main/gradle/libs.versions.toml.

Decision: validate standalone Nuvio baseline first. Evaluate OwnTV_Core data and player-core separately; avoid duplicate native libraries and incompatible Media3 versions. Preserve licences and attribution. Before device distribution use a unique application ID and disable upstream update/auth integrations until independently configured. Test ARM32 and ARM64. No compilation or runtime verification yet.
