# Privacy policy: Closet Anything

**Wording of 31 December 2026.** The public page is https://anykind-apps.com/closet-anything-privacy/, built like Shelf Anything's: one HTML widget, English first, the Greek under the anchor `#el` (the "Ελληνικά" link at the top jumps to it). `PRIVACY_URL` in `feature/auth/.../About.kt` points at it, and the app opens `#el` when it shows Greek. Change this file and the page together, and the date on both. Everything here is what the code does on this date.

---

# Closet Anything privacy policy

[Ελληνικά](#el)

Last updated 31 December 2026. Closet Anything is a home app made by AnyKind: the rooms of a household, the spaces in them, the boxes and the things, each with a photo, so that everyone at home knows where everything is. This page says what the app keeps about you, why, and how to remove it. Questions: info@anykind-apps.com.

### What the app keeps

- **Your account:** your name, email address and an account id, from Google sign-in or from the form when you sign up with email. If you sign up with email, Firebase also keeps your password, only as a scrambled (hashed) value that nobody can read back, and sends you one email to confirm the address, and one more if you ask for a new password.
- **Your households:** the household's name, who its members are (their names and account ids) and the email addresses its owner invited, and everything inside it: rooms, spaces, boxes and things with their names, photos, notes, quantities, tags, whose they are, their season, who has borrowed one and since when, and the lists. Every member of a household sees all of this and can change it. Nobody outside the household sees it. A deleted thing waits 30 days in the Trash, then it is gone. Export as CSV, Share a list and Share a label hand a file or a text to the app you pick, and nothing comes to us.
- **Photos:** taken with the phone's own camera app or picked with Android's photo picker, so the app needs no camera or storage permission. A photo is shrunk on the phone (at most 1280 pixels) and stored with its thing in your household.
- **Labels:** a printed label holds only the ids of your household, the space and the box, which mean nothing outside the app. Scanning one uses the code scanner of Google Play services, which runs the camera; the app gets only the text of the code, never the picture.
- **Crash reports:** the phone model, Android version, the build number and where in the app a crash happened, with an installation id, so it can be fixed.
- **A log on your phone:** the app writes what it did into a text file on your phone: the screens you opened, what you added or moved, your account id and any errors. It never holds your email, your password or any key. It stays on the phone, and nobody gets it unless you share it yourself from Settings > Logs, where you can also clear it. Your settings (the look, the language) stay on the phone too.
- **Write to us:** opens your own email app with a new message to us, with the app's build number and your phone's model already in it, so we know which build you mean.

The app does not use your location, your contacts or an advertising id. It shows no ads and sells nothing about you. If it came from Google Play, it may ask you up to three times, the first two weeks in, to rate it; that opens Google Play and sends nothing.

### Where it is kept, and who sees it

Your account and your households are stored with Google Firebase (Authentication, Firestore and Crashlytics), which processes them for the app under [Google's terms](https://firebase.google.com/support/privacy). Data is encrypted on its way to and from your phone, and Firebase's rules let only the members of a household read or write what is in it. A copy stays on your phone so the app works without a signal and catches up later. Apart from these services, nobody gets your data.

### How long

As long as you keep your account and stay in the household. The Trash keeps a deleted thing for 30 days. Crashlytics deletes crash reports after 90 days. The log and the settings on your phone stay until you clear the log or remove the app. When you leave a household, or delete your account, the things you added stay in that household for the other members; a household with nobody left in it is deleted with everything in it. See the [delete-account page](https://anykind-apps.com/closet-delete-account/) for what is deleted and what stays.

### Your choices

- Delete your account in the app: tap the gear at the top right of the first page to open Settings, then Delete account at the end. Or [ask by email](https://anykind-apps.com/closet-delete-account/).
- Leave a household without deleting your account: Members on the first page, then Leave.
- Take a copy of everything any time: the menu of the first page > Export as CSV. Or ask for a copy, or for a correction, at info@anykind-apps.com.

The app is not meant for children under 13. If this policy changes, this page shows the new date.

---

<a id="el"></a>

## Πολιτική απορρήτου του Closet Anything

Τελευταία ενημέρωση 31 Δεκεμβρίου 2026. Το Closet Anything είναι εφαρμογή για το σπίτι από την AnyKind: τα δωμάτια ενός νοικοκυριού, οι θέσεις τους, τα κουτιά και τα πράγματα, το καθένα με φωτογραφία, ώστε όλοι στο σπίτι να ξέρουν πού είναι το καθετί. Εδώ γράφουμε τι κρατά η εφαρμογή για σένα, γιατί, και πώς το σβήνεις. Ερωτήσεις: info@anykind-apps.com.

### Τι κρατά η εφαρμογή

- **Ο λογαριασμός σου:** το όνομα, η διεύθυνση email και ένα αναγνωριστικό λογαριασμού, από τη σύνδεση με Google ή από τη φόρμα όταν γράφεσαι με email. Αν γράφεσαι με email, το Firebase κρατά και τον κωδικό πρόσβασής σου, μόνο σε κρυπτογραφημένη (hashed) μορφή που κανείς δεν μπορεί να διαβάσει, και σου στέλνει ένα email για να επιβεβαιώσεις τη διεύθυνση, και ένα ακόμη αν ζητήσεις νέο κωδικό.
- **Τα νοικοκυριά σου:** το όνομα του νοικοκυριού, ποιοι είναι τα μέλη του (τα ονόματα και τα αναγνωριστικά τους) και τα email που προσκάλεσε ο ιδιοκτήτης του, και ό,τι υπάρχει μέσα: δωμάτια, θέσεις, κουτιά και πράγματα με τα ονόματα, τις φωτογραφίες, τις σημειώσεις, τις ποσότητες, τις λέξεις-κλειδιά, ποιανού είναι, την εποχή τους, ποιος έχει δανειστεί κάτι και από πότε, και οι λίστες. Κάθε μέλος του νοικοκυριού τα βλέπει όλα αυτά και μπορεί να τα αλλάξει. Κανείς εκτός νοικοκυριού δεν τα βλέπει. Ένα διαγραμμένο πράγμα περιμένει 30 μέρες στον Κάδο και μετά χάνεται. Η Εξαγωγή σε CSV, η κοινοποίηση μιας λίστας και η κοινοποίηση μιας ετικέτας δίνουν ένα αρχείο ή ένα κείμενο στην εφαρμογή που διαλέγεις, και τίποτα δεν έρχεται σε εμάς.
- **Φωτογραφίες:** τραβιούνται με την εφαρμογή κάμερας του κινητού ή επιλέγονται με τον επιλογέα φωτογραφιών του Android, οπότε η εφαρμογή δεν χρειάζεται άδεια κάμερας ή αποθήκευσης. Η φωτογραφία μικραίνει στο κινητό (έως 1280 pixel) και αποθηκεύεται με το πράγμα της στο νοικοκυριό σου.
- **Ετικέτες:** μια τυπωμένη ετικέτα έχει μόνο τα αναγνωριστικά του νοικοκυριού, της θέσης και του κουτιού, που δεν σημαίνουν τίποτα έξω από την εφαρμογή. Η σάρωση γίνεται με τον σαρωτή κωδικών των υπηρεσιών Google Play, που χειρίζεται την κάμερα· η εφαρμογή παίρνει μόνο το κείμενο του κωδικού, ποτέ την εικόνα.
- **Αναφορές σφαλμάτων:** το μοντέλο του κινητού, η έκδοση Android, ο αριθμός έκδοσης και το σημείο της εφαρμογής όπου έγινε ένα σφάλμα, με ένα αναγνωριστικό εγκατάστασης, ώστε να διορθωθεί.
- **Ένα αρχείο καταγραφής στο κινητό σου:** η εφαρμογή γράφει τι έκανε σε ένα αρχείο κειμένου στο κινητό σου: τις οθόνες που άνοιξες, τι πρόσθεσες ή μετακίνησες, το αναγνωριστικό του λογαριασμού σου και τυχόν σφάλματα. Δεν έχει ποτέ το email σου, τον κωδικό πρόσβασής σου ή κάποιο κλειδί. Μένει στο κινητό, και κανείς δεν το παίρνει αν δεν το μοιραστείς εσύ από Ρυθμίσεις > Αρχείο καταγραφής, όπου μπορείς και να το σβήσεις. Στο κινητό μένουν και οι ρυθμίσεις σου (η εμφάνιση, η γλώσσα).
- **Γράψε μας:** ανοίγει τη δική σου εφαρμογή email με ένα νέο μήνυμα προς εμάς, με τον αριθμό έκδοσης της εφαρμογής και το μοντέλο του κινητού σου ήδη μέσα, ώστε να ξέρουμε για ποια έκδοση μιλάς.

Η εφαρμογή δεν χρησιμοποιεί την τοποθεσία σου, τις επαφές σου ή αναγνωριστικό διαφημίσεων. Δεν έχει διαφημίσεις και δεν πουλά τίποτα για σένα. Αν την πήρες από το Google Play, μπορεί να σου ζητήσει έως τρεις φορές, την πρώτη μετά από δύο εβδομάδες, να την αξιολογήσεις· αυτό ανοίγει το Google Play και δεν στέλνει τίποτα.

### Πού φυλάσσονται και ποιος τα βλέπει

Ο λογαριασμός και τα νοικοκυριά σου φυλάσσονται στο Google Firebase (Authentication, Firestore και Crashlytics), που τα επεξεργάζεται για την εφαρμογή με τους [όρους της Google](https://firebase.google.com/support/privacy). Τα δεδομένα ταξιδεύουν κρυπτογραφημένα από και προς το κινητό σου, και οι κανόνες του Firebase αφήνουν μόνο τα μέλη ενός νοικοκυριού να διαβάζουν ή να γράφουν ό,τι έχει μέσα. Ένα αντίγραφο μένει στο κινητό σου, ώστε η εφαρμογή να δουλεύει χωρίς σήμα και να συγχρονίζεται μετά. Εκτός από αυτές τις υπηρεσίες, κανείς δεν παίρνει τα δεδομένα σου.

### Για πόσο

Όσο κρατάς τον λογαριασμό σου και μένεις στο νοικοκυριό. Ο Κάδος κρατά ένα διαγραμμένο πράγμα 30 μέρες. Το Crashlytics σβήνει τις αναφορές σφαλμάτων μετά από 90 ημέρες. Το αρχείο καταγραφής και οι ρυθμίσεις στο κινητό σου μένουν μέχρι να σβήσεις το αρχείο ή να αφαιρέσεις την εφαρμογή. Όταν φεύγεις από ένα νοικοκυριό ή διαγράφεις τον λογαριασμό σου, τα πράγματα που πρόσθεσες μένουν στο νοικοκυριό για τα άλλα μέλη· ένα νοικοκυριό χωρίς κανένα μέλος διαγράφεται με ό,τι έχει μέσα. Δες τη [σελίδα διαγραφής λογαριασμού](https://anykind-apps.com/closet-delete-account/#el) για το τι σβήνεται και τι μένει.

### Οι επιλογές σου

- Διαγραφή λογαριασμού μέσα στην εφαρμογή: πάτησε το γρανάζι πάνω δεξιά στην πρώτη σελίδα για να ανοίξεις τις Ρυθμίσεις, και μετά Διαγραφή λογαριασμού στο τέλος. Ή [ζήτησέ το με email](https://anykind-apps.com/closet-delete-account/#el).
- Αποχώρηση από ένα νοικοκυριό χωρίς διαγραφή λογαριασμού: Μέλη στην πρώτη σελίδα, και μετά Αποχώρηση.
- Πάρε αντίγραφο των πάντων όποτε θέλεις: το μενού της πρώτης σελίδας > Εξαγωγή σε CSV. Ή ζήτησε αντίγραφο, ή διόρθωση, στο info@anykind-apps.com.

Η εφαρμογή δεν απευθύνεται σε παιδιά κάτω των 13. Αν αυτή η πολιτική αλλάξει, η σελίδα θα δείχνει τη νέα ημερομηνία.
