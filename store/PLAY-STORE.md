# Closet Anything on Google Play: the launch guide

Wording of 31 December 2026, written for one person doing this once, in order. The Play Console moves its menus around; when a name below is not where it says, type it into the search box at the top of the Console. Everything to paste is in this folder (`README.md` says which file goes where).

## 0. Verdict

The code is ready for the store once this pull request is merged and the four signing secrets exist. What is not ready sits outside the code, in this order:

1. **Nothing has run on a phone yet.** Camera, label scanner, printing, Google sign-in and sync between two phones were never tried. Try them before the first upload: a version number uploaded is spent, and a closed test of a broken build wastes its 14 days.
2. **The two legal pages do not exist** (`anykind-apps.com/closet-anything-privacy/` and `/closet-delete-account/` answer 404). Play refuses the forms without them.
3. **No signing secrets in this repository**, so `main` still builds a debug app and no bundle.
4. **Two Firebase steps are unconfirmed:** the SHA-1 on the app `com.closetanything.app`, and `firebase deploy` for the rules.
5. **No entry in the Play Console yet.**
6. **A new personal account must run a closed test** with 12 testers for 14 days, then Google reviews for up to 7 days.

Earliest realistic day on the store: about four weeks after the first phone test, if the testers opt in on day one.

## 1. Before the first upload: what cannot be undone

- **The application id is `com.closetanything.app`** (Panos, 30 December 2026). The first upload fixes it forever. Firebase and Play see this id; the code's packages keep `com.kokouliss.closetanything`, which nobody sees.
- **The version code is the GitHub run number** and the version name is `1.0.<run>` from this pull request on. A number uploaded once is used up, even if that upload is thrown away. Never make a release by hand; merge, and let the build count.
- **There are three signing keys,** and Google sign-in fails on whichever one Firebase does not know:
  1. The debug key in `app/debug.keystore`, SHA-1 `5E:BF:9C:15:BD:EF:A2:D2:88:F0:B2:39:01:8C:A5:5A:48:5E:2A:E8`. Pull-request builds and `main` without secrets use it.
  2. The upload key: List Anything's keystore, reused across the family (his words). Section 2.
  3. Play's own app signing key, which Google makes at the first upload (Play App Signing is mandatory for a new app). Section 6 says where to read it.
  Each key's **SHA-1** goes into Firebase: [console.firebase.google.com](https://console.firebase.google.com) → project `closet-anything` → the gear → **Project settings** → **Your apps** → the Android app **com.closetanything.app** → **Add fingerprint**. Add the SHA-256 too while there; invite links will need it when the hosting site exists. No rebuild is needed after adding a fingerprint; wait a few minutes.
