package com.example.localization

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val toggleLabel: String) {
    BN("bn", "EN"),
    EN("en", "বাংলা")
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.BN }

object AppStrings {
    const val BRAND_NAME = "Jihad Vai YT"
    const val TAGLINE = "Gaming, Mystery and Big Dreams"

    fun str(lang: AppLanguage, bn: String, en: String): String =
        if (lang == AppLanguage.BN) bn else en

    // Tabs
    fun tabResults(lang: AppLanguage) = str(lang, "রেজাল্ট", "Results")
    fun tabPlay(lang: AppLanguage) = str(lang, "খেলুন", "Play")
    fun tabMyMatches(lang: AppLanguage) = str(lang, "আমার ম্যাচ", "My Matches")
    fun tabProfile(lang: AppLanguage) = str(lang, "প্রোফাইল", "Profile")

    // Auth & Setup
    fun signInWithGoogle(lang: AppLanguage) = str(lang, "Google দিয়ে সাইন ইন করুন", "Sign in with Google")
    fun completeProfileTitle(lang: AppLanguage) = str(lang, "প্লেয়ার প্রোফাইল সেটআপ", "Player Profile Setup")
    fun usernameLabel(lang: AppLanguage) = str(lang, "ইউজারনেম", "Username")
    fun phoneLabel(lang: AppLanguage) = str(lang, "ফোন নাম্বার (+88)", "Phone Number (+88)")
    fun ignLabel(lang: AppLanguage) = str(lang, "ফ্রি ফায়ার গেম নাম (IGN)", "Free Fire In-Game Name")
    fun acceptTerms(lang: AppLanguage) = str(lang, "আমি টুর্নামেন্টের সমস্ত নিয়ম ও শর্তাবলী মেনে নিচ্ছি", "I agree to all tournament rules and terms")
    fun saveAndContinue(lang: AppLanguage) = str(lang, "সংরক্ষণ ও শুরু করুন", "Save & Continue")

    // Play screen
    fun banner1Title(lang: AppLanguage) = str(lang, "Jihad Vai YT Arena", "Jihad Vai YT Arena")
    fun banner1Sub(lang: AppLanguage) = str(lang, "টাকা অ্যাড করুন · ম্যাচে যোগ দিন · জিতে টাকা তুলুন", "Add Money · Join Matches · Win & Withdraw")
    fun banner2Title(lang: AppLanguage) = str(lang, "বিশাল প্রাইজ পুল", "Mega Prize Pool")
    fun banner2Sub(lang: AppLanguage) = str(lang, "প্রতি কিলে ৳৫ ও টপ ৫ প্লেয়ারদের জন্য পুরস্কার!", "৳5 per kill & rewards for Top 5 finishers!")
    fun banner3Title(lang: AppLanguage) = str(lang, "স্কোয়াড ও ক্ল্যাশ যুদ্ধ", "Squad & Clash Battles")
    fun banner3Sub(lang: AppLanguage) = str(lang, "প্রতিদিন কাস্টম রুম ম্যাচ ও তাৎক্ষণিক পেমেন্ট", "Daily custom room matches & instant payouts")

    fun sectionBrMatch(lang: AppLanguage) = str(lang, "BR Match", "BR Match")
    fun sectionSquadMatch(lang: AppLanguage) = str(lang, "স্কোয়াড ম্যাচ", "Squad Match")
    fun sectionLoneWolf(lang: AppLanguage) = str(lang, "লোন উলফ", "Lone Wolf")
    fun matchesAvailable(lang: AppLanguage, count: Int) =
        if (lang == AppLanguage.BN) "$count টি ম্যাচ" else "$count matches"
    fun noMatches(lang: AppLanguage) = str(lang, "কোনো ম্যাচ নেই", "No matches")

    // Match Card & Actions
    fun entryFee(lang: AppLanguage) = str(lang, "এন্ট্রি ফি", "Entry Fee")
    fun prize(lang: AppLanguage) = str(lang, "পুরস্কার", "Prize")
    fun perKill(lang: AppLanguage) = str(lang, "প্রতি কিল", "Per Kill")
    fun type(lang: AppLanguage) = str(lang, "ধরণ", "Type")
    fun map(lang: AppLanguage) = str(lang, "ম্যাপ", "Map")
    fun version(lang: AppLanguage) = str(lang, "ভার্সন", "Version")
    fun registration(lang: AppLanguage) = str(lang, "নিবন্ধন", "Registration")
    fun joinNow(lang: AppLanguage) = str(lang, "এখনই যোগ দিন", "Join Now")
    fun alreadyJoined(lang: AppLanguage) = str(lang, "যোগ দেওয়া হয়েছে", "Joined")
    fun slotsBtn(lang: AppLanguage) = str(lang, "স্লট", "Slots")
    fun roomBtn(lang: AppLanguage) = str(lang, "রুম", "Room")
    fun prizeBtn(lang: AppLanguage) = str(lang, "পুরস্কার", "Prize")
    fun groupBtn(lang: AppLanguage) = str(lang, "গ্রুপ", "Group")
    fun joinGroupBtn(lang: AppLanguage) = str(lang, "গ্রুপে যুক্ত হোন", "Join Group")

