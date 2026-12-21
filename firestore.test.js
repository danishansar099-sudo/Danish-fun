const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    displayName: "Danish Player",
    totalXp: 120,
    gamesPlayed: 3,
    bestTapBlitz: 28,
    bestMemoryMoves: 16,
    bestQuizScore: 8,
    bestColorClash: 14,
    totalSpins: 2,
    currentStreak: 2,
    lastActiveDayEpoch: 20808,
    favoriteLaughIds: ["l1", "r2"],
    customWheelItems: ["Order pizza", "Watch a comedy"],
    hapticsEnabled: true,
    darkModeOverride: "system",
    createdAt: now,
    updatedAt: now,
  };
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

test("Unauthenticated user cannot read or write profiles or game sessions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("gameSessions").get()
  );
});

test("Owner can create, read, and partially update their arcade profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Action 1: Stats update preserving createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 165,
      gamesPlayed: 4,
      bestTapBlitz: 35,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Preferences/favorites update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      favoriteLaughIds: ["l1", "r2", "f1"],
      darkModeOverride: "dark",
      hapticsEnabled: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Rejects shadow fields, future timestamps, immutable mutations, and invalid types", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Shadow/ghost field on create
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      ...validProfilePayload(BOB_UID, created),
      isAdmin: true,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds quiz score rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bestQuizScore: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Collection-level listing of users is forbidden
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user access is strictly denied for profiles and gameSessions", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("gameSessions")
      .doc("sess_1")
      .set({
        gameId: "TAP_BLITZ",
        score: 30,
        xpEarned: 60,
        createdAt: new Date(Date.now() - 5000),
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      totalXp: 9999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("gameSessions").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("gameSessions")
      .doc("sess_2")
      .set({
        gameId: "QUICK_QUIZ",
        score: 10,
        xpEarned: 150,
        createdAt: new Date(Date.now() - 1000),
      })
  );
});

test("Owner can create, list (including empty), and delete immutable gameSessions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sessionsRef = aliceDb.collection("users").doc(ALICE_UID).collection("gameSessions");

  // Empty subcollection list succeeds
  await assertSucceeds(sessionsRef.orderBy("createdAt", "desc").limit(20).get());

  // Valid create succeeds
  await assertSucceeds(
    sessionsRef.doc("round_1").set({
      gameId: "COLOR_CLASH",
      score: 18,
      xpEarned: 144,
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Updates to immutable session history are forbidden
  await assertFails(sessionsRef.doc("round_1").update({ score: 99 }));

  // Invalid gameId enum is rejected
  await assertFails(
    sessionsRef.doc("round_2").set({
      gameId: "HACKED_GAME",
      score: 10,
      xpEarned: 20,
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Extra @DocumentId 'id' key rejected
  await assertFails(
    sessionsRef.doc("round_3").set({
      id: "round_3",
      gameId: "TAP_BLITZ",
      score: 20,
      xpEarned: 40,
      createdAt: new Date(Date.now() - 2000),
    })
  );

  // Owner can delete their session
  await assertSucceeds(sessionsRef.doc("round_1").delete());
});
