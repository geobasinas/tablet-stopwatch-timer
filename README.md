# ChronoTab — Tablet Stopwatch & Timer

A clean, tablet-first Android Stopwatch and Timer app built with **Jetpack Compose** and **Google Material 3 (Material You)**.

## Features
- **Floating Bottom Navigation Bar**: Centered Material 3 floating pill bar with Stopwatch, Timer, and Settings.
- **Large Tablet-First UI**: Oversized tabular `HH:MM:SS` digits and generous touch targets designed for tablets in both landscape and portrait.
- **Stopwatch (`HH:MM:SS`)**: Monotonic timing with Start/Pause, Lap recording, and Reset.
- **Infinite Drag Timer (`HH:MM:SS`)**: Three infinite wrap-around vertical drag wheels (`00–99` hours, `00–59` minutes, `00–59` seconds) so you never hit a dead end or have to scroll numbers back, plus quick preset chips (`1m`, `5m`, `10m`, `15m`, `30m`, `1h`), live countdown progress bar, `+1m` quick add, and completion alarm.
- **Settings & Themes**:
  - System / Light / Dark appearance modes
  - Pure Black (AMOLED) dark mode toggle
  - Dynamic Color (Material You wallpaper theming on Android 12+) + 6 curated Material 3 color palettes
  - Keep Screen Awake, Timer Alarm Sound, and Haptic Feedback toggles

## Building
```bash
./gradlew assembleRelease
```
