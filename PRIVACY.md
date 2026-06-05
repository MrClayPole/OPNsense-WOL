# Privacy Policy for OPNsense WOL

*Last updated: June 2026*

## Data Collection

OPNsense WOL does **not** collect, transmit, or share any personal data. The app operates entirely on-device with no telemetry, analytics, or cloud services.

## What the app stores

- **Firewall credentials** (API key and secret) are stored locally in Android's encrypted SharedPreferences and Room database. These never leave your device.
- **No account or registration** is required to use this app.

## Network access

The app makes direct HTTPS connections to the OPNsense firewalls you configure — it sends Wake-on-LAN API requests to your own infrastructure and nothing else.

## Third parties

This app uses no third-party SDKs, analytics frameworks, advertising libraries, or crash-reporting services. All dependencies (Jetpack Compose, Room, Retrofit, OkHttp, Dagger Hilt, Gson) are used purely for local UI and local database operations.

## Permissions

| Permission | Purpose |
|---|---|
| `INTERNET` | Sending WOL API requests to your OPNsense firewall |
| `ACCESS_NETWORK_STATE` | Detecting network availability before API calls |

## Contact

matclarke.clarkesnet@gmail.com