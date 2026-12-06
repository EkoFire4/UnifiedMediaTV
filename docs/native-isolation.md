# Native isolation acceptance gates

Evidence: combined workflow 47679601957, audit artifact 16001155502.
Nuvio libplayer.so exports Java_is_xyz_mpv_MPV_*; OwnTV libplayer.so exports Java_dev_jdtech_mpv_MPVLib_*.
Both depend on libmpv.so and libavcodec.so. Nuvio also directly needs libswscale.so.

Do not use pickFirst to resolve these collisions. Preserve original Nuvio family. Investigate rebuilding OwnTV native family with unique SONAMEs and matching Java loadLibrary names, or a separately packaged playback service with independent native namespace. Renaming only the JNI bridge is insufficient. Audit explicit dlopen calls, transitive DT_NEEDED entries, symbol interposition, Android page alignment and GPL corresponding source.

Acceptance: mandatory unit tests; no duplicate native paths; all required JNI exports and dependencies present for arm64-v8a and armeabi-v7a; x86_64 emulator smoke test; sequential and alternating Nuvio and OwnTV playback; Media3 fallback; actual Firestick playback. Do not publish a distribution APK before device validation.
