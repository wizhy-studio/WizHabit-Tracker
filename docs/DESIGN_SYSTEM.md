# WizHabit — Design System Specification ("Bento Momentum")

## Visual Direction
Inspired by calm, tactile Bento Momentum aesthetics: warm paper-white surfaces, crisp near-black headings, muted sage/forest green primary accents, soft terracotta secondary accents, and electric/fresh lime completion indicators.

## Color Tokens (Semantic)
### Light Theme
- **Background:** `#F8F7F4` (Warm Paper Off-White)
- **Surface / Card:** `#FFFFFF` (Clean White)
- **Surface Variant / Bento Subtle:** `#F0EFEA`
- **Primary:** `#3B6E52` (Muted Forest / Sage Green)
- **On Primary:** `#FFFFFF`
- **Secondary:** `#C96A4B` (Soft Terracotta)
- **Accent / Completion Lime:** `#9FE870` (Fresh Lime) / `#7ED348`
- **Text Primary:** `#181A18` (Deep Charcoal)
- **Text Secondary:** `#666A65` (Muted Grey)
- **Outline / Border:** `#E4E2DC`

### Dark Theme
- **Background:** `#121412` (Deep Charcoal)
- **Surface / Card:** `#1C1F1C` (Elevated Dark Grey)
- **Surface Variant / Bento Subtle:** `#252925`
- **Primary:** `#7BB894` (Soft Sage)
- **On Primary:** `#0D2618`
- **Secondary:** `#E0896C` (Muted Terracotta)
- **Accent / Completion Lime:** `#8CD95C` (Controlled Lime)
- **Text Primary:** `#F4F3EE` (Warm White)
- **Text Secondary:** `#9FA39E` (Muted Light Grey)
- **Outline / Border:** `#2E332E`

## Typography
- **Display / Headings:** Outfit (or bundled geometric sans-serif fallback until font assets are bundled in Phase 1)
- **Body / UI:** Plus Jakarta Sans
- **Numeric Stats:** Tabular numerals (`fontFeatureSettings = "tnum"`) for streaks, XP, and progress counters.

## Core Bento Components (Phase 1+)
- Rounded squircle cards (`16.dp`–`24.dp` corner radius) with subtle `1.dp` hairline borders.
- Squircle completion controls (minimum `48.dp x 48.dp` touch target).
- Progress rings, streak hero card, category pills, calendar cells, and 5-level activity heatmap cells.
- Floating segmented bottom navigation bar (Today, Calendar, Stats, Profile) + prominent Add Habit FAB.
