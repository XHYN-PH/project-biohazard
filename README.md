<p align="center">
  <img src="docs/icon_512.png" width="144" alt="Project Biohazard Icon" />
</p>

<h1 align="center">Resident Evil 7: Biohazard — Android (Project Biohazard)</h1>

<p align="center">
  <strong>Resident Evil 7: Biohazard</strong> (2017 · PC DX11 non-RT) native recompilation runtime for Android ARM64 — <strong>AOT-First</strong>.<br>
  Based on <a href="https://github.com/zwaetschge"><strong>zwaetschge</strong></a>'s original RE Engine Android recompilation runtime. Modified and Enhanced by <a href="https://youtube.com/@xhyn_ph"><strong>XHYN_PH</strong></a>.
</p>

<p align="center">
  <a href="https://github.com/zwaetschge">Original Author (zwaetschge)</a> ·
  <a href="https://github.com/XHYN-PH/project-raccoon">Resident Evil 2 (Project Raccoon)</a> ·
  <a href="https://github.com/XHYN-PH/project-peninsula">Project Peninsula</a> ·
  <a href="https://youtube.com/@xhyn_ph">YouTube</a> ·
  <a href="https://t.me/xhynports">Telegram</a>
</p>

**Resident Evil 7: Biohazard for Android (`Project Biohazard`) is an AOT-first port** built on top of the original RE Engine Android ARM64 recompilation runtime created by **[zwaetschge](https://github.com/zwaetschge)**. It runs the PC **DirectX 11 non-RT** build natively on 64-bit ARM64 Android devices using Cranelift x86-64 → ARM64 recompilation and switchable **DXVK Native (`1.9.2` / `2.6.9-gplall`)** Vulkan — no Wine, no Box64, and no x86 emulator.

> **Upstream Credit:** Virtually all of the foundational engineering behind this runtime — the clean-room `re2jit-v4` Cranelift ARM64 JIT/AOT compiler, Win64 runtime, DXVK-Native mobile TBDR & render-pass optimizations, zero-syscall `_setjmp`/`_longjmp` EH runtime, `libadrenotools` Turnip loader, and Android launcher — is the original work of **[zwaetschge](https://github.com/zwaetschge)**. **Project Biohazard exists because of his work** and stays synced with his upstream releases.

**Why AOT-first?** Project Biohazard prioritizes **Self-Build ARM64 AOT** (precompiling ~99.998% of the user's PC executable with ARMv8.1+ LSE / FP16 / DotProd `--caps 7` for Snapdragon 8 Gen 1/2/3/Elite or portable `--caps 0` for all ARM64 devices, backed by automatic Lazy-JIT fallback and overlay cache compaction). Precompiling ahead of time eliminates in-game JIT compilation stalls during area transitions while keeping RAM and swap usage tight.

**You must provide your own legally owned PC copy of the RE Engine (2017) title** (DX11 non-RT branch). This repository contains **zero copyrighted game files** and zero lifted binaries. **Never share or redistribute AOT APKs compiled from your personal executable.**

---

## Highlights & RE Engine (2017) Additions

Project Biohazard includes everything from **[zwaetschge](https://github.com/zwaetschge)'s upstream `v0.3.2`** plus full RE Engine (2017) runtime support and mobile refinements:

| Area | Details |
| --- | --- |
| **Build Priority** | **ARM64 AOT-first** (`--caps 7` Snapdragon 8 Gen 1/2/3/Elite & portable `--caps 0`) with `re2jit-v4` Lazy-JIT fallback and automatic AOT/overlay cache deduplication |
| **DXVK & Async Shaders** | **Switchable DXVK `1.9.2` ↔ `2.6.9-gplall`** (`dlopen` plugins, persistent `VkPipelineCache`, allocator race & `VK_SUBOPTIMAL_KHR` fixes) + **Async Shaders** (`On (GPL+Async)` / `Async Only` / `Off`) + `dxvk.numCompilerThreads` |
| **Thermal, ADPF & Rumble** | **Android ADPF** (`APerformanceHintManager`), `mallopt(M_PURGE, 0)` heap purging, **Dual Gamepad + Phone Haptic Rumble** (`Pad + Phone / Gamepad / Phone / Off`), **VRAM Budget** (`Auto / 2–6 GB`), and live **`⚙` Quick Settings Drawer** |
| **RE Engine (2017) Support** | Full **`519 / 519` (`0` unimplemented)** Win64 import coverage (`SteamAppID 418370`, `WS2_32` `#12`/`#52`, `XAudio2_9`, `re7_config.ini` DX11 seeding & write guards) |
| **Cutscenes & Videos** | Hardware-accelerated Android **`AMediaExtractor` + `AMediaCodec` → NV12** decoder reading directly from guest `IStream` (verified live on 1080p WMV FMVs at 60 fps, with 16-frame shim fallback) |
| **Input & Latency** | Low-latency **`sync=0`** default with monotonic frame pacer (`30 / 48 / 60 FPS`), **Frame Queue (`1 / 2 / 3`, default `1`)**, SDL gamepad event batching, **dual-stick (`L` + `R`)** touch overlay, and **Android Pointer Capture** hardware mouse support |
| **Graphics & Accuracy** | **TBDR Safe Mode** (default `On` for 2017 G-buffer/decal accuracy, toggleable `Off` for maximum FPS), `HDRMode=0` guard, `Interlaced` + TAA enforcement, and **Aspect Ratio** (`Full Screen / 16:9 / 16:10 / 4:3`) |
| **CPU & HLE Fast Paths** | Zero-copy `SeCpu` HLE & COM fast paths (`memcpy`/`memmove`/`memset`/`memcmp`, `libm`, lock-free sync, `GetCurrentThreadId`, `TlsGetValue`, `QueryPerformanceCounter`, `ldiv`, `rand`, `ClearDepthStencilView`, `MinLOD`) + direct ARM64 **`CNTVCT_EL0`** QPC counter |
| **Audio & Stability** | 48 kHz `XAudio2_9` → SDL3/AAudio with `0` underruns, `FlushSourceBuffers` callbacks, `longjmp` profiler-slot recovery, and `Export Log` SAF diagnostics |

---

## Building from Source (AOT-First)

### 1. Recommended: Self-Build ARM64 AOT APK (With Lazy-JIT Fallback)

Precompiles all `.pdata` functions of your legally owned RE Engine (2017) PC executable (`re7.exe`) into an ASLR-safe relocatable ARM64 AOT bundle embedded inside your personal APK, with automatic `re2jit-v4` Lazy-JIT fallback for any unharvested functions.

```sh
# Recommended for modern Snapdragon 8 Gen 1 / 2 / 3 / Elite (ARMv8.1+ LSE / FP16 / DotProd):
./build.sh --aot "/path/to/RE-Engine-2017-PC-Folder" --caps 7

# Portable ARMv8-A AOT (runs on every ARM64 Android device):
./build.sh --aot "/path/to/RE-Engine-2017-PC-Folder"
```

You can pass the PC game folder, a ZIP archive, or `re7.exe` directly. Outputs a 16-KiB-aligned, v2+v3-signed personal APK to `out/ProjectBiohazard-Android-AOT-<version>.apk` alongside `out/SHA256SUMS.txt`. Temporary `assets/aot/` files are removed automatically on exit so the repository stays 100% clean-room.

> **Direct host build (without Docker):** If you already have Rust (`aarch64-linux-android` + host targets), JDK 17, and Android SDK/NDK installed locally, invoke `sh tools/build.sh --aot /path/to/re7.exe --caps 7` with `JAVA_HOME` and `ANDROID_SDK` set.

### 2. Alternative: Clean-Room Lazy JIT APK (Zero PC Game Files Needed)

```sh
./build.sh --lazy
```

Outputs a 100% clean-room APK (`0` lifted symbols) to `out/ProjectBiohazard-Android-Lazy-<version>.apk`.

### Clean-Tree Audit

Always verify zero game assets or lifted binaries exist before committing or pushing:

```sh
python3 tools/audit_clean_tree.py
```

---

## Required PC Files

Switch your legally owned PC copy of the RE Engine (2017) title to the **`dx11_non-rt`** beta branch (DirectX 11, non-raytraced) and provide your folder containing at minimum:

- `re7.exe` (PC DX11 non-RT build)
- `re_chunk_000.pak` + any `re_chunk_000.pak.patch_*.pak` and `re7_config.ini`

---

## Useful Tips

- **Frame Queue & Latency:** Leave **Frame Queue** at **`1 (Low Latency)`** for responsive controller/mouse input, or raise to `2` if you prefer extra pacing cushion.
- **TBDR Safe Mode:** Default is **`On`** for clean textures and decals on Turnip/Adreno. You can toggle it **`Off`** to test higher FPS if your Vulkan driver renders cleanly without it.
- **CPU Cores on big.LITTLE Snapdragon SoCs:** Leave **CPU Cores** on **`Auto`** (or **`6`** on Snapdragon 8 Gen 3) to keep heavy worker threads on performance cores and avoid thermal throttling.

---

## Credits & Upstream Attribution

**All primary credit goes to [zwaetschge](https://github.com/zwaetschge) for creating the original RE Engine Android recompilation runtime.**

- **[zwaetschge](https://github.com/zwaetschge)** — Creator and primary author of the upstream runtime, including the `re2jit-v4` Cranelift ARM64 JIT/AOT engine, Win64 runtime, DXVK-Native mobile TBDR optimizations, and Android launcher.
- **[XHYN-PH](https://github.com/XHYN-PH)** — Project Biohazard (RE Engine 2017) adaptation, hardware `AMediaCodec` video decoder, dual-stick touch overlay & Android Pointer Capture mouse support, low-latency frame queue & TBDR Safe Mode controls, and ARM64 HLE refinements.
- **Upstream Open-Source Dependencies:** `dxvk-native`, `Cranelift` (`wasmtime`), `iced-x86`, `SDL3`, `libadrenotools`, and `Mesa Turnip` — each retains its respective open-source license.

Original runtime, JIT glue, Android launcher, and tools are licensed under the [MIT License](LICENSE).

For questions, benchmarks, or bug reports on this port, attach your **Export Log** output: [Report an issue](https://github.com/XHYN-PH/project-biohazard/issues) · [Telegram](https://t.me/xhynports) · [YouTube](https://youtube.com/@xhyn_ph)
