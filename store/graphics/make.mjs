// Draws the Google Play graphics from the drawn screens in feature/*/src/test/screenshots, in the
// AnyKind store style: a flat field of the app's own green, a white Literata headline, one tilted
// app card, no drawn phone. Run from this folder with Node 20 or newer after `npm install playwright`
// once (or NODE_PATH pointing at a Playwright install): `node make.mjs`. It writes icon-512.png,
// feature-graphic-<lang>.png and phone/<lang>/NN-<name>.png, all without transparency as Play asks.
// Redraw after a screen that shows here changes (recordRoborazziDebug), or after a text changes below.
import { createRequire } from 'node:module';
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { resolve } from 'node:path';
const { chromium } = createRequire(import.meta.url)('playwright');

const root = resolve(import.meta.dirname, '../..');
const GREEN = '#5E7A33'; // Palette.LEAD: white on it reads at 4.9 to 1
const font = (f) => `file://${root}/core/ui/src/main/res/font/${f}`;
const shot = (module, name, variant) =>
  `file://${root}/feature/${module}/src/test/screenshots/com.kokouliss.closetanything.feature.${module}.${name}.${variant}.png`;

const CSS = `
  @font-face { font-family: Literata; src: url("${font('core_ui_literata_semibold.ttf')}"); font-weight: 600; }
  @font-face { font-family: Inter; src: url("${font('core_ui_inter_regular.ttf')}"); font-weight: 400; }
  @font-face { font-family: Inter; src: url("${font('core_ui_inter_medium.ttf')}"); font-weight: 500; }
  html, body { margin: 0; background: ${GREEN}; color: #fff; -webkit-font-smoothing: antialiased; }
  .page { position: relative; overflow: hidden; background: ${GREEN}; }
  h1 { font: 600 88px/1.08 Literata, serif; margin: 0; letter-spacing: -0.01em; }
  p { font: 400 40px/1.3 Inter, sans-serif; margin: 22px 0 0; }
  .card { position: absolute; border-radius: 40px; box-shadow: 0 36px 72px rgba(23,26,33,.38), 0 6px 16px rgba(23,26,33,.22); overflow: hidden; background: #171A21; }
  .card img { display: block; width: 100%; height: auto; }
`;

/** One phone screenshot, 1080 by 1920: the words at the top, the screen as a tilted card below them. */
const phone = (title, body, img) => `<!doctype html><html><head><meta charset="utf-8"><style>${CSS}
  .page { width: 1080px; height: 1920px; }
  .words { position: absolute; left: 84px; right: 84px; top: 96px; }
  .card { width: 820px; left: 130px; top: 560px; transform: rotate(-5deg); transform-origin: 50% 0; }
</style></head><body><div class="page">
  <div class="words"><h1>${title}</h1><p>${body}</p></div>
  <div class="card"><img src="${img}"></div>
</div></body></html>`;

/** The feature graphic, 1024 by 500: the words on the left, three cards fanned out on the right. */
const feature = (title, body, imgs) => `<!doctype html><html><head><meta charset="utf-8"><style>${CSS}
  .page { width: 1024px; height: 500px; }
  .words { position: absolute; left: 56px; top: 120px; width: 440px; }
  h1 { font-size: 60px; } p { font-size: 25px; margin-top: 18px; }
  .card { width: 236px; border-radius: 22px; transform: rotate(-8deg); transform-origin: 50% 0; box-shadow: 0 20px 40px rgba(23,26,33,.38), 0 4px 10px rgba(23,26,33,.22); }
</style></head><body><div class="page">
  <div class="words"><h1>${title}</h1><p>${body}</p></div>
  ${imgs.map((src, i) => `<div class="card" style="left:${536 + i * 124}px; top:${64 + i * 26}px"><img src="${src}"></div>`).join('')}
</div></body></html>`;

