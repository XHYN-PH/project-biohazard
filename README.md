<p align="center">
  <img src="docs/icon_512.png" width="144" alt="Project Biohazard icon" />
</p>

<h1 align="center">Project Biohazard</h1>

<p align="center"><strong>Resident Evil 7: Biohazard for Android</strong><br>Play the PC version on your Android device.</p>

<p align="center">
  <a href="https://github.com/XHYN-PH/project-biohazard/releases/latest"><img src="https://img.shields.io/github/v/release/XHYN-PH/project-biohazard?label=Release&amp;color=green" alt="Latest release" /></a>
  <img src="https://img.shields.io/badge/Status-In%20Development-yellow" alt="In development" />
  <img src="https://img.shields.io/badge/Android-10%2B-green" alt="Android 10 or newer" />
  <img src="https://img.shields.io/badge/Architecture-ARM64--v8a-blue" alt="ARM64 architecture" />
  <img src="https://img.shields.io/badge/Graphics-DXVK%20%2F%20Vulkan-orange" alt="DXVK / Vulkan graphics" />
</p>

<p align="center">
  <a href="https://github.com/XHYN-PH/project-biohazard/releases/latest"><strong>Download</strong></a> ·
  <a href="https://discord.gg/C6x8ZXBjvg"><strong>Discord</strong></a> ·
  <a href="https://youtube.com/@xhyn_ph"><strong>YouTube</strong></a>
</p>

---

## Overview

