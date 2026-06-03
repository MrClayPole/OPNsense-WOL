# OPNsense WOL Android

A native Android app for managing **Wake on LAN** hosts across multiple OPNsense firewalls. Built with Kotlin, Jetpack Compose, and Material You.

## Features

- **Multi-firewall** — add and manage credentials for several OPNsense instances
- **Host dashboard** — see all WOL hosts grouped by firewall with MAC, interface, and description
- **One-tap wake** — power on any host with a single tap
- **Home screen widgets** — place a 1×1 widget per host; tap to wake without opening the app
- **Material You** — dynamic colours (Android 12+) and automatic dark/light theme
- **Untrusted certs** — per-firewall toggle for self-signed or internal CA certificates
- **Secure** — per-widget credential isolation; credentials never leave the device

## Screenshots

| Dashboard | Settings | Widget Configure |
|-----------|----------|-----------------|
| *List of hosts grouped by firewall, tap to wake* | *Add/edit/remove firewalls* | *Pick firewall → pick host → place widget* |

## Requirements

- **Android 12+** (API 31) — required for Material You dynamic colours
- **OPNsense** — each firewall must have the `os-wol` plugin installed and an API key with `page-wol-wol` privilege

## Quick Start

1. **Install the APK** on your device
2. **Add a firewall** in Settings → name, URL, API key, API secret
3. The **Dashboard** automatically loads all hosts from your configured firewalls
4. Tap any host to send a Wake-on-LAN magic packet
5. **Long-press home screen** → Widgets → OPNsense WOL → place a 1×1 tile → pick firewall + host

## Setting up OPNsense API access

1. Install the `os-wol` plugin on your OPNsense firewall (System → Firmware → Plugins)
2. Create a local user or use an existing one (System → Access → Users)
3. Assign the `Page: WOL (wol)` privilege to that user
4. Generate an API key for that user (scroll to **API keys** on the user edit page)
5. Copy the **key** and **secret** — these go into the app's firewall settings
6. *(Optional)* If you access OPNsense through a reverse proxy, note that the app uses HTTP Basic Auth (`Authorization: Basic` header) to avoid issues with stripped custom headers.

## Widget

Each widget stores its own firewall credentials and host UUID in private SharedPreferences. Tapping a widget launches a transparent activity that sends the WOL packet directly via the OPNsense API and shows a success/failure toast.

## Building from source

```bash
git clone <repo-url> opnsense-wol-android
cd opnsense-wol-android
./gradlew assembleDebug
```

Requires:
- Android SDK 35
- JDK 17+
- Gradle 8.11 (wrapper included)

The release APK is signed with the debug keystore for local testing. Configure a signing key in `app/build.gradle.kts` for production distribution.

## Tech Stack

| Layer | Library |
|-------|---------|
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| Local DB | Room (SQLite) |
| Networking | Retrofit + OkHttp + Gson |
| DI | Dagger Hilt |
| Widgets | AppWidgetProvider + RemoteViews |
| Min SDK | 31 (Android 12) |
| Target SDK | 35 |

## License

MIT — do what you like with it.