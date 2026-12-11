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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: cannot list, get, or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("savedLinks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("history").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("growthMetrics").get());

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("savedLinks").doc("link_1").set({
      userId: ALICE_UID,
      title: "My Video",
      url: "https://youtube.com/shorts/abc123def45",
      linkType: "YOUTUBE_SHORTS",
      videoId: "abc123def45",
      panelUrls: ["https://youtube.com/shorts/abc123def45"],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner: SavedLink CRUD and validation bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  const linkRef = aliceDb.collection("users").doc(ALICE_UID).collection("savedLinks").doc("link_1");

  // Valid create matching Kotlin payload (no `id` field)
  await assertSucceeds(
    linkRef.set({
      userId: ALICE_UID,
      title: "Creator Workspace",
      url: "https://example.com",
      linkType: "WORKSPACE",
      videoId: "",
      panelUrls: ["https://example.com", "https://news.ycombinator.com"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid list query on user-scoped subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedLinks").orderBy("createdAt", "desc").get()
  );

  // Valid partial update
  await assertSucceeds(
    linkRef.update({
      title: "Updated Workspace",
      updatedAt: updated,
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    linkRef.update({
      title: "Hacked",
      isVerified: true,
      updatedAt: updated,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    linkRef.update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject @DocumentId `id` field inside body
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedLinks").doc("link_2").set({
      id: "link_2",
      userId: ALICE_UID,
      title: "Bad ID Field",
      url: "https://example.com",
      linkType: "WEBSITE",
      videoId: "",
      panelUrls: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedLinks").doc("link_future").set({
      userId: ALICE_UID,
      title: "Future",
      url: "https://example.com",
      linkType: "WEBSITE",
      videoId: "",
      panelUrls: [],
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid delete
  await assertSucceeds(linkRef.delete());
});

test("Authenticated owner: HistoryEntry create, list, delete, and update blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const histRef = aliceDb.collection("users").doc(ALICE_UID).collection("history").doc("hist_1");

  await assertSucceeds(
    histRef.set({
      userId: ALICE_UID,
      title: "Sample Short",
      url: "https://youtube.com/shorts/dQw4w9WgXcQ",
      entryType: "YOUTUBE_SHORTS",
      videoId: "dQw4w9WgXcQ",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("history").orderBy("createdAt", "desc").get()
  );

  await assertFails(histRef.update({ title: "Mutated" }));
  await assertSucceeds(histRef.delete());
});

test("Authenticated owner: GrowthMetric create, update, bounds, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  const metricRef = aliceDb.collection("users").doc(ALICE_UID).collection("growthMetrics").doc("metric_1");

  await assertSucceeds(
    metricRef.set({
      userId: ALICE_UID,
      label: "Tech Short #1",
      videoUrl: "https://youtube.com/shorts/dQw4w9WgXcQ",
      videoId: "dQw4w9WgXcQ",
      contentType: "SHORTS",
      genuineViews: 1420,
      subscribers: 350,
      likesCount: 112,
      ctrPercent: 6.8,
      avgViewDurationSec: 28,
      notes: "Strong 2s visual hook",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid update
  await assertSucceeds(
    metricRef.update({
      genuineViews: 1850,
      subscribers: 375,
      updatedAt: updated,
    })
  );

  // Reject negative views
  await assertFails(
    metricRef.update({
      genuineViews: -10,
      updatedAt: updated,
    })
  );

  // Reject CTR > 100
  await assertFails(
    metricRef.update({
      ctrPercent: 120.5,
      updatedAt: updated,
    })
  );

  // Cross-user isolation: Bob cannot read, list, update, or delete Alice's data
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("growthMetrics").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("growthMetrics").doc("metric_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("growthMetrics").doc("metric_1").update({
      genuineViews: 999999,
      updatedAt: updated,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("growthMetrics").doc("metric_1").delete());
});