    // Room & Group messages
    fun roomLockedMsg(lang: AppLanguage) = str(
        lang,
        "পেমেন্ট নিশ্চিত হলে রুম দেখা যাবে",
        "Room details will be visible once payment is confirmed"
    )
    fun roomNotEnteredYet(lang: AppLanguage) = str(
        lang,
        "অ্যাডমিন এখনো রুম আইডি ও পাসওয়ার্ড দেননি। ম্যাচ শুরুর আগে এখানে দেখা যাবে।",
        "Admin has not entered Room ID & Password yet. Check back before match start."
    )

    // Join Flow
    fun selectSlotTitle(lang: AppLanguage) = str(lang, "স্লট ও পজিশন নির্বাচন করুন", "Select Slot & Position")
    fun enterIgnTitle(lang: AppLanguage) = str(lang, "প্লেয়ারের ইন-গেম নাম লিখুন", "Enter Player In-Game Name")
    fun reviewJoinTitle(lang: AppLanguage) = str(lang, "পর্যালোচনা ও নিশ্চিত করুন", "Review & Confirm")
    fun confirmAndJoin(lang: AppLanguage) = str(lang, "নিশ্চিত ও যোগ দিন", "Confirm & Join")
    fun nextStep(lang: AppLanguage) = str(lang, "পরবর্তী", "Next")
    fun insufficientBalanceError(lang: AppLanguage) = str(
        lang,
        "আপনার ওয়ালেটে পর্যাপ্ত ব্যালেন্স নেই। দয়া করে টাকা এড করুন।",
        "Insufficient wallet balance. Please add money."
    )
    fun thankYouReg(lang: AppLanguage) = str(
        lang,
        "আপনার নিবন্ধনের জন্য ধন্যবাদ!",
        "Thank You for Registering!"
    )
    fun rulesWarningRed(lang: AppLanguage) = str(
        lang,
        "সতর্কবার্তা: কোনো হ্যাক, টিম-আপ বা নিয়ম ভঙ্গ করলে আপনার অ্যাকাউন্ট স্থায়ীভাবে ব্যান করা হবে।",
        "Warning: Hacking, teaming, or breaking rules will result in a permanent ban."
    )

    // Wallet & Add Money (Send Money Only)
    fun walletTitle(lang: AppLanguage) = str(lang, "ওয়ালেট", "Wallet")
    fun availableBalance(lang: AppLanguage) = str(lang, "উপলব্ধ ব্যালেন্স", "Available Balance")
    fun totalDeposit(lang: AppLanguage) = str(lang, "মোট ডিপোজিট", "Total Deposit")
    fun totalWinnings(lang: AppLanguage) = str(lang, "মোট উইনিংস", "Total Winnings")
    fun addMoney(lang: AppLanguage) = str(lang, "টাকা অ্যাড করুন", "Add Money")
    fun withdrawMoney(lang: AppLanguage) = str(lang, "উত্তোলন", "Withdraw")
    fun txHistory(lang: AppLanguage) = str(lang, "লেনদেনের ইতিহাস", "Transaction History")
    fun verifyBtn(lang: AppLanguage) = str(lang, "ভেরিফাই", "Verify")
    fun copyNumber(lang: AppLanguage) = str(lang, "নাম্বার কপি করুন", "Copy Number")
    fun copiedMsg(lang: AppLanguage) = str(lang, "নাম্বার কপি করা হয়েছে!", "Number copied!")
    fun sendMoneyWarningRed(lang: AppLanguage) = str(
        lang,
        "Send Money ছাড়া অন্য কোনোভাবে টাকা পাঠালে ব্যালেন্স যোগ হবে না।",
        "Balance will NOT be added if sent via any method other than Send Money."
    )
    fun sendMoneySteps(lang: AppLanguage): List<String> = if (lang == AppLanguage.BN) {
        listOf(
            "১) বিকাশ/নগদ অ্যাপ খুলুন অথবা *247# (বিকাশ) / *167# (নগদ) ডায়াল করুন",
            "২) \"Send Money\" বা \"সেন্ড মানি\" সিলেক্ট করুন",
            "৩) নিচের নাম্বারে ঠিক ঠিক টাকার পরিমাণ পাঠান (শুধু Send Money, অন্য কোনো অপশন নয়)",
            "৪) পিন দিয়ে নিশ্চিত করুন",
            "৫) ট্রানজেকশন আইডি (TrxID) এখানে লিখে ভেরিফাই চাপুন"
        )
    } else {
        listOf(
            "1) Open bKash/Nagad app or dial *247# (bKash) / *167# (Nagad)",
            "2) Select \"Send Money\"",
            "3) Send the exact amount to the number below (Send Money only, no other option)",
            "4) Confirm with your PIN",
            "5) Enter the Transaction ID (TrxID) here and tap Verify"
        )
    }
}
