# Google AI Studio (Build) প্রম্পট: Free Fire Tournament App

AI Studio → Build এ গিয়ে নিচের পুরো লেখাটা কপি করে পেস্ট করো। সাথে আমার দেওয়া `index.html` ফাইলটা রেফারেন্স হিসেবে আপলোড করতে পারো।

---

Build a mobile-first Progressive Web App (PWA) in Bengali for Free Fire tournaments. Two parts: a **Public App** for players and an **Admin Panel** at the route `/admin`. Use React + Tailwind and Firebase (Authentication with email/password, Firestore for data). All UI text in Bengali, with an English/Bengali language toggle button at the top right.

## Theme
App name / brand: **"Jihad Vai YT"** (show it in the header, splash screen, wallet card and the PWA name). Use the uploaded poster image as the theme reference and as the splash/login background and the first banner slide.

Theme taken from the poster: deep night-blue to black background (#05060f to #000), electric blue glow (#1e6bff) for card borders and focus rings, hot red (#e11d2e) as the primary button and accent color (the brush-stroke title style), white (#ffffff) for headings, gold (#f5b301) only for prize and money amounts, green #16a34a for success. Cards #0d1020 with a thin blue border and a soft glow. Rounded corners (16px). Headings in a bold brush/graffiti display font (for example "Permanent Marker" or "Bangers" for English titles) and Hind Siliguri for Bengali text. Tagline under the logo: "Gaming, Mystery and Big Dreams". Use the uploaded image as the hero banner on the Play tab; for match-mode cards (BR Solo, BR Duo, Pro League, Clash Squad) use dark blue/red gradient cards with the mode name in brush lettering.

## Public App
Bottom tab bar with 4 tabs: রেজাল্ট (Results), খেলুন (Play), আমার ম্যাচ (My Matches), প্রোফাইল (Profile).

1. **Sign up / Sign in**: username, email, phone (+88), password, confirm password, terms checkbox. Show the app version at the bottom.
2. **Play tab**: banner carousel (3 slides), then sections "BR Match" (BR Solo, BR Duo), "স্কোয়াড ম্যাচ" (BR Pro League, Clash Squad), "লোন উলফ". Each card shows the match count from Firestore.
3. **Match list** (after tapping a mode): cards with match id (#11339), title, date and time, entry fee, prize, per-kill amount, type, map, version (TPP), registration progress bar (7/48), a countdown ("শুরু হবে: 10 মিনিট 57 সেকেন্ড"), and buttons: এখনই যোগ দিন, স্লট, রুম, পুরস্কার.
4. **Join flow (3 steps)**: (1) pick slot and position, (2) enter player in-game name and see the wallet balance, if the balance is lower than the fee show the error "আপনার ওয়ালেটে পর্যাপ্ত ব্যালেন্স নেই। দয়া করে টাকা এড করুন।", (3) review screen (match, player name, slot, fee, total payable) with a "নিশ্চিত ও যোগ দিন" button. Then a thank-you screen with confetti, a "গ্রুপে যুক্ত হোন" button and a red rules warning.
5. **Room button (important)**: on each match card and in "আমার ম্যাচ", the button "রুম" shows the Room ID and Password **only if** the player joined this match AND the admin marked the player as paid AND the admin has entered the room details. Otherwise show "পেমেন্ট নিশ্চিত হলে রুম দেখা যাবে". Read this from Firestore in real time.
6. **Group button**: opens the group link set by the admin and shows the list of joined players. Only visible to joined and paid players.
7. **Wallet**: balance, total deposit, total winnings, add money, withdraw, transaction history, and three help links.
8. **Add money**: choose bKash or Nagad only (no Rocket) (minimum ৳10, maximum ৳600), enter the amount, then the payment screen shows the admin's payment number (read from Firestore settings) with a copy button, and a field for the Transaction ID. The payment method is **Send Money only** (the personal-number "সেন্ড মানি" option in the bKash and Nagad apps). Do not mention Payment, Cash Out, Mobile Recharge or any other option. Steps shown to the player (in Bengali): 1) বিকাশ/নগদ অ্যাপ খুলুন অথবা *247# (বিকাশ) / *167# (নগদ) ডায়াল করুন, 2) "Send Money" বা "সেন্ড মানি" সিলেক্ট করুন, 3) নিচের নাম্বারে ঠিক ঠিক টাকার পরিমাণ পাঠান (শুধু Send Money, অন্য কোনো অপশন নয়), 4) পিন দিয়ে নিশ্চিত করুন, 5) ট্রানজেকশন আইডি (TrxID) এখানে লিখে ভেরিফাই চাপুন। Add a red warning: "Send Money ছাড়া অন্য কোনোভাবে টাকা পাঠালে ব্যালেন্স যোগ হবে না।" On "ভেরিফাই" create a pending deposit request in Firestore. The balance is added only after the admin approves it. Do not add balance automatically.
9. **My Matches**: joined matches with start time, join time, entry fee, winning amount, match id.
10. **Profile**: username, LTB-style numeric ID, stats (total matches, balance, total wins), wallet, rules, leaderboard, logout. A floating support chat button.

## Admin Panel (`/admin`, only for users with role "admin" in Firestore)
Tabs: ম্যাচ, প্লেয়ার, পেমেন্ট, রেজাল্ট, সেটিং.
- **Matches**: add a match (title, date/time, fee, max slots, mode, map), start match (status live), finish match (status finished), delete, and enter **Room ID and Password** per match.
- **Players**: list of players per match with slot, in-game name, and a paid/unpaid toggle.
- **Payments**: list of pending deposit requests (user, method, amount, transaction id) with Approve (adds to the wallet) and Reject.
- **Results**: for each paid player enter position and kills. The prize is calculated automatically:
  - Position prizes: 1st ৳50, 2nd ৳40, 3rd ৳30, 4th ৳20, 5th ৳10
  - ৳5 per kill, counted up to a maximum of 6 kills (more than 6 kills still counts as 6)
  - Show the total payout for the match, and a "Pay out" button that credits winners' wallets.
- **Settings**: bKash and Nagad receiving numbers only (no Rocket). Default values: bKash 01765452841, Nagad 01725539512. Show these numbers (with a copy button) on the payment screen for the chosen method, group link, prize table, kill rate and kill cap.

## Security rules
Firestore rules: users can read and write only their own profile and wallet requests; they cannot edit their own balance. Only admins can approve deposits, edit matches, rooms and results. Room ID and password are readable only by users who are registered and marked paid in that match.

## PWA
Add manifest.json (name, short_name, theme_color #000000, background_color #000000, display "standalone", icons 192 and 512) and a service worker so that Chrome shows "Install app" / "Add to Home screen" on Android.
