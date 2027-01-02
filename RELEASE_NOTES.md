# SleekLauncher v9.1.1
By Cali. Vibe coded with Muse.
- **Monet now detects wallpaper changes automatically**: registers Android's wallpaper-colors listener (plus wallpaper-changed broadcast fallback), debounces the burst while colors settle, rescans, and applies the adjustment live to home/settings/theme creator/wallpaper/drawer without restarting the launcher. Changes made while SleekLauncher is in the background are picked up on return.
- **Most-used color rescan**: uses Android's exact WallpaperColors color counts when the ROM exposes them; otherwise rescans Android's dominant representative colors (primary/secondary/tertiary, weighted) — modern Android blocks third-party launchers from reading the wallpaper bitmap itself, so no fake pixel count is claimed. Share % is shown only when exact counts were available. Pick how it chooses: **smart dominant** (default; most-used readable color, so a near-black background does not swallow the accent), **most used** (literal highest count), **primary**, or **vibrant**. Readout shows adjusted hex, most-used raw hex, and its share %.
- New Monet options in Settings > Look and Theme Creator: auto-detect on/off (off = locked accent until manual re-scan), color pick, wallpaper target (home / lock / both), notify toast on update, and re-scan now. Included in theme save/export.
- Neutral wallpapers stay neutral instead of inventing a hue; colorful dominant colors keep their hue with saturation/value lifted for AMOLED readability.
- Installs over v9.1.0, same package/signer, settings/favorites kept, no INTERNET. Not device-tested yet.

# SleekLauncher v9.1.0
By Cali. Vibe coded with Muse.
- Renamed to just **SleekLauncher** (app label; package unchanged so it installs over v9.0.0, settings/favorites kept).
- Fresh-install default is now **Minimal Clock**: huge centered clock + date, aurora animated background, 4 favorite icons, smart search pill, floating glass dock. Upgrades keep their current setup (never reset).
- The other two concepts are presets right under it: **Tiling Glow** and **Text List** (16 presets total). Every preset is fully customizable after applying — layout, clock size/style/alignment, background, accent, icons, dock, search, scribble, toast all stay live in Settings + Theme Creator; hold a preset card to apply it and jump straight into Theme Creator. Nothing locks.
- New clock alignment setting (left/center/right) in Settings > Home and Theme Creator; included in theme save/export.
- **Monet wallpaper coloring**, customizable + live: Settings > Look > Monet (also Theme Creator + Wallpaper screen). Mode off / accent only / full; source wallpaper colors or system dynamic; intensity 25–100%; per-part toggles for glass borders+dock, clock, animated background; detected color shown as hex, re-read button, auto re-reads when you return to the launcher. Hue is kept, saturation/value lifted so it stays readable on AMOLED. Off by default so Minimal Clock keeps its Sleek violet out of the box.
- Concepts v2: sleek-design/concepts-2027-01-02-launcher-v2/ (3 minimal, 3 default-home, 3 fun).
- No INTERNET. Not device-tested yet.

# Sleek Launcher v8.0.0
By Cali. Vibe coded with Muse.
- Full UI redo: Kitsune Sleek dark glass (pink-violet gradient cards, lavender hairlines, AMOLED black), Poppins Regular everywhere
- New floating glass dock (home/apps/search/settings), glance card (battery + app count), glass search pill — all toggleable in Settings > Look
- Gradient selected pills/tabs, glass dialogs/widgets/tiles, radius-24 cards
- Concepts: sleek-launcher-concepts-v8.png (Niagara/Nova/Smart/Lawnchair/Kvaesitso/Olauncher patterns, original code/art)
- Installs over v7.3.2, same package/signer, settings/favorites kept, no INTERNET

# Sleek Launcher v9.0.0
By Cali. Vibe coded with Muse.
- Fresh-install default: Default Normal 6x6 (clock + 6x6 icons, search pill, floating dock, aurora animated background). Upgrades keep settings/favorites.
- 14 full presets: Default Normal 6x6, Minimal Text, Sleek Glass, Tiling Glow (Hyprland windows + waybar stats), Mango Facets, Niagara Rail, Olauncher Text, Terminal, Neon Outline, Clean Teal, Aurora Clock, Phantom Violet, Frame Classic, Grid Glass. Presets never lock anything.
- New home layouts: normal (grid cols/rows/icon size/labels), minimal text, mango (big stacked clock + smart search + scribble), tiling, facets layout picker, plus frame/list/grid/terminal.
- Mango Scribble entirely: drawing zone on home and/or drawer, heads-up warning, setup shortcuts (draw symbol -> app/action, template matching + letter fallback), auto-open on lift, stroke width/color.
- Theme creator: live preview, layout/background/accent/clock/grid/icon/labels/dock/search/glance/scribble/toast/radius, 3 save slots, export/import clipboard.
- Animated backgrounds (smooth constant loop, speed + intensity + off): aurora, wireframe, starfield, neon grid, waves, bubbles, matrix, sakura, scanline.
- Custom toast system: 24 presets (slide/fade/pop/bounce/drop/rise/zoom/flip/swing/glow/shake/typewriter/marquee/neon/glass/mono/gradient/corner/center/bottom/top/sparkle/elastic/plain), animated or calm, duration.
- Custom status icons: battery (pill/ring/bar/segmented/percent/bolt/dot/off, charging bolt, low-color) + wifi (arcs/bars/dot/text/off, real signal level), position, optional status clock. Hold icons to edit.
- Clock/date presets: Stacked Bold, Inline Sleek, Mono Terminal, Minimal Small, Huge Aurora, Date First, Battery + Date, 24h Clean, No Clock.
- Settings tabs with icons: look/home/drawer/themes/scribble/system + root tab only when root detected (Magisk/SleekGisk/KernelSU/APatch/su) or forced in System.
- Root / RR custom ROM tab: root test, SleekGisk/Magisk + RR/Lineage parts shortcuts, reboot/recovery/bootloader/soft/safe-mode, animation scale, immersive, refresh rate, HW overlays, font scale, timeout, stay awake, density, wifi/data/airplane/private DNS/captive portal/DNS flush, drop caches, fstrim, dexopt, GPU renderer, thermal/cpu/io info, battery dump/stats/fake level, freeze/unfreeze/force-stop/clear/grant apps, QS editor, dev options, show touches, pointer location, navbar prop, hosts adblock/restore, module list, boot/vendor_boot backup, dmesg/bugreport, adb wifi. Destructive actions confirm first.
- Home long-press menu expanded: customize/presets/theme creator/widgets/wallpaper/settings/shortcuts/scribble/toast/layout/gestures/facets + layout chips.
- Installs over v8.0.0, same package/signer, settings/favorites kept, no INTERNET (adds ACCESS_WIFI_STATE for wifi icon level).
- Concepts: sleek-design/concepts-2027-01-02-launcher/ (Minimal Clock, Tiling Glow, Text List). Research: sleek-design/research-launcher-2027-01-02-refs.md.
