const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_01";
const BOB_UID = "bob_uid_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now) {
  return {
    userId: uid,
    displayName: "Ada Coder",
    activeTrackId: "dsa",
    goalType: "FIRST_PRINCIPLES",
    dailyMinutes: 10,
    preferredMode: "RECOMMENDED",
    onboardingDone: false,
    xp: 0,
    gems: 50,
    hearts: 5,
    streakDays: 0,
    streakFreezes: 1,
    lastActiveDayKey: "",
    focusMinutesTotal: 0,
    blitzBestScore: 0,
    lessonsCompletedTotal: 0,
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

test("Unauthenticated users cannot read or write profiles or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("topicMastery").get()
  );
});

test("Owner can create profile, complete onboarding, switch tracks, and record progress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const later = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Action 1: Onboarding update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Ada Lovelace",
      activeTrackId: "python",
      goalType: "FIRST_PRINCIPLES",
      dailyMinutes: 15,
      preferredMode: "FOCUS_SPRINT",
      onboardingDone: true,
      updatedAt: later,
    })
  );

  // Action 2: Track switch
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeTrackId: "kotlin",
      updatedAt: later,
    })
  );

  // Action 3: Progression update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 120,
      gems: 65,
      hearts: 4,
      streakDays: 3,
      lastActiveDayKey: "2026-12-09",
      focusMinutesTotal: 15,
      blitzBestScore: 450,
      lessonsCompletedTotal: 2,
      updatedAt: later,
    })
  );
});

test("Rejects shadow fields, future timestamps, invalid hearts, and immutable createdAt change", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const future = new Date(Date.now() + 60000);

  // Shadow field / @DocumentId 'id' rejected on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID, created),
      id: ALICE_UID,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, future))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 50,
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds hearts rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      hearts: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field rejected on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 50,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("topicMastery")
      .doc("dsa_arrays")
      .set({
        trackId: "dsa",
        topicName: "Contiguous Memory & Indexing",
        principlePillar: "Memory Layout",
        easeFactor: 2.5,
        intervalDays: 1,
        repetitions: 1,
        masteryScore: 70,
        mistakeCount: 0,
        nextReviewEpochMs: Date.now() + 86400000,
        createdAt: created,
        updatedAt: created,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      activeTrackId: "go",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("topicMastery").get()
  );
  await assertFails(bobDb.collection("users").get());
});

test("Subcollections lessonProgress, topicMastery, and mistakeVault enforce schema & owner list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const later = new Date(Date.now() - 1000);

  // Empty subcollection list queries succeed for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topicMastery").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mistakeVault").get()
  );

  // lessonProgress create & update
  const lessonRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("lessonProgress")
    .doc("dsa_u1_l1");
  await assertSucceeds(
    lessonRef.set({
      trackId: "dsa",
      unitIndex: 0,
      lessonIndex: 0,
      completedCount: 1,
      bestAccuracy: 100,
      crownLevel: 1,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    lessonRef.update({
      completedCount: 2,
      bestAccuracy: 100,
      crownLevel: 2,
      updatedAt: later,
    })
  );

  // topicMastery create & update
  const topicRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("topicMastery")
    .doc("dsa_memory_arrays");
  await assertSucceeds(
    topicRef.set({
      trackId: "dsa",
      topicName: "Contiguous Memory & O(1) Access",
      principlePillar: "Memory Layout",
      easeFactor: 2.5,
      intervalDays: 1,
      repetitions: 1,
      masteryScore: 80,
      mistakeCount: 0,
      nextReviewEpochMs: Date.now() + 86400000,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    topicRef.update({
      easeFactor: 2.6,
      intervalDays: 6,
      repetitions: 2,
      masteryScore: 92,
      nextReviewEpochMs: Date.now() + 6 * 86400000,
      updatedAt: later,
    })
  );

  // mistakeVault create, update, delete
  const mistakeRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("mistakeVault")
    .doc("ex_dsa_1");
  await assertSucceeds(
    mistakeRef.set({
      trackId: "dsa",
      lessonId: "dsa_u1_l1",
      topicId: "dsa_memory_arrays",
      missCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    mistakeRef.update({
      missCount: 2,
      updatedAt: later,
    })
  );
  await assertSucceeds(mistakeRef.delete());
});
