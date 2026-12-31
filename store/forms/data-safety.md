# Data safety form, from the code

**`data-safety.csv` beside this file is the whole form, filled:** Play Console → App content → Data safety → Import from CSV. It was made from Play's own export of 31 December 2026 (782 rows) with every answer below; the import overwrites what the form holds.

Wording of 31 December 2026, for the app as merged on `main` that day. Every answer below comes from what the code does: `core/data` (Firebase Auth, Firestore, Crashlytics), `feature/household` (photos through Android's own camera and picker, the Google Play services code scanner) and `feature/auth` (the log, Write to us). When a feature changes what the app keeps, change this file, `legal/privacy-policy.md` and the content rating answers in the same pull request.

## Overview questions

| Question | Answer | Why |
| --- | --- | --- |
| Does your app collect or share any of the required user data types? | Yes | An account and the household's content are stored in Firebase. |
| Is all of the user data collected by your app encrypted in transit? | Yes | Firebase talks over TLS only. |
| Do you provide a way for users to request that their data is deleted? | Yes | Delete account in Settings, plus the email on the delete-account page. |
| Does your app allow users to create an account? | Yes | Google or email and password. |
| Can users delete their account in the app? | Yes | Settings → Delete account. Web page: https://anykind-apps.com/closet-delete-account/ |
| Can users request deletion of some data without deleting the account? | Yes | Any thing, room, space, list or photo can be deleted in the app; the email works too. |
| Has your app been independently validated against a global security standard? | No | |

## Data types

Nothing is **shared**: Firebase (Google) processes the data for the app under Google's terms, which Play counts as a service provider, not as sharing. Nothing is processed ephemerally. "Required" means the person cannot switch the collection off.

| Category | Data type | Collected | Shared | Required or optional | Purposes | From where in the code |
| --- | --- | --- | --- | --- | --- | --- |
| Personal info | Name | Yes | No | Required | App functionality, Account management | The display name from Google or typed at sign-up; shown to the other members of a household (`members{uid:{name}}`). |
| Personal info | Email address | Yes | No | Required | Account management, App functionality | The sign-in email (Firebase Auth). The email addresses a person invites to a household are stored on the household (`invitedEmails`). Write to us opens the person's own mail app and sends nothing to a server. |
| Personal info | User IDs | Yes | No | Required | Account management, App functionality | The Firebase account id, as owner and member ids. |
| Photos and videos | Photos | Yes | No | Optional | App functionality | A thing's photo, shrunk on the phone and stored in Firestore under the thing. A thing can have no photo. Videos: no. |
| App activity | Other user-generated content | Yes | No | Required | App functionality | Names, notes, tags, quantities, seasons and owners of things; rooms, spaces, boxes, lists; the name typed for whoever has a lent thing; the household's name. |
| App info and performance | Crash logs | Yes | No | Required | Analytics | Firebase Crashlytics: a stack trace, the phone model, the Android version, the build number. Kept 90 days by Crashlytics. |
| Device or other IDs | Device or other IDs | Yes | No | Required | Analytics | The Firebase installation id that Crashlytics attaches to a report. No advertising id. |

**Not collected:** location, contacts, financial info, health, messages, audio, files and documents, calendar, web browsing history, app interactions, in-app search history (search runs on the phone and sends nothing), installed apps, videos. The app asks for no permission beyond the internet (and the network state); photos come through Android's own camera and photo picker, and QR codes through the Google Play services scanner, which runs the camera itself and hands the app only the text of the code.

**Advertising ID declaration (a separate card):** No, the app does not use the advertising ID. It has no ads and no Firebase Analytics, only Crashlytics.

## Content rating, where it touches data

In the IARC questionnaire (category "Utility, Productivity, Communication, or Other"): the app lets people exchange content, but only with members of a household they were invited to (names, things, notes and photos). It shares no location, sells nothing, shows no ads and sends no personal information to third parties.
