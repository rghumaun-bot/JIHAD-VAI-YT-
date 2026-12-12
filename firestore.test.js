const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const ADMIN_UID = "admin_uid_0";
const ADMIN_EMAIL = "jihadvaiyt192837465@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

async function seedMatchAndUser(walletBalance = 100) {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const t = pastDate(10000);
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceFF",
      email: "alice@example.com",
      phone: "+8801711111111",
      inGameName: "AlicePro",
      numericId: 100234,
      role: "player",
      walletBalance,
      totalDeposit: walletBalance,
      totalWinnings: 0,
      totalMatches: 0,
      totalWins: 0,
      createdAt: t,
      updatedAt: t,
    });
    await db.collection("matches").doc("match_11339").set({
      matchNumber: 11339,
      title: "BR DUO | Classic Bermuda",
      mode: "br_duo",
      mapName: "Bermuda",
      matchType: "Duo",
      version: "TPP",
      scheduledAtMillis: Date.now() + 3600000,
      scheduledLabel: "10 Dec 7:30 PM",
      entryFee: 10,
      prizePool: 420,
      perKill: 5,
      maxSlots: 48,
      filledSlots: 0,
      takenSlots: [],
      winnersSummary: [],
      status: "upcoming",
      payoutDone: false,
      hasRoom: true,
      createdAt: t,
      updatedAt: t,
    });
    await db.collection("matches").doc("match_11339").collection("room").doc("credentials").set({
      matchId: "match_11339",
      roomId: "99887766",
      roomPassword: "4321",
      groupLink: "https://t.me/jihadvaiyt",
      paidRoster: [],
      updatedAt: t,
    });
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  await seedMatchAndUser();
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("matches").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("deposits").get());
});

test("User profile creation & anti-privilege-escalation checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const t = pastDate();

  // Cannot create profile with non-zero balance or admin role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceFF",
      email: "alice@example.com",
      phone: "+8801711111111",
      inGameName: "AlicePro",
      numericId: 100234,
      role: "admin",
      walletBalance: 0,
      totalDeposit: 0,
      totalWinnings: 0,
      totalMatches: 0,
      totalWins: 0,
      createdAt: t,
      updatedAt: t,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceFF",
      email: "alice@example.com",
      phone: "+8801711111111",
      inGameName: "AlicePro",
      numericId: 100234,
      role: "player",
      walletBalance: 500,
      totalDeposit: 0,
      totalWinnings: 0,
      totalMatches: 0,
      totalWins: 0,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Valid creation succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceFF",
      email: "alice@example.com",
      phone: "+8801711111111",
      inGameName: "AlicePro",
      numericId: 100234,
      role: "player",
      walletBalance: 0,
      totalDeposit: 0,
      totalWinnings: 0,
      totalMatches: 0,
      totalWins: 0,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Cannot directly edit walletBalance or role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      walletBalance: 9999,
      updatedAt: pastDate(500),
    })
  );

  // Can update allowed profile fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "AliceKing",
      inGameName: "KingFF",
      updatedAt: pastDate(500),
    })
  );
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  await seedMatchAndUser();
  const spoofDb = spoofedAdminContext().firestore();
  await assertFails(
    spoofDb.collection("settings").doc("app_config").set({
      bkashNumber: "01765452841",
      nagadNumber: "01725539512",
      groupLink: "https://t.me/test",
      supportLink: "https://t.me/test",
      firstPrize: 50,
      secondPrize: 40,
      thirdPrize: 30,
      fourthPrize: 20,
      fifthPrize: 10,
      killRate: 5,
      killCap: 6,
      updatedAt: pastDate(),
    })
  );
});

