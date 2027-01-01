
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_judge_01";
const BOB_UID = "bob_aspirant_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user is denied all reads and writes", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("flashcards").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("planner_tasks").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("test_attempts").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("bookmarks").get());
});

test("Notes: valid create, partial update, shadow field reject, and cross-user deny", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t0 = new Date(Date.now() - 5000);
  const t1 = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Article 21 Golden Triangle",
      subject: "Constitutional",
      content: "Maneka Gandhi v. Union of India expanded procedure established by law.",
      citation: "Art. 14, 19, 21",
      source: "ai_teacher",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      title: "Article 21 & Proportionality",
      updatedAt: t1,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      source: "manual",
      updatedAt: t1,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set({
      id: "note_2",
      userId: ALICE_UID,
      title: "Bad Note",
      subject: "Criminal",
      content: "Should fail",
      citation: "",
      source: "manual",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete()
  );
});

test("Flashcards: create, increment review count, reject invalid mastery", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const t0 = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").set({
      userId: ALICE_UID,
      subject: "Criminal",
      front: "What test governs BNS 101 clause thirdly?",
      back: "Virsa Singh v. State of Punjab 4-step test.",
      citation: "BNS Sec. 101(c)",
      masteryLevel: 0,
      reviewCount: 0,
      aiGenerated: true,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").update({
      masteryLevel: 2,
      reviewCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("fc_1").update({
      masteryLevel: 9,
      reviewCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Planner tasks & Test attempts & Bookmarks enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const t0 = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner_tasks").doc("t_1").set({
      userId: ALICE_UID,
      title: "Revise CPC Section 11",
      subject: "Civil",
      dueDateLabel: "Today",
      priority: "High",
      targetMinutes: 60,
      completed: false,
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner_tasks").doc("t_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("test_attempts").doc("att_1").set({
      userId: ALICE_UID,
      paperTitle: "DJS Prelims PYQ Set",
      subject: "Mixed Law",
      mode: "pyq",
      totalQuestions: 8,
      correctCount: 7,
      accuracyPercent: 87,
      timeSpentSeconds: 320,
      createdAt: t0,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("test_attempts").doc("att_1").update({
      correctCount: 8,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("test_attempts").doc("att_2").set({
      userId: ALICE_UID,
      paperTitle: "Future Tamper",
      subject: "Criminal",
      mode: "ai_mock",
      totalQuestions: 5,
      correctCount: 5,
      accuracyPercent: 100,
      timeSpentSeconds: 100,
      createdAt: new Date(Date.now() + 120000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("section_const_21").set({
      userId: ALICE_UID,
      targetId: "const_21",
      targetType: "section",
      title: "Article 21",
      subtitle: "Protection of life and personal liberty",
      createdAt: t0,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
});