Step into the world of **Resident Evil 7: Biohazard** on Android. **Project Biohazard** takes its name from the game’s title and brings its PC version to mobile with touch and controller support. Based on the original Android runtime by [zwaetschge](https://github.com/zwaetschge), enhanced by XHYN_PH.

> [!NOTE]
> **In development:** Gameplay has been shown, and the port remains in development. Bugs, crashes and visual problems may occur; full-game stability and device compatibility are still being worked on.

> [!IMPORTANT]
> The download does not include the game. You need your PC copy of **Resident Evil 7: Biohazard** on the **DirectX 11 non-RT** branch and its files to play.

Choose your resolution and frame rate in the launcher, then play with **touch controls or a controller**.

## Screenshots

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/re7-mia-encounter.png" alt="A close encounter" /><br><sub>A close encounter</sub></td>
    <td width="50%"><img src="docs/screenshots/re7-attic-gameplay.png" alt="An encounter in the attic" /><br><sub>An encounter in the attic</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/screenshots/re7-mia-closeup.png" alt="A face-to-face moment" /><br><sub>A face-to-face moment</sub></td>
    <td width="50%"><img src="docs/screenshots/re7-hallway-gameplay.png" alt="Exploring a hallway" /><br><sub>Exploring a hallway</sub></td>
  </tr>
</table>

## Requirements

- An **ARM64 Android device** running **Android 10 or newer**.
- A Vulkan-capable GPU. Graphics-driver support varies by device.
- Your PC copy of **Resident Evil 7: Biohazard** on the **DirectX 11 non-RT** branch, including re7.exe, re_chunk_000.pak, and the matching game files and patches.
- Enough free space for the game files and generated caches.

> [!WARNING]
> **Non-Adreno GPUs:** Most testing so far has been on Adreno devices. Mali, Immortalis, Xclipse and other GPUs have limited testing and may not run the game correctly—or at all. Expect possible graphical problems, crashes or low performance. Turnip drivers are for supported Adreno devices.

> [!WARNING]
> **Device warming:** The game can make your device warm up quickly, especially during long sessions or at higher settings. Performance can drop as the device heats up.

## Get started

1. Open **[Download](https://github.com/XHYN-PH/project-biohazard/releases/latest)** and install the latest **Lazy JIT APK**.
2. Copy your PC game files to your device, or prepare them as a ZIP file.
3. Open the app and choose **Choose Folder** or **Choose Data Pack (ZIP)**. Select the folder or ZIP containing re7.exe, re_chunk_000.pak, and the matching game files and patches.
4. Wait for the import to finish, adjust settings if needed, and tap **Play**.

The first launch may take longer while the app prepares code and graphics caches.

Your game folder should look similar to this. **Keep the rest of the game files too**; this shows only the key items:

```text
Resident Evil 7/
├── re7.exe
├── re_chunk_000.pak
├── patch files, if present
└── ...
```

Use the **DirectX 11 non-RT** PC branch when preparing your game files.

## How it works

Your PC game is adapted to run on Android in three parts:

```mermaid
flowchart LR
    Game["Your PC game"] --> Code["Game code"]
    Game --> Windows["Windows functions"]
    Game --> Graphics["Game graphics<br/>(Direct3D 11)"]

    Code --> Recompile["Recompiled for ARM64"] --> CPU["Android CPU"]
    Windows --> Runtime["Compatibility runtime"] --> Android["Android services"]
    Graphics --> DXVK["DXVK"] --> Vulkan["Vulkan / Android GPU"]
```

**DXVK translates the graphics** so the game can draw using Vulkan. The compatibility runtime supplies the Windows functions the game needs; it does not start a complete Windows operating system.

The downloadable JIT build translates PC CPU instructions as needed, which is a form of CPU emulation. AOT prepares code ahead of time; some builds may still use JIT for code that was not prepared.

## What are JIT and AOT?

Both methods prepare the PC game's code to run on your Android device:

- **JIT (Just-in-Time):** The downloadable Lazy APK prepares code on your device as needed while you play and saves a cache for later. The first run can have pauses as new code is prepared.
- **AOT (Ahead-of-Time):** You build a separate APK using your own PC game files, preparing code before playing. This can reduce pauses from code preparation, though it does not eliminate every stall. Building it requires a computer and the steps in [DEVELOPMENT.md](DEVELOPMENT.md).

For the easiest setup, download the **Lazy JIT APK** and import your own game files.

## Known issues

- **Reported ·** [Black TV video and graphics glitches](https://github.com/XHYN-PH/project-biohazard/issues/1); a runtime log is needed to investigate.
- **Needs testing ·** Non-Adreno GPU compatibility; some devices may not start or may show graphical issues.
- **Known limitation ·** Stutters and performance vary by device, driver, settings and cache state.

Fixes and refinements are planned for future updates; progress depends on reproducing and diagnosing each issue.

## Report a problem

**No log, no fix:** without a log, we may not have enough information to reproduce or diagnose the problem. Please send a useful report with your log instead of only saying that the game is broken.

1. Reproduce the issue and note what you were doing.
2. After reproducing the problem, return to the launcher and tap **Export Log (GitHub)** to save the log, or **Copy Runtime Log** to copy it. Attach the exported file or paste the copied log with your report.
3. Include your **device model, GPU, Android version, app version, selected driver and renderer**, plus what happened and how to reproduce it. A screenshot or video helps with visual issues.
4. Send the report in [Discord](https://discord.gg/C6x8ZXBjvg) or open a [GitHub issue](https://github.com/XHYN-PH/project-biohazard/issues). Remove any personal information from logs before sharing.

If no log was created, say that in the report and include the steps and device details so we can investigate the logging problem too.

<details>
<summary><strong>Developer information and building from source</strong></summary>

The public APK uses on-device recompilation and DXVK to translate graphics to Vulkan. A separate AOT build uses your PC game files during compilation.

See [DEVELOPMENT.md](DEVELOPMENT.md) for build commands and technical references.

</details>

## Credits

- **[zwaetschge](https://github.com/zwaetschge)** — original Android runtime and foundational port work.
- **XHYN_PH** — project modifications and enhancements.
- Open-source components retain their respective licenses; see [third-party notices](THIRD_PARTY_NOTICES.md).

*Resident Evil 7: Biohazard belongs to its respective owners. This project is not affiliated with the game's creators.*
