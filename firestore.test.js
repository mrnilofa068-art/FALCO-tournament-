const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "mrnilofa068@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("players").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("tournaments").get());
  await assertFails(unauthDb.collection("config").doc("admin").get());
  await assertFails(unauthDb.collection("counters").doc("users").get());
});

test("Sequential counter strictly enforces 1-step increments", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("counters").doc("users").set({
      nextSeq: 2,
      updatedAt: past,
    })
  );

  // Skipping sequence numbers must fail
  await assertFails(
    bobDb.collection("counters").doc("users").update({
      nextSeq: 5,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    bobDb.collection("counters").doc("users").update({
      nextSeq: 3,
      updatedAt: past,
    })
  );
});

test("Players can only create and update their own profile and cannot inflate wallet balance", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set({
      authUid: ALICE_UID,
      email: "alice@gmail.com",
      userId: "0000000001",
      sequenceNumber: 1,
      playerName: "AliceFF",
      ffUid: "123456789",
      walletBalance: 0,
      totalWon: 0,
      matchesPlayed: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Self-inflation of walletBalance without admin or valid TrxID token fails
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      walletBalance: 5000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("players").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("players").doc(ALICE_UID).update({
      playerName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin config is readable and writable only by verified admin email, and email rotation works", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const admDb = adminContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(aliceDb.collection("config").doc("admin").get());
  await assertFails(spoofedAdminDb.collection("config").doc("admin").get());

  await assertSucceeds(
    admDb.collection("config").doc("admin").set({
      adminEmail: "newadmin@gmail.com",
      adminPassword: "NewSecretPass99",
      updatedAt: past,
    })
  );

  // Old admin email loses access immediately once config/admin is updated
  await assertFails(admDb.collection("config").doc("admin").get());

  const newAdmDb = testEnv.authenticatedContext("new_admin_uid", {
    email: "newadmin@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(newAdmDb.collection("config").doc("admin").get());
});

test("Tournaments and squad registrations align with client queries and ownership", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    admDb.collection("tournaments").doc("tour_1").set({
      title: "FLCO Squad Cup",
      mode: "BR Squad",
      mapName: "Bermuda",
      entryFee: 40,
      prizePool: 2000,
      perKillReward: 15,
      maxSlots: 48,
      joinedCount: 0,
      matchTimeText: "Today • 8:00 PM",
      status: "UPCOMING",
      roomId: "",
      roomPassword: "",
      rulesSummary: "Fair play.",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered player query on registrations succeeds; unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("registrations").where("authUid", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("registrations").get());

  // Creating squad registration succeeds
  await assertSucceeds(
    aliceDb.collection("registrations").doc(`tour_1_${ALICE_UID}`).set({
      tournamentId: "tour_1",
      authUid: ALICE_UID,
      userId: "0000000001",
      inGameName: "SquadLeader",
      ffUid: "111111111",
      teamSize: 4,
      teammateUids: "222222222, 333333333, 444444444",
      slotNumber: 1,
      killsAwarded: 0,
      prizeWon: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});
