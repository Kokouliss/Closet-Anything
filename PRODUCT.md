# Closet Anything: the product

Where everything is. This file answers the questions the AnyKind guides ask of every app. Each answer says whose call it was: **Panos** (his words or his files) or **Claude** (chosen while building, on 30 December 2026, and his to overrule).

## Who it is for

The one person at home who gets asked "where is my…?". They know where things are today because they put them there; the app is so that everyone else can find out without asking, and so that they can still find out in two years. (Claude)

It replaces five things people use today: a wardrobe app, a home inventory app, a marker on the lid of a box, a note on the phone, and the family chat. (Claude)

## The three moments

Every feature is judged against these. (The three moments are the family's; the wording for this app is Claude's.)

1. **Put a thing in, in seconds.** A photo, a name, Save. "Save and add another" keeps the form open in the same space, and names of rooms and spaces are one tap away.
2. **Be told at the right time.** A thing lent for over a month shows on the first page. Things carry a season, so the swap in spring and autumn is one filter and one list.
3. **Nothing is lost.** Undo after every delete, a Trash that keeps things for 30 days, and everything works without a signal.

## The moment the app cheers

The last thing on a list is ticked: the app's own chest of drawers gets its six knobs, once, and says "That's all of it." (Claude)

## What it does

| Part | What a person gets |
| --- | --- |
| Rooms | The home drawn as chests of drawers: each room is a chest, each space a drawer front. |
| Things | Search over names, notes and tags that says what matched, with filters by person, season and Lent out. |
| Lists | A list for a trip, a change of season or a clear-out. It walks the house room by room and is ticked as things are taken. It can be shared as text. |
| A thing | Photo, name, note, how many, tags, whose it is, its season, and Lend with "It's back". |
| Boxes | A box is a thing that holds things. Move the box and its contents move along. |
| Labels | A page to print or share for a space or a box, with a QR code. Scan a label and the app opens what is inside. |
| Trash | Deleted things wait 30 days. Restore puts one back, and asks where if its place is gone. |
| Export | Everything as a CSV file, for an insurance list or a spreadsheet. |
| Households | Shared by code, QR, link or email. Each member gets one of the six shapes as their mark. |

## Uses beyond clothes

Tools and the garage. Christmas decorations and camping gear. A house move, with a label on every box. Children's outgrown clothes, by size in the note and by season. (Claude)

## The family's opening questions

| Question | Answer | Whose call |
| --- | --- | --- |
| Phones | Android, in Kotlin and Compose. The models and decisions are in a pure Kotlin module, so they can move later. | Claude, the family default |
| The object | A chest of drawers, from the app's icon. | Panos, his icon file |
| Lead colour | The green of the triangle, `#5E7A33`. | Panos, his palette file |
| Accounts | Its own Firebase project, `closet-anything`. | Panos, 25 November 2026 |
| Audience | Private use first: him, family and friends. | Panos, across the family |
| Application id | `com.closetanything.app`, like Shelf, Vault and Cookbook. It can never change after a Play upload. The code's packages keep the name `com.kokouliss.closetanything`. | Panos, 30 December 2026 |
| Sharing | Shared households with invites. | Panos, 25 November 2026 |

## Offered and not built

So that nothing is offered twice. None of these was refused by Panos; they were left out of this round.

- A notification for things lent long ago. The first page says it instead, because a notification needs a background job and a permission.
- Naming and tagging a thing from its photo with AI. It needs a paid key or a model on the phone that reads Greek.
- Outfits. That is a wardrobe app, and this app is about where things are.
- A box inside a box.
- Moving every ticked thing of a list to one place in a single step.
- A home-screen widget and an app lock.

## Not yet proven

Nothing here ran on a phone. The camera, the label scanner, printing, Google sign-in and sync between two phones were not tried. The pictures in `src/test/screenshots` are drawings of the real screens with sample data.
