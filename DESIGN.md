# Closet Anything: the design

The look and the rules of this app. The AnyKind guides give the family's rules; this file gives this app's answers. Each value says whose call it was: **Panos** (his words or his files) or **Claude** (chosen while building, on 30 December 2026). Claude's calls are defaults: change one here and in the code, and nothing else moves.

## The object

A chest of drawers, the white container in the app's icon. (Panos, his icon file.)

Three details tell it, and only on the surfaces where the work happens (Claude):

1. **Drawer fronts.** A space is a wide front with a knob on the left. A room is a chest: its fronts stacked under the room's name.
2. **Two feet** under each chest.
3. **A label card** on a box, the way a box on a shelf carries a label.

Nothing else is drawn: no wood grain, no shadows of furniture, no handles on buttons.

## Colour

The values live in `core/domain/.../design/Palette.kt`. A unit test checks every text pair (4.5 to 1) and every control edge (3 to 1). Android's wallpaper colours are off.

| Role | Day | Night | Whose call |
| --- | --- | --- | --- |
| Paper | `#F7F7FA` | `#171A21` | Panos, his palette file |
| Ink | `#171A21` | `#F2F3F6` | Panos / Claude |
| Lead, a fill under white text | `#5E7A33` | `#5E7A33` | Panos |
| Lead as text | `#4C6628` | `#A3C272` | Claude, so that it reads at 4.5 to 1 |
| Delete | `#B4472E` | `#CE8675` | Claude, the family red |

- The lead green is a signal, not a wash: the main button, the tick, the earned mark. One action has one fill, so every main button and every floating button is the same green with white text.
- The six piece colours mark the people of a household, as shapes beside a name. They are never text and never the only sign: the name is always there too.
- Delete is red and always has a word or an icon with it.

## Type

Literata for headings and Inter for body text, both shipped whole with the app (they have Greek), with their licences in `core/ui/licenses`. Numbers that change use tabular figures. (The family's pair.)

## Shape and space

Corners of 6, 8, 12, 16 and 24 dp, the icon tile's own roundness scaled down. Content stops at 840 dp on wide screens. (Claude)

## Motion and touch

- 150 ms for small changes, 250 ms for pages and sheets, and 1 second for one loop of the loader. (The family's numbers; the 1 second is Panos's.)
- The loader is the icon coming alive: the chest stands still and the six knobs arrive one after the other. A fresh start plays one full loop.
- Every motion has a still version for phones with animations switched off.
- A light haptic answers a tick on a list.

## Words

The voice is the person who knows where everything is, answering from the next room: short, located, sure. "Top shelf, in the blue box." It never says "item", "asset" or "inventory" on a screen. (Claude)

Both languages are written by hand, and a test checks that they hold the same keys.

| English | Greek |
| --- | --- |
| household | νοικοκυριό |
| room | δωμάτιο |
| space | θέση |
| box | κουτί |
| things | πράγματα |
| list | λίστα |
| Trash | Κάδος |
| Lend, Lent out, It's back | Δάνεισμα, Δανεισμένα, Γύρισε |
| Summer, Winter | Καλοκαιρινά, Χειμωνιάτικα |
| Label (the printed one) | Ετικέτα |
| tags | λέξεις-κλειδιά |

## Rules

- **Undo, not "Are you sure?".** A delete happens and offers Undo; a deleted thing waits 30 days in the Trash. The app asks first only where nothing can be undone: deleting a space, deleting for good, signing out, deleting the account, clearing the log, and leaving or deleting a household.
- **No empty page is blank:** a small drawing of an open drawer, one line, and the one button that fills the page.
- **A top bar holds three buttons at most.** The rest go in the menu, and a menu entry shows only when it can do something.
- **A filter chip shows only when it can narrow something.**
- **Repeated buttons say what they act on** to a screen reader ("Add a space in Hall").
- **Settings** follows the family order and ends with the AnyKind wordmark. A row that leads nowhere is not shown.
- **Anything that leaves the app carries a version:** a label is `closetanything://l/1/…` and the export is `closet-anything-v1.csv`.

## Removed on purpose

- The teal lead colour of the first version. The app's piece is the green triangle.
- The search page behind an icon. Search is the Things tab.
- The bug icon on the empty log, and icons on empty pages in general. The drawing is the picture.
- "Are you sure?" before deleting a thing, a room or a list.

## Checks

`./gradlew test` runs the unit tests, the contrast test among them. `./gradlew verifyRoborazziDebug` draws every screen and compares it with its picture in `src/test/screenshots` (light, dark and Greek). After a change that is meant to be seen, draw the pictures again with `./gradlew recordRoborazziDebug` and look at them.
