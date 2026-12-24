[README.md](https://github.com/user-attachments/files/36814440/README.md)
# REZI: Smart Preloved Booking for Campus (KMK 3323 HCI, Task 4)

Group: Editha, Iryani, Fatini, Mitchell, Fara.

This is the working source code. File names are unchanged, so it builds and runs.
A copy with every file labelled by owner is in REZI_team_files.zip.

## What is inside

| Folder | What it is |
|---|---|
| `rezi_flutter/` | The smartphone app (Flutter / Dart). `lib/` is the code, `test/` the tests. |
| `rezi_flutter/release/rezi-beta.apk` | The Android app, ready to install. Runs on its own: no server or internet needed. |
| `rezi_backend/` | The server (Node.js + Express) and the MySQL/MariaDB database scripts (`sql/`). Optional: used when several phones must share data. |
| `Rezi-app/` | The earlier Android Studio (Kotlin) prototype, for reference. |
| `screenshots/` | Screenshots from earlier phases. |

Tech stack: Flutter (Dart) mobile app; Node.js + Express API; MySQL / MariaDB
(XAMPP). The release app has a copy of the API built in (`rezi_flutter/lib/local`).

## Run the app

Install `rezi_flutter/release/rezi-beta.apk` on an Android phone, open it, and
sign in with one of the demo accounts below. The sign-in page works like a real
app: email and password only, with no demo shortcut.

## Demo accounts (for the class demo)

| Role | Student Email | Password | Who it is |
|---|---|---|---|
| Buyer | `demo.buyer@siswa.unimas.my` | `Buyer@2026` | Demo Student. Browse, reserve for pickup, make offers and chat with sellers |
| Seller | `demo.clara@siswa.unimas.my` | `Seller@2026` | Clara Vance, Kolej Allamanda. Sells the Camel Double-Breasted Wool Coat, the Cognitive Psychology handbook and the Minimalist Desk Lamp; sees bookings and answers offers |

- Passwords are case-sensitive. Type them exactly as shown.
- To show both sides of a sale on one phone, sign in as the buyer, reserve or make
  an offer on one of Clara's items, then go to **Profile > Sign Out** and sign in as
  the seller.
- The two demo passwords cannot be changed in Settings, so they always work for
  the demo. Any other student can tap **Sign Up** with an `@siswa.unimas.my` or
  `@unimas.my` email.
- The other demo sellers (Maya, Theo and so on) cannot be signed in to.
- To put the demo items back, hold the **REZI** name and tap **Reset Demo Data**.
  Accounts, bookings and chats go back to the start, and usability events are kept.

## Custom background (Settings > Accessibility)

Each account can choose its own background, so the buyer and the seller can look
different: **Profile > ⚙ > Accessibility > Background**. There are six soft
colours (Plain white, Cream, Blush pink, Mint green, Sky blue, Lavender), or
**Use My Own Photo** from the phone's gallery. The photo is shown faintly behind
the app, so text stays easy to read, and every colour keeps WCAG AA text
contrast. **Reset to Default** goes back to plain white. The choice is saved to
the account, like the other settings.

## Build and test (on a laptop with Flutter and Node.js)

```powershell
cd rezi_flutter
flutter pub get
flutter analyze
flutter test                          # 157 tests
flutter build apk --release --target-platform android-arm,android-arm64

cd ..\rezi_backend
npm install
npm run db:setup                      # needs MySQL running in XAMPP
npm test                              # 26 tests
npm start                             # http://localhost:3000
```

Full details: `rezi_flutter/docs/ACCESSIBILITY_SETTINGS_BETA.md`.
