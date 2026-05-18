# NutriTrack

Android nutrition tracking app that integrates with Google Sheets. Users search for foods, adjust servings, categorize meals, and log entries to a personal spreadsheet.

## Next Steps

### 002 - Daily & Weekly Nutrition Totals
Expand the dashboard to show daily and weekly nutrition summaries. Daily totals already exist (row 3 of the daily tab); this feature would add a weekly view that aggregates the last 7 daily tabs into a combined summary.

### 003 - Date Navigation
Add date navigation controls to the main page alongside the existing calendar button. A back arrow (previous day) and forward arrow (next day) will wrap the displayed date, allowing quick day-by-day browsing. A "Today" button next to the calendar provides a one-tap reset to the current date.

### 004 - Protein & Fiber Percentage on Daily Total
Display protein and fiber as percentages of total daily calories in the daily totals view. Helps users quickly gauge macronutrient balance at a glance.

### 005 - Sheet Cleanup
Automated housekeeping to delete daily tabs older than a configurable retention period (default 90 days). Helps keep the spreadsheet manageable as tabs accumulate over time. Includes a confirmation step before deletion.

## Development Notes

### Android Emulator Floating in AeroSpace

The Android emulator floats because **AeroSpace can't tile it** — the QEMU emulator window uses a non-standard macOS window type that AeroSpace doesn't detect as a normal tiling candidate. This is a known limitation: the emulator window often has `NSWindowStyleMaskBorderless` or is marked as a panel/utility window, which AeroSpace skips.

**To force it into tiling**, you can add an `on-window-detected` rule. First confirm the app ID:

```bash
aerospace list-windows --all | grep -i emulator
```

Then add to `~/.aerospace.toml`:

```toml
[[on-window-detected]]
if.app-name-regex-substring = 'Android Emulator'
run = "layout tiling"
```

**If the emulator window is truly borderless/panel-type**, AeroSpace will still refuse to tile it. Options:

1. **Move it manually** after it opens — service mode (`alt-shift-;`) → `alt-h/j/k/l` to join it to the tiling tree
2. **Use `scrcpy`** — run the emulator with `-no-window` and use `scrcpy` instead, which is a normal tiling window that AeroSpace handles correctly
3. **Toggle manually** — `alt-shift-;` → `f` to toggle it tiling once it's open
