#!/usr/bin/env python3
"""Native isolation verifier for the combined Velora APK.

    python3 tools/verify_native.py app-full-release.apk [--report report.md] [--require-abi arm64-v8a ...]

Exit status 0 only when every hard check passes. Hard checks, per ABI found in the APK:

  1. no two zip entries share a path (the failure mergeNativeLibs reports)
  2. every .so's SONAME, when present, equals its file name
  3. every DT_NEEDED entry is another library in the same ABI folder or a known Android system library
  4. family separation: no OwnTV-family library needs a NuvioTV-family library and vice versa;
     libc++_shared.so is the one deliberately shared library
  5. no library closure contains both families' mpv/FFmpeg libraries
  6. mpv / FFmpeg / libc++ symbols a library needs are defined somewhere in its own DT_NEEDED closure
  7. JNI exports: OwnTV's bridge exports Java_dev_jdtech_mpv_MPVLib_*, NuvioTV's exports
     Java_is_xyz_mpv_MPV_*, libowntvffmpeg.so exports JNI_OnLoad, and no Java_ symbol is defined twice
  8. 64-bit OwnTV-family libraries are 16 KB page aligned (the OwnTV build contract)

Informational (reported, not failed): NuvioTV-family 16 KB alignment, exported-symbol overlap between
the families (harmless while the SONAMEs differ and the closures stay separate), libc++_shared.so
toolchain strings, and the required-JNI-symbol inventory.

It needs `readelf` (binutils or llvm-readelf) on PATH and nothing else.
"""
import argparse
import hashlib
import os
import re
import subprocess
import sys
import tempfile
import zipfile
from collections import defaultdict

SYSTEM_LIBS = {
    "libc.so", "libm.so", "libdl.so", "liblog.so", "libz.so", "libandroid.so", "libEGL.so",
    "libGLESv1_CM.so", "libGLESv2.so", "libGLESv3.so", "libOpenSLES.so", "libvulkan.so",
    "libmediandk.so", "libnativewindow.so", "libjnigraphics.so", "libaaudio.so", "libcamera2ndk.so",
    "libstdc++.so", "libandroid_runtime.so", "libbinder_ndk.so", "libsync.so",
}
# The only library both families may load: the C++ runtime. Anything else shared is a failure.
SHARED_EXCEPTION = {"libc++_shared.so"}
# Provided by Android's libc, not by libc++ (they match the __cxa_ prefix of libc++abi but are never in-APK).
BIONIC_LIBC = {"__cxa_atexit", "__cxa_finalize", "__cxa_thread_atexit_impl"}
ABIS_64 = {"arm64-v8a", "x86_64"}
PAGE = 16384
# Symbol prefixes that belong to the families' own libraries: they must resolve inside the APK.
FAMILY_SYMBOL = re.compile(r"^(mpv_|av_|avcodec_|avformat_|avfilter_|avio_|avutil_|sws_|swr_|ff_|_ZNSt|_ZSt|_ZNKSt|_ZTVN10__cxxabiv|_ZTISt|_ZTSSt|__cxa_|__gxx_|_Unwind_)")


def is_owntv(name):
    return name.startswith("libowntv_") or name.endswith("_owntv.so") or name == "libowntvffmpeg.so"


def family(name):
    if name in SHARED_EXCEPTION:
        return "shared"
    return "owntv" if is_owntv(name) else "nuvio"


def readelf(args, path):
    return subprocess.check_output(["readelf", "--wide", *args, path], text=True, stderr=subprocess.DEVNULL)


def elf_info(path):
    dyn = readelf(["-d"], path)
    needed = re.findall(r"\(NEEDED\)\s+Shared library: \[([^\]]+)\]", dyn)
    soname = re.findall(r"\(SONAME\)\s+Library soname: \[([^\]]+)\]", dyn)
    defined, undefined = set(), set()
    for line in readelf(["--dyn-syms"], path).splitlines():
        v = line.split()
        if len(v) < 8 or not v[0].rstrip(":").isdigit():
            continue
        bind, ndx, name = v[4], v[6], v[7].split("@")[0]
        if bind not in ("GLOBAL", "WEAK") or not name:
            continue
        if ndx == "UND":
            if bind == "GLOBAL":
                undefined.add(name)
        else:
            defined.add(name)
    aligns = [int(m, 16) for m in re.findall(r"^\s*LOAD\s+.*\s(0x[0-9a-f]+)\s*$", readelf(["-l"], path), re.M)]
    comment = ""
    try:
        comment = " | ".join(sorted(set(re.findall(r"\]\s+(.*(?:clang|Android).*)", readelf(["-p", ".comment"], path)))))[:300]
    except subprocess.CalledProcessError:
        pass
    return {"needed": needed, "soname": soname[0] if soname else None, "defined": defined,
            "undefined": undefined, "aligns": aligns, "comment": comment}


