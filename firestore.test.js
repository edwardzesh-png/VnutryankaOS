const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_vnutryanka";
const BOB_UID = "bob_atelier";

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

test("Unauthenticated user: denied across profiles, themes, backups, and chatRooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("chatRooms").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      activeThemeId: "vnutryanka_ink",
      darkMode: false,
      accentHex: "#7B2CBF",
      iconShape: "STAMP",
      fontStyle: "Playfair Display",
      gridIndex: 0,
      transitionStyle: "Slide",
      minimalMode: false,
      gpuSaverMode: false,
      lockScreenIndex: 0,
      wallpaperStyle: "StampInk",
      gestures: { swipeUp: "DRAWER" },
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("User profile: owner create, partial update, cross-user denial, and ghost field denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      activeThemeId: "vnutryanka_ink",
      darkMode: false,
      accentHex: "#7B2CBF",
      iconShape: "STAMP",
      fontStyle: "Playfair Display",
      gridIndex: 1,
      transitionStyle: "Depth",
      minimalMode: false,
      gpuSaverMode: false,
      lockScreenIndex: 0,
      wallpaperStyle: "StampInk",
      gestures: { swipeUp: "DRAWER", doubleTap: "LOCK" },
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      minimalMode: true,
      gpuSaverMode: true,
      gridIndex: 4,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      minimalMode: false,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Ghost field & future timestamp denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      minimalMode: false,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Subcollections: folders, customThemes, widgets, extensions, backups enforce owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("folders").doc("fld_1").set({
      userId: ALICE_UID,
      name: "Мастерская",
      colorHex: "#7B2CBF",
      packageNames: ["com.android.settings"],
      pageIndex: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customThemes").doc("thm_1").set({
      userId: ALICE_UID,
      name: "Мой оттиск",
      darkMode: false,
      backgroundHex: "#F7F5F0",
      surfaceHex: "#ECE8DF",
      inkHex: "#141316",
      accentHex: "#C81D25",
      iconShape: "STAMP",
      fontKey: "Playfair Display",
      wallpaperPattern: "InkRipples",
      stickerLabels: ["ВНУТРЯНКА", "EST. 2026"],
      crossPlatformTarget: "Android + Web + Desktop",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("widgets").doc("wdg_1").set({
      userId: ALICE_UID,
      title: "Studio Clock",
      widgetType: "CLOCK_STAMP",
      developerName: "ThirdPartyDev",
      accentHex: "#7B2CBF",
      bodyText: "2026 Art Workshop",
      spanCols: 2,
      spanRows: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("extensions").doc("ext_1").set({
      userId: ALICE_UID,
      name: "Halftone Stamp Pack",
      category: "FILTER_PACK",
      version: "1.0.0",
      author: "Vnutryanka",
      enabled: true,
      configValues: { intensity: "0.8" },
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").doc("bkp_1").set({
      userId: ALICE_UID,
      label: "Перед экспериментом",
      deviceName: "Pixel 9",
      activeThemeId: "vnutryanka_ink",
      gridIndex: 0,
      summary: "Светлая печать + 2 папки",
      snapshotData: { minimalMode: false, gpuSaverMode: false },
      createdAt: past,
      updatedAt: past,
    })
  );

  // List subcollections allowed for owner, denied for Bob
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("customThemes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("customThemes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("backups").get());
});

test("Collaborative chatRooms: invite code join, member messaging, non-member denial, and filtered list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const roomId = "VN-2026-ART";

  await assertSucceeds(
    aliceDb.collection("chatRooms").doc(roomId).set({
      ownerId: ALICE_UID,
      title: "Арт-мастерская Внутрянка",
      inviteCode: roomId,
      sharedThemeName: "Внутрянка · Печать",
      memberUids: [ALICE_UID],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Unfiltered list on chatRooms must fail; filtered query succeeds for Alice
  await assertFails(aliceDb.collection("chatRooms").get());
  await assertSucceeds(
    aliceDb.collection("chatRooms").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Bob cannot read room or write message before joining
  await assertFails(bobDb.collection("chatRooms").doc(roomId).get());
  await assertFails(
    bobDb.collection("chatRooms").doc(roomId).collection("messages").doc("msg_bad").set({
      roomId,
      senderId: BOB_UID,
      senderName: "Bob",
      text: "Intruder",
      sharedPresetName: "",
      sharedAccentHex: "",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob joins via invite code (roomId)
  await assertSucceeds(
    bobDb.collection("chatRooms").doc(roomId).update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Now Bob can read room and post message
  await assertSucceeds(bobDb.collection("chatRooms").doc(roomId).get());
  await assertSucceeds(
    bobDb.collection("chatRooms").doc(roomId).collection("messages").doc("msg_1").set({
      roomId,
      senderId: BOB_UID,
      senderName: "Bob",
      text: "Зацените пресет с красным шаром!",
      sharedPresetName: "Алый прожектор",
      sharedAccentHex: "#C81D25",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: new Date(Date.now() - 300),
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Member-filtered message query succeeds
  await assertSucceeds(
    aliceDb.collection("chatRooms").doc(roomId).collection("messages")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );
});

test("App categories: owner create/update/list, invalid category & ghost field rejection, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 4000);
  const entryRef = aliceDb.collection("users").doc(ALICE_UID).collection("appCategories").doc("org_telegram_messenger");

  await assertSucceeds(
    entryRef.set({
      userId: ALICE_UID,
      packageName: "org.telegram.messenger",
      appLabel: "Telegram",
      category: "SOCIAL",
      source: "android_meta",
      manualOverride: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid manual reclassification update preserving createdAt, userId, and packageName
  await assertSucceeds(
    entryRef.update({
      category: "PRODUCTIVITY",
      source: "manual",
      manualOverride: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid category value must fail
  await assertFails(
    entryRef.update({
      category: "INVALID_BUCKET",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Ghost field must fail
  await assertFails(
    entryRef.update({
      secretFlag: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Cross-user read & write must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("appCategories").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("appCategories").doc("org_telegram_messenger").update({
      category: "GAMES",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Owner list succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("appCategories").get());
});