- **Check today:** the `google-services.json` in the repository carries the debug SHA-1 only on the old app `com.kokouliss.closetanything`. If the new app shows no fingerprint, add the debug SHA-1 now, or Google sign-in lands back on the sign-in screen.
- **Publish the Firestore rules:** in Android Studio's terminal, `cd firebase` then `firebase deploy` (once before: `npm install -g firebase-tools` and `firebase login`). Until then the app cannot write the fields added in December.
- **Try the app on the phone:** uninstall any copy with the old id, install the newest build from the [Releases page](https://github.com/Kokouliss/Closet-Anything/releases/latest), then: Continue with Google; Continue with email; Take photo and Choose photo on a thing; Label on a space, then Scan a label from the first page; print a label; invite a second phone by code and watch a thing appear on both. Report what fails before anything goes to Play.

## 2. The signed bundle

1. **Add the four secrets** to this repository: GitHub → **Settings → Secrets and variables → Actions → New repository secret**, the same four as in list-anything: `RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`. GitHub never shows a secret's value again, so the values come from where you keep the keystore and its passwords, not from the other repository. The file as text, in PowerShell:
   ```
   [Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\path\to\list-anything.keystore")) | Set-Clipboard
   ```
   then paste the clipboard into `RELEASE_KEYSTORE_BASE64`. The alias is the one inside that keystore (`list-anything` if it was made as its README says).
2. **Merge this pull request.** The next build of `main` puts `closet-anything-1.0.<run>.apk` (signed with the upload key) and **`closet-anything-1.0.<run>.aab`** on the release page. The `.aab` is the file Play takes. If the release page shows no `.aab`, a secret is missing or wrong: the build then falls back to the debug app without failing.
3. **Put the upload key's fingerprints into Firebase** (section 1). Print them with keytool, which Android Studio brings along:
   ```
   & "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -list -v -keystore "C:\path\to\list-anything.keystore" -alias list-anything
   ```
4. **Check what signed the build:** `keytool -printcert -jarfile closet-anything-1.0.<run>.apk` must show the same SHA-1.
5. **Phones with a debug-signed copy** cannot update to the new one: remove the app once and install the new download. The data is in the account, so nothing is lost.

## 3. Legal pages on anykind-apps.com and the privacy link

1. Make two pages in WordPress, cloned from Shelf Anything's (`/shelf-anything-privacy/`, `/shelf-delete-account/`): **`/closet-anything-privacy/`** and **`/closet-delete-account/`**. Each is one HTML widget: English first, the Greek below under the anchor `#el`, and an "Ελληνικά" link at the top that jumps to it. The texts are `legal/privacy-policy.md` and `legal/delete-account.md`; they were written from the code as it is today. I can put them on the site through its connector on your word.
2. When both pages answer, tell me: one line in `feature/auth/.../About.kt` (`PRIVACY_URL`) turns on the Privacy policy row in Settings. The app opens the `#el` half when it shows Greek.
3. The app's own page, [anykind-apps.com/apps/closet-anything/](https://anykind-apps.com/apps/closet-anything/), exists already; Share the app sends it. After launch, give it the Play link.
4. Both addresses go into the Play Console: the privacy page under **App content → Privacy policy**, the delete page under **App content → Data safety → Data deletion**. Play fetches them, so they must be live first.

## 4. Play Console: create the app and fill App content

1. [play.google.com/console](https://play.google.com/console) → **All apps** → **Create app**. App name `Closet Anything`; default language **English (United Kingdom)**; **App**; **Free** (a free app can never become paid; a paid plan later would be an in-app subscription, which stays possible); tick the two declarations; **Create app**.
2. The **Dashboard** lists "Set up your app" with one card per form. The answers are in `forms/app-content.md` and `forms/data-safety.md`. In short:
   - **App access:** restricted; one instruction set with a reviewer account. Make that account first: Firebase → **Authentication → Users → Add user** (or sign up in the app with a mailbox you own), sign in with it once, make a household "Review home" with a few rooms, things and a list.
   - **Ads:** No.
   - **Content rating:** the questionnaire, category "Utility, Productivity, Communication, or Other", No to everything except "users can interact or exchange content" (members of a household, invited only). Expect the lowest rating.
   - **Target audience:** 18 and over (Claude's call; add 13-17 if teenagers will be members on their own phones).
   - **News, COVID-19, Government, Financial features, Health:** No / none.
   - **Data safety:** the four steps, from `forms/data-safety.md`. Nothing is shared; everything is encrypted in transit; deletion in the app and by email.
   - **Privacy policy:** the page from section 3.
   - **Advertising ID:** No.
   - **App category and contact details:** House & Home (Claude's call), email info@anykind-apps.com, website https://anykind-apps.com.
3. Each card turns green when saved. A yellow one blocks the first release.

## 5. The store listing

1. **Grow users → Store presence → Main store listing.** Paste the title, the short description and the full description from `listing/en.md`. Upload `graphics/icon-512.png`, `graphics/feature-graphic-en.png`, then the six phone screenshots from `graphics/phone/en/` in their numbered order, and give each its line from `listing/alt-text.md`. Tablet screenshots are optional; without them Play may label the app as made for phones on tablets, which is true.
2. **Manage translations → Add translations → Greek (el-GR)**, then paste `listing/el.md`, upload `feature-graphic-el.png` and `graphics/phone/el/`, with the Greek alt text.
3. **Known wart:** the Greek screenshots show Greek buttons but the sample things are in English (Bedroom, Drill), because the drawn screens have one set of sample data. Redrawing them with Greek sample data is a small separate pull request; say so if you want it before the store opens.
4. The pictures follow Google's guide: no Play badges, no "Best", "#1", "Free" or time-limited words, nothing important near the edges. They follow the family's style: a flat field of the app's green, a white Literata headline (white on this green reads at 4.9 to 1), tilted app cards, no drawn phone.
5. **Save.** Play checks the sizes and counts on the spot.

## 6. Internal test, closed test for 14 days, then production

1. **Internal testing** (minutes, no review): **Test and release → Testing → Internal testing**. On **Testers**, create an email list "Family" with your addresses and save. On **Releases**, **Create new release**; under App integrity accept the **Google-generated key** (Play App Signing); upload `closet-anything-1.0.<run>.aab`; keep the release name; paste the block from `listing/release-notes.md`; **Next**, **Save**, **Review release**, **Start rollout to Internal testing**. Copy the **Join on the web** link from the Testers tab; each tester opens it, accepts, then installs from Play.
2. **Right after the first upload:** **Test and release → App integrity → App signing**, copy the **SHA-1 of the app signing key certificate** (and the SHA-256) into Firebase as in section 1. Without it Google sign-in works in the GitHub download and fails in the Play copy, and only there.
3. Remove the GitHub copy from the phone before installing the Play copy: two signers, Android refuses to update one with the other. Then try Google sign-in in the Play copy.
4. **Closed testing:** **Testing → Closed testing**, the default **Alpha** track. **Testers:** an email list with at least 12 Google accounts (family, friends, colleagues; each opens the opt-in link, accepts and installs). **Create new release** → **Add from library** picks the bundle already uploaded → **Review and roll out**. A closed-test release goes through Google's review first (hours to a few days).
5. **The 14 days** count only while at least 12 testers stay opted in without a break; one who opts out and back in starts over. Keep 14 or 15 people in the list, and start asking them now: the 14 days cannot be shortened.
6. **Apply for production:** after the 14 days the Dashboard shows the button. Three short forms: about the closed test (who tested, what they said), about the app, about readiness. Answer plainly. Google usually answers within 7 days.
7. **Production:** **Test and release → Production → Create new release → Add from library** → **Countries / regions: Add countries** (all, or Greece and Cyprus first) → **Review release** → **Start rollout to Production** at 100 %. The first production review takes up to 7 days, sometimes more. The listing appears a few hours after approval. Meanwhile, read **Pre-launch report**: Play runs the app on its own devices after every upload and lists crashes and accessibility findings.

## 7. After launch

- **Updates:** every merge to `main` makes a higher number; upload the new `.aab` to Internal testing first, try it, then promote the same release to Production. Release notes stay under 500 characters per language, from the What's new list in the app. An old build left active in a forgotten track can block a release: keep the tracks tidy.
- **Play copies and GitHub copies cannot update each other.** Family on Play stays on Play.
- **Target API:** Play requires Android 16 (API 36) for new apps and updates by 31 August 2026; the app targets API 37. Every summer, raise `targetSdk` to the newest Android before 31 August.
- **Trader declaration:** Play Console → **Account details**. Existing accounts must declare trader or non-trader status by **1 February 2027**, or updates get blocked. From **1 March 2027** a personal account that is a trader shows its address and phone number on every listing, worldwide. A free app with no ads and no purchases can honestly be non-trader; the day ads or a subscription reach any app of the account, that changes for the whole account. Check Google's current wording when the time comes.
- **Data forms follow the code.** When a feature changes what the app keeps, three things change in the same pull request: the privacy page, the Data safety form and the content rating answers.
- **Firebase on the free plan:** photos live inside Firestore and count toward its 1 GiB; watch **Usage** in the Firebase console as households grow.
- The rating ask inside the app shows only in Play copies, two weeks in, three times at most; the in-app Delete account and the delete page must keep working, Play checks both.

## 8. The steps only Panos can do, in order

1. Install the newest GitHub build on the phone and try the five untried things (section 1). Say what fails.
2. Firebase: add the debug SHA-1 to `com.closetanything.app` if it is missing; run `firebase deploy` in `firebase/`.
3. GitHub: add the four signing secrets; merge this pull request; confirm `closet-anything-1.0.<run>.aab` on the release page.
4. Firebase: add the upload key's SHA-1 and SHA-256.
5. Site: publish the two legal pages, or say "publish" and I do it; then I set `PRIVACY_URL`.
6. Play Console: create the app; fill App content from `forms/`; fill the listing from `listing/` and `graphics/`, English then Greek.
7. Internal testing: upload the bundle; add the Play app signing key's SHA-1 to Firebase; install from Play; sign in with Google.
8. Closed testing: 12 or more testers opted in for 14 days; then Apply for production.
9. Production rollout; then the Play link on the app's page at anykind-apps.com.
10. By 1 February 2027: the trader declaration for the account.

## Sources

- [Google Play: closed testing requirements for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Google Play: target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
- [Google Play: trader status and the 2027 dates](https://support.google.com/googleplay/android-developer/answer/17594752?hl=en)
- [Google Play: preview assets (icon, feature graphic, screenshots)](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)
- [Google Play: the Data safety form](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)