def closure(name, libs):
    seen, todo = set(), [name]
    while todo:
        n = todo.pop()
        if n in seen or n not in libs:
            continue
        seen.add(n)
        todo += libs[n]["needed"]
    return seen


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("apk")
    ap.add_argument("--report")
    ap.add_argument("--require-abi", action="append", default=[])
    args = ap.parse_args()

    lines, failures = [], []

    def say(msg=""):
        print(msg)
        lines.append(msg)

    def fail(msg):
        failures.append(msg)
        say(f"  FAIL {msg}")

    with zipfile.ZipFile(args.apk) as z:
        names = [i.filename for i in z.infolist() if i.filename.startswith("lib/") and i.filename.endswith(".so")]
        dup = {n for n in names if names.count(n) > 1}
        for n in sorted(dup):
            fail(f"duplicate zip entry {n}")
        tmp = tempfile.mkdtemp()
        by_abi = defaultdict(dict)
        for n in sorted(set(names)):
            _, abi, fname = n.split("/", 2)
            path = os.path.join(tmp, abi + "__" + fname)
            with open(path, "wb") as f:
                f.write(z.read(n))
            by_abi[abi][fname] = path

    say(f"# Velora native verification: {os.path.basename(args.apk)}")
    for abi in args.require_abi:
        if abi not in by_abi:
            fail(f"required ABI {abi} has no native libraries in the APK")

    for abi in sorted(by_abi):
        say(f"\n## {abi}")
        libs = {}
        for fname, path in by_abi[abi].items():
            libs[fname] = elf_info(path)
            libs[fname]["path"] = path
        counts = defaultdict(int)
        for f in libs:
            counts[family(f)] += 1
        say(f"{len(libs)} libraries: {counts['owntv']} OwnTV family, {counts['nuvio']} NuvioTV family, {counts['shared']} shared")

        defined_by = defaultdict(set)  # library -> defined symbols
        jni_defs = defaultdict(list)
        for f, info in libs.items():
            defined_by[f] = info["defined"]
            for s in info["defined"]:
                if s.startswith("Java_"):
                    jni_defs[s].append(f)

        for f, info in sorted(libs.items()):
            if info["soname"] and info["soname"] != f:
                fail(f"{abi}/{f}: SONAME {info['soname']} differs from the file name")
            for dep in info["needed"]:
                if dep in libs:
                    fa, fb = family(f), family(dep)
                    if "shared" not in (fa, fb) and fa != fb:
                        fail(f"{abi}/{f} ({fa}) needs {dep} ({fb}): cross-family dependency")
                elif dep not in SYSTEM_LIBS:
                    fail(f"{abi}/{f}: DT_NEEDED {dep} is neither packaged nor a known system library")

        for f in sorted(libs):
            members = closure(f, libs)
            fams = {family(m) for m in members} - {"shared"}
            if len(fams) > 1:
                fail(f"{abi}/{f}: dependency closure mixes families {sorted(fams)}: {sorted(members)}")

            scope = set()
            for m in members:
                scope |= defined_by[m]
            missing = sorted(s for s in libs[f]["undefined"] if FAMILY_SYMBOL.match(s) and s not in scope and s not in BIONIC_LIBC)
            if missing:
                fail(f"{abi}/{f}: {len(missing)} mpv/FFmpeg/libc++ symbols unresolved in its own closure, e.g. {missing[:5]}")

        for s, owners in jni_defs.items():
            if len(owners) > 1:
                fail(f"{abi}: JNI symbol {s} defined in several libraries {owners}")

        def jni_count(lib, prefix):
            return sum(1 for s in libs[lib]["defined"] if s.startswith(prefix)) if lib in libs else -1

        has_owntv = counts["owntv"] > 0
        if not has_owntv and abi not in args.require_abi:
            say(f"  WARN {abi}: no OwnTV engine in this ABI (OwnTV_libmpv ships armeabi-v7a, arm64-v8a, x86_64 only)")
        for lib, prefix in (("libowntv_player.so", "Java_dev_jdtech_mpv_MPVLib_"), ("libplayer.so", "Java_is_xyz_mpv_MPV_")):
            if lib == "libowntv_player.so" and not has_owntv and abi not in args.require_abi:
                continue
            n = jni_count(lib, prefix)
            if n < 1:
                fail(f"{abi}/{lib}: exports no {prefix}* JNI symbols ({'missing' if n < 0 else 'none found'})")
            else:
                say(f"{lib}: {n} {prefix}* JNI exports")
        if "libowntvffmpeg.so" in libs and "JNI_OnLoad" not in libs["libowntvffmpeg.so"]["defined"]:
            fail(f"{abi}/libowntvffmpeg.so: JNI_OnLoad not exported")
        elif "libowntvffmpeg.so" not in libs and (has_owntv or abi in args.require_abi):
            fail(f"{abi}: libowntvffmpeg.so missing (Media3 FFmpeg audio decoder for OwnTV)")

        for f, info in sorted(libs.items()):
            if abi in ABIS_64 and info["aligns"] and min(info["aligns"]) < PAGE:
                msg = f"{abi}/{f}: PT_LOAD alignment {min(info['aligns']):#x} is below 16 KB"
                if family(f) == "owntv":
                    fail(msg)
                else:
                    say(f"  WARN {msg} (upstream NuvioTV library, not rebuilt here)")

        a = set().union(*(libs[f]["defined"] for f in libs if family(f) == "owntv")) if counts["owntv"] else set()
        b = set().union(*(libs[f]["defined"] for f in libs if family(f) == "nuvio")) if counts["nuvio"] else set()
        say(f"exported-symbol overlap OwnTV/NuvioTV: {len(a & b)} (isolated by SONAME and separate closures)")
        if "libc++_shared.so" in libs:
            p = libs["libc++_shared.so"]["path"]
            say(f"libc++_shared.so sha256 {hashlib.sha256(open(p, 'rb').read()).hexdigest()[:16]} {libs['libc++_shared.so']['comment']}")

    say("\n## Result")
    say("PASS" if not failures else f"FAIL: {len(failures)} problem(s)")
    if args.report:
        with open(args.report, "w") as f:
            f.write("\n".join(lines) + "\n")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
