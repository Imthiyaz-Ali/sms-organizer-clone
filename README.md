# My SMS Organizer (clone)

A small, offline Android SMS organizer built as a plain-Java app — no Gradle, no
internet permission, nothing leaves the phone. Messages, Reminders (bills/EMIs) and
a Finance tab sit behind a dark, SMS-Organizer-style UI.

## Download & install

**[Download the latest APK](https://github.com/Imthiyaz-Ali/sms-organizer-clone/releases/latest/download/sms-organizer-clone.apk)**

Open the file on your phone and allow installing from this source when Android asks.
The app updates in place; settings and parsed data are kept.

## What it does

- **Messages**: conversations grouped into Personal / Transactions / Promotions,
  unread counts, search, archive/block, long-press actions. On opening, the app
  picks the folder from the newest received SMS: a saved contact opens Personal,
  a transaction opens Transactions, and anything else keeps the last opened tab.
- **OTP handling**: codes in incoming SMS are highlighted as a tappable link in the
  conversation (tap to copy) and arrive as a heads-up notification that shows the
  code itself (`OTP: 123456`) with a **Copy OTP** action. No OTP banner inside
  the chat.
- **Reminders**: bills, EMIs and card dues detected from SMS with due dates.
- **Finance**: spends and credits parsed from bank/UPI SMS, monthly totals by
  category, account overview.
- **Default SMS app support** (optional): set it as the default SMS app to write
  received messages to the system inbox and show new-message notifications.
  Everything stays on the device; the app declares no `INTERNET` permission.

## Privacy

All parsing happens locally with simple pattern matching in `Classifier.java`.
The app has no network code and no analytics.

## Build (on the phone, no Gradle)

This project is built with the Buddy `android-app` skill script:

```bash
bash .claude/skills/android-app/build-apk.sh /path/to/sms-organizer
```

Output: `build/app.apk`. The script compiles with `javac`/`d8`, links resources
with `aapt2`, and signs with a local debug-style key (`keytool`/`apksigner`).

Requirements: Android SDK build-tools + platform (Android 14 / API 34) available
to the script, JDK 17.

## Project layout

```
AndroidManifest.xml          permissions, receivers, default-SMS components
app.properties               versionCode / versionName / minSdk
java/.../MainActivity.java   all screens (Messages, Reminders, Finance, chat)
java/.../Classifier.java     SMS parsing: OTP, merchant, amount, category, due dates
java/.../Repo.java           SMS/conversation loading and unread state
java/.../Notifier.java       notifications + Copy OTP receiver
java/.../SmsReceiver.java    incoming SMS (default and non-default app)
res/                         colors, styles, vector icons
build/app.apk                signed APK (also attached to each release)
```

## Version

Current: **1.17** (versionCode 19).
