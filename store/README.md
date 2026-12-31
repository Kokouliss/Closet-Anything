# Closet Anything on Google Play

Everything the store listing needs, so that the upload is a copy-and-paste job. `PLAY-STORE.md` is the road, step by step. The rest is what goes into each form:

| Folder | What is in it | Where it goes in the Play Console |
| --- | --- | --- |
| `listing/en.md`, `listing/el.md` | Title, short description and full description, with their character limits | Grow users → Store presence → Main store listing (English), and Manage translations → Greek |
| `listing/alt-text.md` | One line under 140 characters for every picture, in both languages | The alt text field beside each uploaded picture |
| `listing/release-notes.md` | What's new for the first release, in Play's tagged block | Every release, in the "Release notes" box |
| `graphics/icon-512.png` | The app icon, 512 by 512, the ink to the square corners | App icon |
| `graphics/feature-graphic-en.png`, `-el.png` | 1024 by 500 | Feature graphic (English), and the Greek one under the Greek translation |
| `graphics/phone/en/*.png`, `phone/el/*.png` | Six phone screenshots per language, 1080 by 1920 | Phone screenshots |
| `forms/data-safety.md` | Every answer of the Data safety form, taken from the code | Monitor and improve → Policy and programs → App content → Data safety |
| `forms/data-safety.csv` | The same answers in Play's import format | App content → Data safety → Import from CSV |
| `forms/app-content.md` | The other App content answers: access for reviewers, ads, content rating, target audience, category, contact | App content, one card each |
| `legal/privacy-policy.md`, `legal/delete-account.md` | The two pages for anykind-apps.com, English first and Greek below | The site, then the Privacy policy and Data deletion fields of App content |

`graphics/make.mjs` draws every picture again from the drawn screens in `feature/*/src/test/screenshots` (`node make.mjs` after `npm install playwright` once). Redraw after a screen that shows there changes. The screens are drawings with sample data, not photos of a running phone.

When a feature changes what the app keeps, three things change in the same pull request: the privacy page, `forms/data-safety.md` and the content rating answers. Then publish the page and resubmit the form.
