# Massage Business Manager (MBM)

A simple, private Android app that helps **massage and spa owners** track daily
sales, therapist payouts, expenses and profit — all on your own phone, with no
account and no internet needed.

Multi-currency · English & Thai · light & dark mode · fully offline.

---

## 📥 How to install it on your phone

Massage Business Manager is installed from an **APK file** (it is not on the
Google Play Store), so you install it directly. It takes about a minute.

1. **Download the app file.** On your Android phone, open the **Releases** page
   of this project and tap the file named **`app-release.apk`** to download it.
   *(Or copy the APK to your phone via USB / Google Drive and open it there.)*

2. **Open the downloaded file.** Pull down the notification shade and tap the
   downloaded `app-release.apk`, or find it in your **Files/Downloads** app and
   tap it.

3. **Allow installing from this source.** The first time, Android will say
   *"For your security, your phone can't install unknown apps from this source."*
   Tap **Settings**, then turn on **Allow from this source**, and go back.
   *(This is normal for any app not installed from the Play Store.)*

4. **Tap Install**, then **Open**.

That's it — the app runs completely offline and asks for **no special
permissions**. Your data stays only on your phone.

> **Requirements:** Android 10 (API 29) or newer.

### Updating to a newer version
Download the newer `app-release.apk` and install it the same way — your saved
data is kept, as long as the update is signed with the same key.

---

## ✨ What it does

- **Add a sale in seconds** — pick the therapy and therapist, set price/discount
  and payment method; the app auto-splits the money into the therapist's share
  and the shop's share by that therapist's revenue-share %.
- **Track expenses** by category (rent, utilities, salaries, supplies…).
- **Dashboard** — today's & this month's revenue, expenses, payouts, net profit,
  customers, average per massage, top therapy/therapist, today vs yesterday.
- **Reports** — Day / Week / Month / **Year**, with a per-period **CSV export**.
- **Make it yours** — add/remove your own therapies & prices, add staff with
  individual revenue shares, define your own season types, choose your currency,
  switch English/Thai.
- **Private** — no account, no ads, no tracking, works offline.

---

## 🛠️ Build from source (for developers)

1. Open the project in **Android Studio** (a recent version).
2. Let Gradle sync, then **Run** on a device/emulator, or build an APK with:
   ```bash
   ./gradlew assembleDebug        # unsigned test build
   ./gradlew assembleRelease      # release build (needs a signing key)
   ```
- Package: `com.example.myapplication` · minSdk 29 · Kotlin + Jetpack Compose +
  Room.

---

## ⚠️ Disclaimer — use at your own risk

This app is provided free of charge, **"AS IS"**, without warranty of any kind,
express or implied. The creator/developer accepts **no responsibility and no
liability** for any loss, damage, incorrect calculation, data loss, or business
or financial decision arising from the use of this app. All figures shown are
estimates for your own record-keeping only and are **not accounting, tax, legal
or financial advice**. You alone are responsible for checking every figure, for
meeting your own tax and legal obligations, and for backing up your data. **By
installing and using this app you accept that you do so entirely at your own
risk.**
