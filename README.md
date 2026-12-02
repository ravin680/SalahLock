# Salah Lock

At each prayer time the phone shows a full-screen lock. The only way out is to type
"Wallahi I prayed". Prayer times are computed offline (Karachi method, Hanafi Asr).

## Build
1. Install Android Studio. Open this folder (`SalahLock`). Let it sync Gradle.
2. Plug in your phone (USB debugging on) and press Run, or Build > Build APK(s).

## First-run setup (in the app, buttons 1-5)
- Display over other apps, exact alarms, notifications, full-screen alerts.
- Settings > Security > "App pinning" ON. This is what blocks Home/Recents.
- Battery: set the app to Unrestricted.
- Set your latitude/longitude, turn the switch on, press Save, then try "Test lock now".

## Safety
- The lock auto-expires after 90 minutes or at the next prayer, whichever is first.
- Screen pinning always lets you exit by holding Back + Recents (and calls still work).
