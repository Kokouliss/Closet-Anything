# Release notes

Each language block holds 500 characters at most. Paste the whole block into the "Release notes" box of a release; Play reads the tags. The first release:

```
<en-GB>
First release of Closet Anything on Google Play.
• Rooms, spaces, boxes and things, each with a photo
• A search that says where every thing is
• Lists that walk the house room by room
• Labels with a QR code, lending, and a Trash that keeps things for 30 days
• Export as CSV, shared households, Greek and English
</en-GB>
<el-GR>
Πρώτη έκδοση του Closet Anything στο Google Play.
• Δωμάτια, θέσεις, κουτιά και πράγματα, το καθένα με φωτογραφία
• Αναζήτηση που λέει πού είναι το κάθε πράγμα
• Λίστες που περπατούν το σπίτι δωμάτιο δωμάτιο
• Ετικέτες με κωδικό QR, δανεισμός, και Κάδος που κρατά τα πράγματα 30 μέρες
• Εξαγωγή σε CSV, κοινά νοικοκυριά, ελληνικά και αγγλικά
</el-GR>
```

For later releases, take the newest lines of `feature_auth_whats_new_items` in `feature/auth/src/main/res/values/strings.xml` and `values-el/strings.xml`: the app shows the same list after an update.
