const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "hdtaninew99@gmail.com";
const OTHER_EMAIL = "petani.lain@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validFarmerPayload(phone = "6281234567890", overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    fullName: "Budi Santoso",
    whatsapp: phone,
    village: "Sukamaju",
    district: "Cibinong",
    regency: "Bogor",
    province: "Jawa Barat",
    commodities: ["Padi", "Jagung"],
    landArea: 1.5,
    landUnit: "Hektar (ha)",
    consentAccepted: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function adminContext() {
  return testEnv.authenticatedContext("admin_uid_1", {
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Public user: can create valid farmer registration without login", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const phone = "6281234567890";
  await assertSucceeds(
    db.collection("farmers").doc(phone).set(validFarmerPayload(phone))
  );
});

test("Public user: can create with optional otherCommodity", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const phone = "6285611122233";
  await assertSucceeds(
    db
      .collection("farmers")
      .doc(phone)
      .set(validFarmerPayload(phone, { commodities: ["Lainnya"], otherCommodity: "Porang" }))
  );
});

test("Public user: CANNOT read, list, update, or delete farmers", async () => {
  const phone = "6281234567890";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("farmers").doc(phone).set(validFarmerPayload(phone));
  });

  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("farmers").doc(phone).get());
  await assertFails(db.collection("farmers").get());
  await assertFails(
    db.collection("farmers").doc(phone).update({
      fullName: "Hacker",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(db.collection("farmers").doc(phone).delete());
});

test("Public user: duplicate WhatsApp registration is blocked atomically", async () => {
  const phone = "6281299988877";
  const db = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(
    db.collection("farmers").doc(phone).set(validFarmerPayload(phone))
  );
  // Second attempt with same normalized WhatsApp ID evaluates as update -> DENIED
  await assertFails(
    db.collection("farmers").doc(phone).set(validFarmerPayload(phone, { fullName: "Duplikat" }))
  );
});

test("Public user: invalid payloads are rejected", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  // Missing consent
  await assertFails(
    db.collection("farmers").doc("6281234567891").set(
      validFarmerPayload("6281234567891", { consentAccepted: false })
    )
  );
  // Phone ID mismatch
  await assertFails(
    db.collection("farmers").doc("6281234567892").set(
      validFarmerPayload("6281234567893")
    )
  );
  // Invalid phone format (08 instead of 628)
  await assertFails(
    db.collection("farmers").doc("081234567890").set(
      validFarmerPayload("081234567890")
    )
  );
  // Empty commodities
  await assertFails(
    db.collection("farmers").doc("6281234567894").set(
      validFarmerPayload("6281234567894", { commodities: [] })
    )
  );
  // Ghost field / @DocumentId id leaked
  await assertFails(
    db.collection("farmers").doc("6281234567895").set(
      validFarmerPayload("6281234567895", { id: "6281234567895" })
    )
  );
  // Tampered future timestamp
  await assertFails(
    db.collection("farmers").doc("6281234567896").set(
      validFarmerPayload("6281234567896", { createdAt: new Date(Date.now() + 60000) })
    )
  );
});

test("Non-admin or unverified email CANNOT read/update/delete", async () => {
  const phone = "6281234567890";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("farmers").doc(phone).set(validFarmerPayload(phone));
  });

  const otherDb = testEnv.authenticatedContext("other_uid", {
    email: OTHER_EMAIL,
    email_verified: true,
  }).firestore();
  await assertFails(otherDb.collection("farmers").get());
  await assertFails(otherDb.collection("farmers").doc(phone).get());
  await assertFails(otherDb.collection("farmers").doc(phone).delete());

  // Spoofed unverified admin email MUST fail
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofAdminDb.collection("farmers").get());
  await assertFails(spoofAdminDb.collection("farmers").doc(phone).delete());
});

test("Verified admin (hdtaninew99@gmail.com): full read, list, update, delete", async () => {
  const phone = "6281234567890";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("farmers").doc(phone).set(validFarmerPayload(phone));
  });

  const db = adminContext().firestore();
  await assertSucceeds(db.collection("farmers").doc(phone).get());
  await assertSucceeds(db.collection("farmers").get());

  // Valid partial update (preserves createdAt and whatsapp)
  await assertSucceeds(
    db.collection("farmers").doc(phone).update({
      fullName: "Budi Santoso Edit",
      landArea: 2.5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    db.collection("farmers").doc(phone).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject invalid landArea
  await assertFails(
    db.collection("farmers").doc(phone).update({
      landArea: -5,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertSucceeds(db.collection("farmers").doc(phone).delete());
});

test("Settings collection: strictly admin-only", async () => {
  const publicDb = testEnv.unauthenticatedContext().firestore();
  const db = adminContext().firestore();
  const payload = {
    registrationUrl: "https://ais-pre-czhhr3hp2cnfg5h47w6k6n-1049475207652.asia-northeast1.run.app",
    updatedAt: new Date(Date.now() - 1000),
  };

  await assertFails(publicDb.collection("settings").doc("qr_config").get());
  await assertFails(publicDb.collection("settings").doc("qr_config").set(payload));
  await assertSucceeds(db.collection("settings").doc("qr_config").set(payload));
  await assertSucceeds(db.collection("settings").doc("qr_config").get());
  await assertSucceeds(
    db.collection("settings").doc("qr_config").update({
      registrationUrl: "https://hdtani.id/daftar",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