// The six screens per language, in the order of the three moments: put in, find, be told, nothing lost.
// Alt text for Play (under 140 characters) is in ../listing/alt-text.md, one line per picture below.
const SCREENS = {
  en: [
    ['rooms', 'Every room, drawer by drawer', 'Each room is a chest of drawers. Each space in it is a drawer: Wardrobe, Top shelf, Under the bed.', shot('household', 'HouseholdScreenKt.HouseholdScreenPreview', 'Light')],
    ['things', 'Where is my…?', 'Type a few letters. Every result says its room, its space and its box, and what matched.', shot('household', 'HouseholdScreenKt.HouseholdThingsPreview', 'Light')],
    ['thing', 'A photo, a name, and who has it', 'Lend a thing with one tap. The first page says when something has been away for over a month.', shot('household', 'ThingScreenKt.ThingScreenPreview', 'Light')],
    ['list', 'Lists that walk the house', 'A trip, a change of season or a clear-out: room by room, ticked as you take each thing.', shot('household', 'ListScreenKt.ListScreenPreview', 'Light')],
    ['boxes', 'Boxes, with labels to print', 'A box holds things and carries a QR label. Scan the label and the app shows what is inside.', shot('household', 'SpaceScreenKt.SpaceScreenPreview', 'Light')],
    ['trash', 'Nothing is lost', 'Undo after every delete. Deleted things wait 30 days in the Trash. Everything works offline.', shot('household', 'TrashScreenKt.TrashScreenPreview', 'Light')],
  ],
  el: [
    ['rooms', 'Κάθε δωμάτιο, συρτάρι συρτάρι', 'Κάθε δωμάτιο είναι μια συρταριέρα. Κάθε θέση του είναι ένα συρτάρι: ντουλάπα, πάνω ράφι, κάτω από το κρεβάτι.', shot('household', 'HouseholdScreenKt.HouseholdScreenPreview', 'el')],
    ['things', 'Πού είναι το…;', 'Γράψε λίγα γράμματα. Κάθε αποτέλεσμα λέει το δωμάτιο, τη θέση και το κουτί του, και τι ταίριαξε.', shot('household', 'HouseholdScreenKt.HouseholdThingsPreview', 'el')],
    ['thing', 'Μια φωτογραφία, ένα όνομα, και ποιος το έχει', 'Δάνεισε κάτι με ένα πάτημα. Η πρώτη σελίδα λέει πότε κάτι λείπει πάνω από μήνα.', shot('household', 'ThingScreenKt.ThingScreenPreview', 'el')],
    ['list', 'Λίστες που περπατούν το σπίτι', 'Ένα ταξίδι, η αλλαγή εποχής ή ένα ξεκαθάρισμα: δωμάτιο δωμάτιο, με τικ καθώς παίρνεις κάθε πράγμα.', shot('household', 'ListScreenKt.ListScreenPreview', 'el')],
    ['boxes', 'Κουτιά, με ετικέτες για εκτύπωση', 'Ένα κουτί χωράει πράγματα και έχει ετικέτα QR. Σάρωσέ τη και η εφαρμογή δείχνει τι έχει μέσα.', shot('household', 'SpaceScreenKt.SpaceScreenPreview', 'el')],
    ['trash', 'Τίποτα δεν χάνεται', 'Αναίρεση μετά από κάθε διαγραφή. Τα διαγραμμένα περιμένουν 30 μέρες στον Κάδο. Όλα δουλεύουν και χωρίς σήμα.', shot('household', 'TrashScreenKt.TrashScreenPreview', 'el')],
  ],
};
const FEATURE = {
  en: ['Where everything is.', 'Clothes, shoes, jewellery and everything else in the house: which room, which space, which box.'],
  el: ['Πού είναι το καθετί.', 'Ρούχα, παπούτσια, κοσμήματα και όλα τα άλλα του σπιτιού: σε ποιο δωμάτιο, σε ποια θέση, σε ποιο κουτί.'],
};

const browser = await chromium.launch();
const page = await browser.newPage({ deviceScaleFactor: 1 });
async function draw(html, width, height, out) {
  const file = resolve(import.meta.dirname, 'out.html');
  writeFileSync(file, html);
  await page.setViewportSize({ width, height });
  await page.goto(`file://${file}`);
  await page.evaluate(() => document.fonts.ready);
  await page.screenshot({ path: out, clip: { x: 0, y: 0, width, height } });
  console.log('drew', out.replace(import.meta.dirname + '/', ''));
}
for (const lang of Object.keys(SCREENS)) {
  mkdirSync(resolve(import.meta.dirname, 'phone', lang), { recursive: true });
  const [title, body] = FEATURE[lang];
  await draw(feature(title, body, SCREENS[lang].slice(0, 3).map((s) => s[3])), 1024, 500, resolve(import.meta.dirname, `feature-graphic-${lang}.png`));
  for (const [i, [name, h, p, img]] of SCREENS[lang].entries()) {
    await draw(phone(h, p, img), 1080, 1920, resolve(import.meta.dirname, 'phone', lang, `0${i + 1}-${name}.png`));
  }
}
// The store icon: the app's own icon with the ink running to the square corners, 512 px.
const svg = readFileSync(resolve(import.meta.dirname, 'closet-icon.svg'), 'utf8').replace('rx="24"', 'rx="0"').replace('width="1024" height="1024"', 'width="512" height="512"');
await page.setViewportSize({ width: 512, height: 512 });
await page.setContent(`<html><body style="margin:0">${svg}</body></html>`);
await page.screenshot({ path: resolve(import.meta.dirname, 'icon-512.png'), clip: { x: 0, y: 0, width: 512, height: 512 } });
console.log('drew icon-512.png');
await browser.close();
