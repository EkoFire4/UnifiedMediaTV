# Velora native playback architecture

## Problem
NuvioTV (`io.github.abdallahmehiz:mpv-android-lib:0.2.2`, Java `is.xyz.mpv.MPV`) and OwnTV Core
(`tv.own.owntv:libmpv:2026.12.0`, Java `dev.jdtech.mpv.MPVLib`) both ship `libmpv.so`, `libplayer.so`,
`libavcodec/avformat/avutil/avfilter/swresample/swscale.so` and `libc++_shared.so`. The two `libmpv.so`
files export different symbol sets (Nuvio about 10,000, OwnTV 54), so choosing one with `pickFirst`
would break the other engine.

## Chosen architecture: one APK, two isolated native families
Both engines stay as they are. OwnTV's native family is rebuilt from its own source with unique names:

| Stock name | Velora name |
|---|---|
| libmpv.so | libowntv_mpv.so |
| libplayer.so | libowntv_player.so |
| libavcodec.so (and avformat, avutil, avfilter, swresample, swscale) | libavcodec_owntv.so (and so on) |
| libowntvffmpeg.so | unchanged, already unique |

Android resolves libraries by SONAME, so unique SONAMEs mean the two families can never load each
other's code, and DT_NEEDED entries of each family only point inside that family.
JNI symbols (`Java_dev_jdtech_mpv_MPVLib_*` vs `Java_is_xyz_mpv_MPV_*`) were already distinct.
`libc++_shared.so` is the one deliberately shared library (Nuvio already de-duplicates it); the verifier
checks that every C++ symbol each library needs resolves in its closure.

## How it is built
`.github/workflows/combined.yml`, job `owntv-native`: clones `ahXN00/OwnTV_libmpv` at the pinned commit
`6b1c82d00e6d1f7a1c7bee6959020ba5b4029380`, applies `native/owntv-libmpv-velora.patch` (changes to
ffmpeg.sh `--build-suffix=_owntv`, mpv meson target name, CMake, `MPVLib.kt` loader, AAR contract
checker), runs OwnTV's own build and contract check, and publishes the AAR to a local Maven staging
repo with the upstream coordinates. Job `core` then resolves `tv.own.owntv:libmpv` only from that
staging repo and runs `tools/verify_native.py` against the final APK before it is uploaded.

## Verification gates (tools/verify_native.py)
No duplicate paths; SONAME equals file name; every DT_NEEDED is packaged or a system library; no
cross-family dependency; no closure mixes families; mpv/FFmpeg/libc++ symbols resolve inside the
closure; both JNI bridges export their expected symbols; `JNI_OnLoad` in `libowntvffmpeg.so`; OwnTV
64-bit libraries 16 KB aligned. NuvioTV library alignment is reported as a warning only (not rebuilt here).

## What is NOT verified by CI
Real playback. Nuvio movie and series playback, OwnTV live IPTV, HLS, Media3 fallback, repeated engine
switching and Firestick install must be tested on a device before any APK is distributed.
ARM32 is built and statically verified only. Media3 resolves to the newer 1.11.1 for both apps
(Nuvio pins 1.8.0), which is a runtime risk to check on device.

## Maintenance: updating an upstream engine
1. OwnTV_libmpv bump: change the pinned commit in `combined.yml`; if `git apply --check` fails, rebase
   `native/owntv-libmpv-velora.patch` (its five changes are small and listed above).
   Re-check that `OwnTV_Core`'s `libmpv` version matches the AAR version published by the job.
2. OwnTV_Core bump: update the pinned revision and `tv.own.owntv:*:<version>`; confirm
   `FfmpegLibrary` still loads only `owntvffmpeg`.
3. NuvioTV bump: re-run the audit steps; new Nuvio native names must not end in `_owntv` or start with
   `libowntv_`. The verifier classifies family by those names.
4. Any new native library on either side must pass `verify_native.py` before merge.

## Licensing
mpv and the bundled FFmpeg (`--enable-gpl --enable-version3`) make the OwnTV native binaries GPLv3.
Corresponding source: OwnTV_libmpv at the pinned commit plus `native/owntv-libmpv-velora.patch`
(this repository). Keep upstream licence files and attribution for NuvioTV, OwnTV Core, OwnTV_libmpv,
mpv and FFmpeg with any distributed APK, and provide this source on request or alongside the APK.
