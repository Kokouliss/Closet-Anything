# Closet Anything

Where everything is. An Android app for a household (one person, a family or roommates) that keeps track of clothes, shoes, jewellery and anything else: which room, which space in it, which box, with a photo of each thing so it is easy to recognise. Available in Greek and English.

## What it does today

- **The home as chests of drawers.** Each room is a chest and each space in it (Wardrobe, Top shelf, Under the bed) is a drawer front. Three tabs sit at the foot of the first page: Rooms, Things and Lists.
- **Things and boxes.** A thing has a name, a photo from the camera or the gallery, a note, how many, tags, whose it is and its season. A thing can be a box, which holds more things; move the box and its contents move along. "Save and add another" keeps the form open for the next thing in the same space.
- **Where is my…?** The Things tab searches names, notes and tags, whatever the accents and capitals, says which of them matched, and shows where each thing is: room › space › box. Filters narrow it by person, by season and to what is lent out.
- **Lend.** Type who has it. Lent out shows everything that is away and for how long, and the first page says when something has been away for over a month. "It's back" ends it.
- **Lists.** A list gathers things for a trip, a change of season or a clear-out, and walks the house room by room. Tick each thing as you take it; the list can be shared as text. Filter Things (for example by Winter) and add everything shown to a list in one tap.
- **Labels.** A space or a box has a label with a QR code, to print or share. Scan a label from the first page and the app opens what is inside, without opening the box.
- **Nothing is lost.** Every delete offers Undo. Deleted things wait in the Trash for 30 days, and so do the things of a deleted room or space.
- **Export.** Everything as a CSV file (`closet-anything-v1.csv`), for an insurance list or a spreadsheet.
- **Households.** A household is a home and the people in it. Create one for yourself, or share it by invite code, QR code, link or email. Each member gets one of the six AnyKind shapes as their mark. The owner can remove members and make a new code.
- **Sign-in** with Google, or with an email and password. The data follows the account, so a new phone shows the same things. Everything works offline and syncs later.
- **Settings** in the family's order: your name, light or dark, English or Greek, Help, What's new, Write to us, Share the app, Logs (a file of what the app did, with no keys, passwords or emails, to share when something goes wrong), sign out and **Delete account**.

`PRODUCT.md` says who the app is for and what was left out, and `DESIGN.md` gives its look and its rules.

## Set up Firebase (once, about ten minutes)

The app stores everything in a Firebase project that you own. The free Spark plan is enough and no payment card is needed.

