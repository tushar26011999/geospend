# GeoSpend 📍

> Every UPI payment auto-tagged with where you were. Zero typing.

---

## What it does

1. Runs silently in the background
2. Detects any UPI payment notification (Google Pay, PhonePe, Paytm, BHIM, etc.)
3. Grabs your GPS location at that exact moment
4. Saves: **amount + merchant + area/city + time**
5. You open the app later and see a timeline of "₹450 · Swiggy · Koramangala, Bengaluru · 1:14 PM"

---

## Build & Install

### Prerequisites
| Tool | Version |
|------|---------|
| Android Studio | Hedgehog (2023.1) or newer |
| Android SDK | API 34 |
| JDK | 17 |
| Kotlin | 1.9.22 |

### Steps

```bash
# 1. Clone / open project
git clone <your-repo-url>
cd geospend

# 2. Open in Android Studio
#    File → Open → select the geospend/ folder

# 3. Let Gradle sync finish (downloads ~50 MB of deps first time)

# 4. Connect Android phone (USB debugging ON)
#    OR create an emulator (API 29+, Google Play image for location)

# 5. Run
#    Press the ▶ Run button in Android Studio
#    OR from terminal:
./gradlew installDebug
```

### Build a release APK

```bash
./gradlew assembleRelease
# APK at: app/build/outputs/apk/release/app-release-unsigned.apk

# Sign it (one-time keygen):
keytool -genkey -v -keystore geospend.jks -keyalg RSA -keysize 2048 -validity 10000 -alias geospend

# Then sign + align:
zipalign -v 4 app-release-unsigned.apk geospend-aligned.apk
apksigner sign --ks geospend.jks --out geospend.apk geospend-aligned.apk
```

---

## First-time Setup (on phone)

After installing the APK:

### Step 1 — Grant Notification Access
The app opens to a setup screen. Tap **"Grant Notification Access"**.

This opens Android Settings → **Notification Access** (or **Special App Access → Notification Access**).

Find **GeoSpend** in the list → toggle it ON → confirm the dialog.

> **Why?** Android requires explicit user permission for any app to read notifications. This is how GeoSpend sees your UPI payment alerts.

### Step 2 — Grant Location Permission
After returning to the app, it will ask for location permission. Tap **Allow**.

For best results, choose **"Allow all the time"** — this lets the location fetch work even when the app is in the background.

> **Battery note:** Location is fetched ONLY when a payment is detected — not continuously. Impact is ~1–2 seconds of GPS per payment.

### Done
Make a test UPI payment. Within 5 seconds, an entry will appear in the app.

---

## How the notification parsing works

`UpiParser.kt` handles all major formats:

| Notification text | Extracted |
|---|---|
| `Paid ₹120 to Swiggy` | ₹120, Swiggy |
| `Rs. 450 sent to PhonePe merchant` | ₹450 |
| `Payment of INR 90 successful` | ₹90 |
| `Debited ₹1,200 from your account` | ₹1200 |
| `UPI payment of ₹55 to Zomato` | ₹55, Zomato |

Incoming/credit notifications (`received`, `credited`, `refund`) are automatically ignored.

---

## Project Structure

```
geospend/
├── app/src/main/
│   ├── AndroidManifest.xml          ← permissions + service declarations
│   ├── java/com/geospend/
│   │   ├── GeoSpendApp.kt           ← Application class, notification channel setup
│   │   ├── model/
│   │   │   └── PaymentLocation.kt   ← Room entity (the data you save)
│   │   ├── db/
│   │   │   ├── GeoSpendDatabase.kt  ← Room database singleton
│   │   │   └── PaymentLocationDao.kt← CRUD + search queries
│   │   ├── service/
│   │   │   ├── UpiNotificationService.kt  ← 🔑 Listens to all notifications
│   │   │   └── LocationFetchService.kt    ← 🔑 Gets GPS, reverse geocodes, updates DB
│   │   ├── util/
│   │   │   └── UpiParser.kt         ← Regex parser for all UPI formats
│   │   └── ui/
│   │       ├── MainActivity.kt      ← Setup flow + list screen
│   │       ├── MainViewModel.kt     ← LiveData, search, CSV export
│   │       └── PaymentAdapter.kt    ← RecyclerView adapter
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml    ← Main screen layout
│       │   └── item_payment.xml     ← Card layout for each entry
│       ├── values/
│       │   ├── colors.xml           ← Dark mode palette
│       │   ├── themes.xml
│       │   └── strings.xml
│       ├── drawable/
│       │   ├── bg_amount_pill.xml
│       │   └── ic_location_pin.xml
│       └── menu/
│           └── main_menu.xml        ← Export CSV, Notification Settings
└── build.gradle
```

---

## Permissions explained

| Permission | Why |
|---|---|
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Read UPI payment notifications |
| `ACCESS_FINE_LOCATION` | Get precise GPS when payment detected |
| `FOREGROUND_SERVICE_LOCATION` | Required by Android 14+ to use location in a service |
| `INTERNET` | Reverse geocoding (converts lat/lon → area name) |
| `WAKE_LOCK` | Prevents CPU sleep during the 2–3 second location fetch |
| `POST_NOTIFICATIONS` | Show the brief "tagging location…" status notification |

---

## Troubleshooting

**Payments not appearing?**
- Check Settings → Apps → Special App Access → Notification Access → GeoSpend is ON
- Ensure the UPI app package is in `UpiParser.UPI_PACKAGES` (add it if missing)

**Location shows "Location unavailable"?**
- Location permission must be "Allow all the time" (not just "While using app")
- On MIUI/OxygenOS: also enable "Background location" for GeoSpend in battery settings

**App killed by battery optimizer?**
- Settings → Battery → Battery Optimization → GeoSpend → "Don't optimize"
- On Samsung: Device Care → Battery → Background usage limits → Never sleeping apps → add GeoSpend

**Adding a new UPI app?**
Open `UpiParser.kt` and add the package name to `UPI_PACKAGES`:
```kotlin
"com.yourbank.app" to "Your Bank"
```
Find any app's package name via: `adb shell pm list packages | grep <appname>`

---

## Export

Tap the ⋮ menu → **Export CSV**. File saved to your Downloads folder.

CSV columns: `Date, Time, Amount, Merchant, App, Area, City, Lat, Lon, Full Address`

---

## Privacy

- All data stored locally on your device in SQLite
- No server, no account, no tracking
- Location fetched ONLY at payment moment — never continuously
- Uninstall removes everything
