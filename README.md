# TahaNG

**TahaNG** is a hand-restyled Android client for the Xray/V2Ray ecosystem, forked from
[v2rayNG](https://github.com/2dust/v2rayNG) and given a completely new identity, visual language
and an Aether-inspired smart routing layer.

> **English** · [فارسی](#فارسی)

---

## What changed

### 1. New identity
- App name, launcher label, notification channel names and Gradle project renamed to **TahaNG**.
- Package id: `app.taha.ng` (Kotlin namespace kept as `com.v2ray.ang` for upstream compatibility).
- Version reset to `1.0.0`, APK output renamed to `TahaNG_<version>_<abi>.apk`.
- Brand-new launcher icon: split orbit ring + rounded **T** + gold spark, generated for every
  density (`mdpi` → `xxxhdpi`), adaptive foreground and round icon, obsidian adaptive background.

### 2. "Obsidian Aurora" design system — written from scratch
Everything visual now comes from `ui/mobile/compose/Theme.kt` and `ui/mobile/compose/TahaBrand.kt`:
- **Palette**: ink-black surfaces (`#07090F`), aurora mint signal (`#3EF2B5`), ion violet depth
  (`#8B7CFF`), warm gold spark (`#FFC96B`). Full hand-built light and dark schemes.
- **Dynamic colour is disabled** — the brand palette never drifts with the wallpaper.
- **Typography**: bundled variable fonts — *Sora* for display/headlines, *Manrope* for body.
- **Shapes**: 10/16/22/28/36 dp rounded scale.
- **Aurora backdrop**: `TahaAuroraBackdrop()` paints soft mint/violet radial washes behind the
  main screen (`MainScreen` now uses a transparent Scaffold).
- **Brand glyph**: `TahaGlyph()` and `TahaWordmark()` drawn with Canvas so they stay crisp at any
  size; shown in the top bar and available for any Compose screen.

### 3. Restyled main UI
- **Top bar**: transparent, brand glyph + `TahaNG` wordmark, custom typography.
- **Server list cards** (`MainServerPager`): rounded cards with signal rail, selected glow border,
  gradient selection background, protocol chips, subscription badge, colour-coded latency pills.
- **Connect dock** (`MainBottomBar`): floating obsidian capsule with pulsing live indicator,
  animated orbit ring around the gradient connect core, auto-shrinking status text, and the same
  tap-to-test / tap-to-toggle behaviour as upstream.

### 4. Aether layer
Aether's public repository currently contains documentation and assets only — its engine source is
not published. TahaNG therefore carries an Aether-inspired layer natively on top of the Xray core:

- `aether/AetherEngine.kt`
  - `AetherTarget` / `AetherProbe` / `AetherPlan` models.
  - `AetherScanner`: bounded-parallel TCP handshake probing with per-target latency, failure
    tagging, and deterministic best-route selection.
- **Aether smart route** menu action: probes every server in the selected group in parallel,
  paints the measured latencies onto the list and auto-selects the fastest reachable server.
- Wired through `MainAction.AetherSmartPick` → `MainViewModel.aetherSmartPick()` → the main
  overflow menu (and TV menu).

---

## Building

```bash
# native modules are upstream submodules and are required for a full build
git submodule update --init --recursive
./gradlew :app:assemblePlaystoreRelease
```

Requirements: JDK 17, Android SDK with the compile SDK used by upstream v2rayNG, NDK for
`AndroidLibXrayLite` / `hev-socks5-tunnel`.

> Note: source changes in this repository were produced in an environment without the Android
> SDK, so the project has not been compiled into an APK here. Run the Gradle build on a machine
> with the SDK/NDK installed.

---

## Credits & license

- Upstream client: [2dust/v2rayNG](https://github.com/2dust/v2rayNG)
- Xray core bridge: [2dust/AndroidLibXrayLite](https://github.com/2dust/AndroidLibXrayLite)
- TUN2SOCKS: [heiher/hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel)
- Aether (concept & naming inspiration): [MrMatin0/Aether](https://github.com/MrMatin0/Aether)
- Fonts: Sora and Manrope (SIL Open Font License)

Licensed under GPL-3.0, same as upstream v2rayNG.

---

<a id="فارسی"></a>
## فارسی

**TahaNG** یک کلاینت اندروید برای اکوسیستم Xray/V2Ray است که از روی v2rayNG فورک شده و هویت،
زبان طراحی و یک لایه مسیریابی هوشمند الهام‌گرفته از Aether به‌طور کامل از نو برای آن نوشته شده است.

- نام برنامه، شناسه بسته (`app.taha.ng`) و آیکون‌ها کاملاً جدید هستند.
- سیستم طراحی «Obsidian Aurora» با پالت دست‌ساز، فونت‌های Sora و Manrope، شکل‌ها و پس‌زمینه
  شفق‌گونه در `Theme.kt` و `TahaBrand.kt`.
- کارت‌های سرور، نوار بالا و داک اتصال کاملاً بازطراحی شده‌اند.
- سورس موتور Aether به‌صورت عمومی منتشر نشده، بنابراین لایه‌ی Aether به‌شکل بومی روی هسته Xray
  پیاده‌سازی شده است: اسکنر TCP موازی و مسیر هوشمند «Aether smart route» که سریع‌ترین سرور را
  انتخاب می‌کند.

برای ساخت APK، ساب‌ماژول‌ها را دریافت کرده و با JDK 17 و Android SDK/NDK دستور
`./gradlew :app:assemblePlaystoreRelease` را اجرا کنید. در محیط تهیه‌ی این تغییرات Android SDK
موجود نبود، بنابراین خروجی APK اینجا ساخته نشده است.