test("Atomic join match batch succeeds and enforces room access only when paid", async () => {
  await seedMatchAndUser(50);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminContext().firestore();
  const t = pastDate();

  // Before joining, Alice cannot read room credentials
  await assertFails(
    aliceDb.collection("matches").doc("match_11339").collection("room").doc("credentials").get()
  );

  // Atomic batch join: deducts 10 TK from 50 -> 40, increments filledSlots 0 -> 1, creates registration & transaction
  const batch = aliceDb.batch();
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    walletBalance: 40,
    totalMatches: 1,
    inGameName: "AliceClutch",
    lastJoinedMatchId: "match_11339",
    updatedAt: t,
  });
  batch.update(aliceDb.collection("matches").doc("match_11339"), {
    filledSlots: 1,
    takenSlots: [3],
    updatedAt: t,
  });
  batch.set(aliceDb.collection("matches").doc("match_11339").collection("registrations").doc(ALICE_UID), {
    matchId: "match_11339",
    userId: ALICE_UID,
    username: "AliceFF",
    inGameName: "AliceClutch",
    slotNumber: 3,
    slotLabel: "Slot 2 Pos 1",
    entryFee: 10,
    paid: false,
    position: 0,
    kills: 0,
    prizeWon: 0,
    joinedAt: t,
    updatedAt: t,
  });
  batch.set(aliceDb.collection("transactions").doc("tx_join_1"), {
    userId: ALICE_UID,
    type: "entry_fee",
    title: "BR DUO #11339",
    amount: 10,
    credit: false,
    matchId: "match_11339",
    createdAt: t,
  });
  await assertSucceeds(batch.commit());

  // Joined but paid == false: still cannot read room credentials!
  await assertFails(
    aliceDb.collection("matches").doc("match_11339").collection("room").doc("credentials").get()
  );

  // Admin marks Alice as paid
  await assertSucceeds(
    adminDb.collection("matches").doc("match_11339").collection("registrations").doc(ALICE_UID).update({
      paid: true,
      updatedAt: pastDate(500),
    })
  );

  // Now Alice is registered AND paid == true: can read room credentials!
  await assertSucceeds(
    aliceDb.collection("matches").doc("match_11339").collection("room").doc("credentials").get()
  );

  // Bob is NOT registered: cannot read room credentials!
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("matches").doc("match_11339").collection("room").doc("credentials").get()
  );
});

