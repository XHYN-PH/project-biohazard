<p align="center">
  <img src="docs/icon_512.png" width="144" alt="Project Nemesis Icon" />
</p>

<h1 align="center">Project Nemesis</h1>

<p align="center">
  RE Engine (2019 · PC DX11 non-RT) native recompilation runtime for Android ARM64 — <strong>AOT-First</strong>.<br>
  Based on <a href="https://github.com/zwaetschge"><strong>zwaetschge</strong></a>'s original upstream project. Android fork by <a href="https://github.com/XHYN-PH">XHYN-PH</a>.
</p>

<p align="center">
  <a href="https://github.com/zwaetschge">Original Author (zwaetschge)</a> ·
  <a href="https://youtube.com/@xhyn_ph">YouTube</a> ·
  <a href="https://t.me/xhynports">Telegram</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

**Project Nemesis is an AOT-first Android fork** based on the original **RE Engine (2019)** Android ARM64 recompilation runtime created by **[zwaetschge](https://github.com/zwaetschge)** (currently tracking upstream **`v0.3.2`**). It runs the PC **DirectX 11 non-RT** build of the 2019 RE Engine title natively on 64-bit ARM64 Android devices using Cranelift x86-64 → ARM64 recompilation and DXVK-Native Vulkan — no Wine, no Box64, and no x86 emulator.

> **Upstream Credit:** Virtually all of the foundational engineering behind this runtime — the clean-room `re2jit-v4` Cranelift ARM64 JIT/AOT compiler, Win64 runtime, DXVK-Native mobile TBDR & render-pass optimizations, zero-syscall `_setjmp`/`_longjmp` EH runtime, `libadrenotools` Turnip loader, and Android launcher — is the original work of **[zwaetschge](https://github.com/zwaetschge)**. **Project Nemesis exists because of his work** and stays synced with his upstream releases.

**Why AOT-first?** Project Nemesis prioritizes **Self-Build ARM64 AOT** (precompiling ~99.999% of the user's PC executable with ARMv8.1+ LSE / FP16 / DotProd `--caps 7` for Snapdragon 8 Gen 1/2/3/Elite or portable `--caps 0` for all ARM64 devices, backed by automatic Lazy-JIT fallback and overlay cache compaction). Precompiling ahead of time eliminates in-game JIT compilation stalls during area transitions while keeping RAM and swap usage tight.

**You must provide your own legally owned PC copy of the RE Engine (2019) title** (DX11 non-RT branch). This repository contains **zero copyrighted game files** and zero lifted binaries. **Never share or redistribute AOT APKs compiled from your personal executable.**

---

## Original Upstream vs Project Nemesis (`XHYN-PH` fork)

Project Nemesis includes everything from **[zwaetschge](https://github.com/zwaetschge)'s upstream `v0.3.2`** (ARM64 AOT compiler, DXVK TBDR fullscreen `LOAD_OP_DONT_CARE`, selective deferred clears, RP-safe implicit flush, zero-syscall `_setjmp`, waiter-tracked `WakeByAddress`, 1080p option, Mesa cache, and SAF log export), plus the following fork additions and fixes:

| Area | Original Upstream (`v0.3.2`) | Project Nemesis (`XHYN-PH` fork) |
| --- | --- | --- |
| **Build Priority** | Dual-mode (Lazy JIT primary, optional AOT) | **ARM64 AOT-first** (`--caps 7` Snapdragon 8 Gen 1/2/3/Elite & portable `--caps 0`) with Lazy-JIT fallback |
| **AOT / Cache Memory** | Loads AOT bundle and full Lazy-JIT cache on top | Deduplicates & auto-compacts overlay Lazy-JIT cache against AOT (`-180+ MiB` RWX RAM / swap on upgrade, prevents stale JIT code from overwriting fresh AOT) |
| **Cutscenes & Progression** | Stubbed Media Foundation reader | Full `IMFSample` + `IMFMediaBuffer` 16-frame NV12 prebuffer shim (fixes post-prologue *"Now Loading"* hang) + one-shot `[mf]` lifecycle telemetry |
| **Frame Rate & Display** | `30 / 60 FPS` | Adds **`48 FPS`** (`60 → 48 → 30`) with exact-multiple panel refresh selection (`48 / 96 / 144 Hz`) and matching `48 Hz` DXGI/Win32 reporting, plus **Aspect Ratio** (`Full Screen / 16:9 / 16:10 / 4:3`) |
| **Launcher Tuning** | Preset, Resolution, FPS, Driver, Touch, Export Log | Adds **Interlaced (`Auto / On / Off`)**, **GPU Prof**, **CPU Cores**, **Shader Threads**, **Adreno Turbo**, **FPS HUD**, **Telemetry Log**, and AOT/overlay cache diagnostics |
| **CPU & HLE Fast Paths** | Core Win64 runtime & DXVK `NK_REG4`/`NK_REG8` | Zero-copy `SeCpu` HLE & COM fast paths (`memcpy`/`memmove`/`memset`/`memcmp`, `libm`, lock-free sync, `GetCurrentThreadId`, `QueryPerformanceCounter`, `ldiv`, `rand`, `ClearDepthStencilView`, `MinLOD`), direct ARM64 **`CNTVCT_EL0`** QPC counter, sentinel-first dispatch, and inline tiny copies |
| **Power & Backgrounding** | Render thread continues QPC spin while paused | Throttles QPC spin while backgrounded (`~83% → <1%` paused CPU) |
| **Audio & Compatibility** | 48 kHz XAudio2/WASAPI → SDL3 | `FlushSourceBuffers` `OnBufferEnd`/`OnStreamEnd` callbacks, `4× dev_frames` (~120 ms) audio cushion (`0` underruns), `InetPtonW` (`0` unimplemented imports), synchronous overlapped `ReadFile`/`WriteFile` event signaling |
| **Diagnostics & Logs** | DXVK CopyImage limiter + `[prof]` | DXVK `Logger::emitMsg` warning deduplication, accurate `[prof]` RIP attribution on zero-copy fast paths, and `[prof-wait]` hang dump |

---

## Building from Source (AOT-First)

### 1. Recommended: Self-Build ARM64 AOT APK (With Lazy-JIT Fallback)

Precompiles all `.pdata` functions of your legally owned RE Engine (2019) PC executable (`re2.exe`) into an ASLR-safe relocatable ARM64 AOT bundle (`re2jit-v4-aarch64-aot-c<caps>-t3-<sha16>.bin`) embedded inside your personal APK, with automatic `re2jit-v4` Lazy-JIT fallback for any unharvested functions.

```sh
# Recommended for modern Snapdragon 8 Gen 1 / 2 / 3 / Elite (ARMv8.1+ LSE / FP16 / DotProd):
./build.sh --aot "/path/to/RE-Engine-2019-PC-Folder" --caps 7

# Portable ARMv8-A AOT (runs on every ARM64 Android device):
./build.sh --aot "/path/to/RE-Engine-2019-PC-Folder"
```

You can pass the PC game folder, a ZIP archive, or `re2.exe` directly. Outputs a 16-KiB-aligned, v2+v3-signed personal APK to `out/ProjectNemesis-Android-AOT-<version>.apk` alongside `out/SHA256SUMS.txt`. Temporary `assets/aot/` files are removed automatically on exit so the repository stays 100% clean-room.

> **Direct host build (without Docker):** If you already have Rust (`aarch64-linux-android` + host targets), JDK 17, and Android SDK/NDK 27 installed locally, invoke `sh tools/build.sh --aot /path/to/re2.exe --caps 7` with `JAVA_HOME` and `ANDROID_SDK` set.

### 2. Alternative: Clean-Room Lazy JIT APK (Zero PC Game Files Needed)

```sh
./build.sh --lazy
```

Outputs a 100% clean-room APK (`0` lifted symbols) to `out/ProjectNemesis-Android-Lazy-<version>.apk`.

### Clean-Tree Audit

Always verify zero game assets or lifted binaries exist before committing or pushing:

```sh
python3 tools/audit_clean_tree.py
```

---

## Required PC Files

Switch your legally owned PC copy of the RE Engine (2019) title to the **`dx11_non-rt`** beta branch (DirectX 11, non-raytraced) and provide your folder containing at minimum:

- `re2.exe` (PC DX11 non-RT build)
- `re_chunk_000.pak` (~23.0 GB) + any `patch_*.pak` and `re2_config_default.ini`

---

## Useful Tips

- **Using `48 FPS` or `60 FPS`:** Make sure in-game **Options → Graphics → Frame Rate** is set to **Variable** (if your `data00-1.bin` system save has it set to `30`, the engine overrides the launcher cap after loading the title screen).
- **CPU Cores on big.LITTLE Snapdragon SoCs:** Leave **CPU Cores** on **`Auto`** (or **`6`** on Snapdragon 8 Gen 3) so heavy worker threads stay on prime/performance cores instead of little efficiency cores.
- **Upgrading from Lazy JIT to AOT:** No manual cache wipe is needed — on first launch, Project Nemesis automatically drops AOT-covered duplicates from the old Lazy-JIT cache and compacts the overlay file on disk.

---

## Credits & Upstream Attribution

**All primary credit goes to [zwaetschge](https://github.com/zwaetschge) for creating the original RE Engine (2019) Android recompilation project.**

- **[zwaetschge](https://github.com/zwaetschge)** — Creator and primary author of the upstream project, including the `re2jit-v4` Cranelift ARM64 JIT/AOT engine, Win64 runtime, DXVK-Native mobile TBDR optimizations, and Android launcher.
- **[XHYN-PH](https://github.com/XHYN-PH)** — Project Nemesis fork maintenance, AOT-first cache compaction & diagnostics, 48 FPS/aspect/launcher controls, Media Foundation prebuffer fix, and ARM64 HLE/QPC/audio refinements.
- **Upstream Open-Source Dependencies:** `dxvk-native`, `Cranelift` (`wasmtime`), `iced-x86`, `SDL3`, `libadrenotools`, and `Mesa Turnip` — each retains its respective open-source license.

Original runtime, JIT glue, Android launcher, and tools are licensed under the [MIT License](LICENSE).

For questions, benchmarks, or bug reports on this fork, attach your **Export Log** output: [Report an issue](https://github.com/XHYN-PH/project-nemesis/issues) · [Telegram](https://t.me/xhynports) · [YouTube](https://youtube.com/@xhyn_ph)