1. Open the [Firebase console](https://console.firebase.google.com) and create a project, for example "Closet Anything". Google Analytics can stay off.
2. Go to **Build > Authentication > Sign-in method** and enable **Google**. Pick a support email when asked. Then press **Add new provider** and enable **Email/Password** (leave "Email link" off). The emails Firebase sends sign with the project's public-facing name, which you set under **Project settings > General**.
3. Go to **Build > Firestore Database** and create a database in **production mode**. Choose a location close to you, for example `eur3 (Europe)`. The location cannot be changed later.
4. In Firestore, open the **Rules** tab, replace the text with the contents of `firebase/firestore.rules`, and press **Publish**. Without this step the app cannot read or write anything. Repeat this step whenever `firebase/firestore.rules` changes.

   From a terminal it is one command instead. Install the Firebase tools once (`npm install -g firebase-tools`, then `firebase login`), and then:

   ```
   cd firebase
   firebase deploy
   ```

   This publishes the rules and the indexes to the project named in `firebase/.firebaserc`. If your project id is not `closet-anything`, change it there first.
5. Go to **Project settings > Your apps**, add an **Android app**, and enter:
   - Package name: `com.closetanything.app`. This is the app's id. The code's own packages begin with `com.kokouliss.closetanything`, which Firebase and Google Play never see.
   - SHA-1: `5E:BF:9C:15:BD:EF:A2:D2:88:F0:B2:39:01:8C:A5:5A:48:5E:2A:E8`. The console calls this field optional, but Google sign-in does not work without it. To add it later, open **Project settings > Your apps**, pick the Android app and press **Add fingerprint**.
6. Download `google-services.json` and put it in the `app` folder, so the file is `app/google-services.json`. Do this after step 2, because the file must contain the Google sign-in client id. The file is ignored by git on purpose.
7. For the GitHub builds, add the same file as a repository secret named `GOOGLE_SERVICES_JSON` (its whole text) under **Settings → Secrets and variables → Actions**.

The SHA-1 belongs to the debug key in `app/debug.keystore`, which is committed so that every machine builds an app Google sign-in accepts. It is the same key as in List Anything and Shelf Anything. A release build signed with another key needs that key's SHA-1 added in step 5 as well.

If you choose a Google account and land back on the sign-in screen, the SHA-1 is missing or belongs to another key. Add it as described in step 5 and try again after a few minutes. The app does not need to be rebuilt.

### Invite links

The invite link and the QR code point at `https://closet-anything.web.app/join/<code>`. Scanned from inside the app, the QR code joins right away. For the link to open the app when tapped in a chat or scanned with the phone's camera, a site at that host has to vouch for the app, as List Anything's `firebase/hosting` does: a Firebase Hosting site with `.well-known/assetlinks.json` for the package `com.closetanything.app` and the signing key's SHA-256. If your Firebase project gets another hosting domain, change the host in `InviteCode` (core/domain) and in `app/src/main/AndroidManifest.xml` together.

## Download

Every pull request and every merge to `main` builds the app and puts it on the [Releases](https://github.com/Kokouliss/Closet-Anything/releases) page. Open the page on an Android phone (Android 9 or newer), download the `.apk` and open it to install, allowing installs from the browser when Android asks.

- While a pull request is open it has a pre-release named **PR #number**, replaced each time the pull request changes.
- When it is merged, that pre-release goes away and a numbered release (`v1.0.<build>`) takes its place. The [latest release](https://github.com/Kokouliss/Closet-Anything/releases/latest) is always the newest merged build.

Every build has a higher build number than the one before and the same signing key, so it installs over the one you have. The build number is also the app's version, so a crash report in the Firebase console (Crashlytics) names the build it came from.

Until the signing key below is set up, downloads are signed with the shared debug key, which is fine for trying the app out but not for the Play Store.

## Signing key (once, before the Play Store)

Downloads are signed with the shared debug key from `app/debug.keystore`, which anyone can read. For the Play Store, and so that nobody else can build an "update" that installs over the app, the builds on `main` need a key of your own. The AnyKind apps share one upload key (List Anything's), so there is nothing new to make:

1. In the GitHub repository go to **Settings → Secrets and variables → Actions** and add the same four repository secrets as in List Anything: `RELEASE_KEYSTORE_BASE64` (the keystore file as text: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("list-anything.keystore"))` in PowerShell), `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD`. From the next merge to `main` on, the release page carries the optimized release build signed with this key and `closet-anything-1.0.<build>.aab`, the file you upload to Google Play. Pull requests keep building the debug app.
2. Print the key's fingerprints with `keytool -list -v -keystore list-anything.keystore -alias <the alias>`. Add the **SHA-1** in the Firebase console under Project settings → Your apps → `com.closetanything.app` → Add fingerprint, or Google sign-in refuses the new build.
3. After the first upload to Google Play, open **Test and release → App integrity → App signing** in the Play Console and add **that** key's SHA-1 to Firebase in the same way. Google signs what people install from the Play Store with its own key, so without it Google sign-in works in the downloads and fails in the store copy.
4. An app signed with a new key does not install over the old one: remove the debug-signed copy once and install the new download.

Keep the keystore file and both passwords somewhere safe, such as a password manager. Without them the app can never be updated on the Play Store again. `store/PLAY-STORE.md` has the whole road to the store, and `store/` the listing texts and graphics.

## Build and run

Open the folder in a recent Android Studio and press **Run**, or build from a terminal with JDK 17 or newer:

```
./gradlew :app:assembleDebug
```

The app is then at `app/build/outputs/apk/debug/app-debug.apk`. It needs Android 9 or newer.

A build without `app/google-services.json` still works, but only shows a "Setup needed" screen.

## Tests

```
./gradlew test
```

The unit tests cover search and filters, lists, labels, the trash, the CSV export, the palette's contrast, the log, the photo sizing, the sign-in error handling, and that English and Greek hold the same texts.

Every screen is also drawn to a picture, in light, dark and Greek, and the pictures are kept in `feature/*/src/test/screenshots`. They are drawings of the real screens with sample data, made without a phone:

```
./gradlew verifyRoborazziDebug   # compare the screens with their pictures
./gradlew recordRoborazziDebug   # draw the pictures again after a change that is meant to be seen
```

The Firestore security rules have their own tests, which run against the local Firestore emulator (Node 20 and Java 21 or newer):

```
cd firebase && npm install && npm test
```

Every pull request runs all of these, and lint.

## How it is built

Kotlin and Jetpack Compose, with Hilt, Navigation 3 and Firebase (Auth and Firestore), laid out like List Anything and Shelf Anything:

| Module | What it holds |
| --- | --- |
| `app` | Start-up, sign-in gate, navigation |
| `feature/auth` | Sign-in screen (Google, email and password), Settings, Help, What's new and Logs |
| `feature/household` | Households and invites, rooms and spaces, things and boxes, photos, search, lists, labels, trash |
| `core/domain` | Models and repository interfaces, plain Kotlin |
| `core/data` | Firebase implementations of the repositories, photo compression |
| `core/ui` | Theme, icons and shared components |
| `build-logic` | Gradle convention plugins |
| `firebase` | Firestore security rules and their tests |

The look: the AnyKind family's ink and paper neutrals, with the green of the app's own piece (the triangle, `#5E7A33`) as the lead colour, Literata for headings and Inter for text. The colours live in `core/domain/.../design/Palette.kt`, and a unit test checks every text and background pair for contrast (WCAG AA). Whatever the app decides (what matches a search, what is lent too long, how a list walks the house) is a plain function in `core/domain` with a unit test.

## Known limits

- Nothing in this version has been tried on a phone yet: the camera, the label scanner, printing, Google sign-in and sync between two phones.
- Photos are stored inside Firestore, shrunk to at most 1280 pixels, so the project needs no billing account. Move them to Firebase Storage if full-size photos are wanted.
- Deleting a household deletes what is inside it from the phone that asks, so a phone that is offline only deletes what it has in its cache. A Cloud Function (which needs a billing account) would finish the job on the server. The same holds for emptying the Trash after 30 days: a phone does it when it opens the household.
- A thing lent long ago shows on the first page; there is no notification for it.
- A list holds 300 things at most.
- A box cannot be put inside another box.
- A label opens the app only when it is scanned from inside the app, or on a phone that has the app installed (the link starts with `closetanything://`).
- Invite links open in the browser until the hosting site described above is deployed; the code and the in-app QR scan work without it.
- Settings has no privacy page yet: the row appears once the page exists on anykind-apps.com and its address is set in the app.