test("Deposits & Withdrawals isolation + Admin approval", async () => {
  await seedMatchAndUser(100);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const t = pastDate();

  // Alice can create pending deposit (10..600)
  await assertSucceeds(
    aliceDb.collection("deposits").doc("dep_1").set({
      userId: ALICE_UID,
      username: "AliceFF",
      method: "bkash",
      amount: 200,
      trxId: "TRX998877",
      status: "pending",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Cannot create deposit pre-approved or above 600
  await assertFails(
    aliceDb.collection("deposits").doc("dep_2").set({
      userId: ALICE_UID,
      username: "AliceFF",
      method: "nagad",
      amount: 200,
      trxId: "TRX1234",
      status: "approved",
      createdAt: t,
      updatedAt: t,
    })
  );
  await assertFails(
    aliceDb.collection("deposits").doc("dep_3").set({
      userId: ALICE_UID,
      username: "AliceFF",
      method: "nagad",
      amount: 700,
      trxId: "TRX1234",
      status: "pending",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Alice can list her own deposits; unfiltered list fails
  await assertSucceeds(aliceDb.collection("deposits").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("deposits").get());
  await assertFails(bobDb.collection("deposits").doc("dep_1").get());

  // Admin can list all deposits and approve
  await assertSucceeds(adminDb.collection("deposits").get());
  await assertSucceeds(
    adminDb.collection("deposits").doc("dep_1").update({
      status: "approved",
      updatedAt: pastDate(500),
    })
  );
});

test("Client query alignment for matches and collectionGroup registrations", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Empty matches collection with status filter succeeds; unfiltered fails
  await assertSucceeds(
    bobDb.collection("matches").where("status", "in", ["upcoming", "live", "finished"]).get()
  );
  await assertFails(bobDb.collection("matches").get());

  await seedMatchAndUser(50);
  await assertSucceeds(
    bobDb.collection("matches").where("status", "in", ["upcoming", "live", "finished"]).get()
  );

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("matches").doc("match_11339").collection("registrations").doc(ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb.collectionGroup("registrations").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collectionGroup("registrations").get());
});

test("Admin batches: approveDeposit, payoutResults, and co-admin promotion", async () => {
  await seedMatchAndUser(50);
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const t = pastDate();

  // Alice creates a pending deposit
  await assertSucceeds(
    aliceDb.collection("deposits").doc("dep_batch_1").set({
      userId: ALICE_UID,
      username: "AliceFF",
      method: "bkash",
      amount: 100,
      trxId: "TRXBATCH1",
      status: "pending",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Admin approves deposit atomically (50 -> 150)
  const depBatch = adminDb.batch();
  depBatch.update(adminDb.collection("deposits").doc("dep_batch_1"), {
    status: "approved",
    updatedAt: pastDate(500),
  });
  depBatch.update(adminDb.collection("users").doc(ALICE_UID), {
    walletBalance: 150,
    totalDeposit: 150,
    updatedAt: pastDate(500),
  });
  depBatch.set(adminDb.collection("transactions").doc("tx_dep_1"), {
    userId: ALICE_UID,
    type: "deposit",
    title: "bKash Send Money (TRXBATCH1)",
    amount: 100,
    credit: true,
    createdAt: pastDate(500),
  });
  await assertSucceeds(depBatch.commit());

  // Seed a paid registration for Alice so admin can run payout batch
  await assertSucceeds(
    adminDb.collection("matches").doc("match_11339").collection("registrations").doc(ALICE_UID).set({
      matchId: "match_11339",
      userId: ALICE_UID,
      username: "AliceFF",
      inGameName: "AliceClutch",
      slotNumber: 1,
      slotLabel: "Slot 1 Pos 1",
      entryFee: 10,
      paid: true,
      position: 0,
      kills: 0,
      prizeWon: 0,
      joinedAt: t,
      updatedAt: t,
    })
  );

  // Admin runs payout batch (150 + 70 = 220)
  const payoutBatch = adminDb.batch();
  payoutBatch.update(adminDb.collection("matches").doc("match_11339").collection("registrations").doc(ALICE_UID), {
    position: 1,
    kills: 4,
    prizeWon: 70,
    updatedAt: pastDate(400),
  });
  payoutBatch.update(adminDb.collection("users").doc(ALICE_UID), {
    walletBalance: 220,
    totalWinnings: 70,
    totalWins: 1,
    updatedAt: pastDate(400),
  });
  payoutBatch.set(adminDb.collection("transactions").doc("tx_win_1"), {
    userId: ALICE_UID,
    type: "winning",
    title: "#11339 Win (Pos #1, 4 Kills)",
    amount: 70,
    credit: true,
    matchId: "match_11339",
    createdAt: pastDate(400),
  });
  payoutBatch.update(adminDb.collection("matches").doc("match_11339"), {
    status: "finished",
    payoutDone: true,
    winnersSummary: ["#1 · AliceClutch · 4 Kills · ৳70"],
    updatedAt: pastDate(400),
  });
  await assertSucceeds(payoutBatch.commit());

  // Non-admin Bob cannot promote himself or list all users
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("admins").doc(BOB_UID).set({ userId: BOB_UID }));
  await assertFails(bobDb.collection("users").get());

  // Admin promotes Alice to Co-Admin via /admins/{uid} + users/{uid}.role
  const promoteBatch = adminDb.batch();
  promoteBatch.set(adminDb.collection("admins").doc(ALICE_UID), {
    userId: ALICE_UID,
    email: "alice@example.com",
    username: "AliceFF",
    addedAt: pastDate(300),
  });
  promoteBatch.update(adminDb.collection("users").doc(ALICE_UID), {
    role: "admin",
    updatedAt: pastDate(300),
  });
  await assertSucceeds(promoteBatch.commit());

  // Now Alice is recognized by isAdmin() via /admins/{uid} and can list all users & deposits
  await assertSucceeds(aliceDb.collection("users").get());
  await assertSucceeds(aliceDb.collection("deposits").get());
});

