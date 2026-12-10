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
const ADMIN_EMAIL = "mrnilofa068@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("tournaments").where("status", "in", ["UPCOMING", "LIVE", "COMPLETED"]).get());
  await assertFails(unauth.collection("players").doc(ALICE_UID).get());
  await assertFails(unauth.collection("counters").doc("users").get());
});

test("Sequential player creation enforces zero starting balance and immutable User ID", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("counters").doc("users").set({
      nextSeq: 2,
      updatedAt: now,
    })
  );

  // Reject creating profile with free money
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      userId: "0000000001",
      sequenceNumber: 1,
      playerName: "Hacker",
      ffUid: "111222",
      accountPassword: "1234567890",
      walletBalance: 500,
      totalWon: 0,
      matchesPlayed: 0,
      screenshotConfirmed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      userId: "0000000001",
      sequenceNumber: 1,
      playerName: "ProGamer",
      ffUid: "111222",
      accountPassword: "1234567890",
      walletBalance: 0,
      totalWon: 0,
      matchesPlayed: 0,
      screenshotConfirmed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject user changing immutable userId or inflating walletBalance
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      userId: "0000000099",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      walletBalance: 999,
      matchesPlayed: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read Alice's profile
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("players").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("players").where("authUid", "==", ALICE_UID).get());
});

test("Admin can create tournament, approve deposit, and users can join with filtered queries", async () => {
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    adminDb.collection("tournaments").doc("t1").set({
      title: "Bermuda Pro Cup",
      mode: "BR Solo",
      mapName: "Bermuda",
      entryFee: 30,
      prizePool: 1000,
      perKillReward: 15,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "Today 9 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Query alignment test
  await assertSucceeds(
    aliceDb.collection("tournaments").where("status", "in", ["UPCOMING", "LIVE", "COMPLETED"]).get()
  );

  // Alice creates pending deposit
  await assertSucceeds(
    aliceDb.collection("wallet_transactions").doc("tx1").set({
      authUid: ALICE_UID,
      userId: "0000000001",
      type: "DEPOSIT",
      amount: 100,
      method: "bKash",
      accountOrSender: "01700000000",
      referenceCode: "TRX123",
      status: "PENDING",
      note: "Deposit request",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot self-approve deposit
  await assertFails(
    aliceDb.collection("wallet_transactions").doc("tx1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin approves deposit
  await assertSucceeds(
    adminDb.collection("wallet_transactions").doc("tx1").update({
      status: "APPROVED",
      note: "Approved by Admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
