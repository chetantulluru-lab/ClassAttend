# ClassAttend
Offline attendance tracker for PBR VITS AIML III-II, Siri section.

## Build the APK online (no Android Studio)
1. Create a **public** GitHub repository named `ClassAttend`.
2. Extract this ZIP and upload all its files/folders to the repository root.
3. Open **Actions** → **Build ClassAttend APK**.
4. Click **Run workflow** (or let the first push trigger it).
5. Open the completed run → **Artifacts** → download `ClassAttend-debug-apk`.
6. Extract the downloaded artifact and install `app-debug.apk` on Android 11+.

## Included
- Preloaded weekday timetable; T&P is excluded.
- A marked session adds exactly 2 periods (Present: +2 attended/+2 conducted; Absent: +0 attended/+2 conducted).
- Saturday can use a Monday–Friday timetable or be a holiday.
- Weekdays can be marked as holidays.
- First-run profile and optional subject-wise previous attendance entry.
- Batch 1 / Batch 2 selection.
- College campus and classroom photos bundled locally.
- Records stay on each student's phone; no login/server/internet required by the app.

Previous attendance fields are actual academic periods, not sessions. A holiday adds no conducted periods.
