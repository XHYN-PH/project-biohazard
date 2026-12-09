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

Project Biohazard brings the PC version of **Resident Evil 7: Biohazard** to Android with a launcher, touch controls and controller support. It is based on work by [zwaetschge](https://github.com/zwaetschge) and enhanced by XHYN_PH.

> [!NOTE]
> **In development:** You may encounter bugs, crashes, visual issues or incomplete features. Performance varies by device and game scene.

> [!IMPORTANT]
> The download does not include the game. You need your PC copy of **Resident Evil 7: Biohazard** on the **DirectX 11 non-RT** branch and its files to play.

Play with **touch controls or a controller**, choose your resolution and frame rate, and adjust settings from the launcher or quick settings drawer.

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

## What are JIT and AOT?

Both methods prepare the PC game's code to run on your Android device:

- **JIT (Just-in-Time):** The downloadable Lazy APK prepares code on your device as needed while you play and saves a cache for later. The first run can have pauses as new code is prepared.
- **AOT (Ahead-of-Time):** You build a separate APK using your own PC game files, preparing code before playing. This can reduce pauses from code preparation, though it does not eliminate every stall. Building it requires a computer and the steps in [DEVELOPMENT.md](DEVELOPMENT.md).

For the easiest setup, download the **Lazy JIT APK** and import your own game files.

## Screenshots

<p align="center">
  <img src="docs/screenshots/re7-mia-encounter.png" width="48%" alt="A close encounter in Resident Evil 7" />
  <img src="docs/screenshots/re7-attic-gameplay.png" width="48%" alt="First-person gameplay in the attic" />
  <img src="docs/screenshots/re7-mia-closeup.png" width="48%" alt="A close-up encounter in Resident Evil 7" />
  <img src="docs/screenshots/re7-hallway-gameplay.png" width="48%" alt="Exploring a hallway in Resident Evil 7" />
</p>

## Known issues

- **Non-Adreno GPU compatibility** needs more testing; some devices may not start or may show graphical issues.
- **Stutters and performance** can vary by device, driver, settings and whether caches are warm.

These projects are in development. Fixes and refinements are planned for future updates; progress depends on reproducing and diagnosing each issue.

## Frequently asked questions

<details>
<summary><strong>Where do I get the game files?</strong></summary>

Use your own PC installation of the game. The APK does not include the game files. For the required files and version, see **Requirements** above.

</details>

<details>
<summary><strong>Why is the first launch or a new area slow?</strong></summary>

The Lazy JIT APK prepares game code and graphics as needed and stores caches for later. New content can still cause pauses while it is prepared; performance varies by device.

</details>

<details>
<summary><strong>Which graphics driver should I use?</strong></summary>

Start with the launcher's default or automatic selection. On supported Adreno devices, a compatible custom Turnip driver is another option. Turnip is not a driver for Mali, Immortalis or Xclipse GPUs; those devices use their own compatible Vulkan driver and have limited testing.

</details>

<details>
<summary><strong>Will my saves stay when I update?</strong></summary>

A normal in-place update can retain app data when Android accepts the update with the same package and signing certificate. Back up your saves before reinstalling, switching builds or deleting the app. Uninstalling may remove app data.

</details>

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
