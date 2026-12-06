const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "nursaidnasirdinov227@gmail.com";
const ADMIN_UID = "admin_nursaid";
const SECONDARY_ADMIN_UID = "admin_staff_1";
const VISITOR_UID = "visitor_123";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext(uid = ADMIN_UID, email = ADMIN_EMAIL, emailVerified = true) {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: emailVerified,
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

test("Site settings: public can get main, only verified admin can write", async () => {
  const now = new Date(Date.now() - 1000);
  const settingsPayload = {
    heroTitle: "Kelajagingni IT bilan yarat!",
    heroDescription: "Campus IT Academy — zamonaviy texnologiyalar o'quv markazi.",
    mainSlogan: "Kelajagingni bugundan yarat!",
    secondarySlogan: "Zamonaviy bilimlar. Cheksiz imkoniyatlar.",
    aboutTitle: "Biz haqimizda",
    aboutDescription: "Zamonaviy bilim va amaliy ko'nikmalar markazi.",
    mission: "Yoshlarga sifatli IT ta'lim berish.",
    vision: "Xalqaro darajadagi mutaxassislar tayyorlash.",
    learningEnvironment: "Zamonaviy kompyuter sinflari va laboratoriyalar.",
    academyPhotos: [],
    stats: [{ label: "Yo'nalishlar", value: 4 }],
    phonePrimary: "+998 93 263 34 56",
    phoneSecondary: "+998 93 038 25 24",
    telegramAdmin: "@Campus_LC_admin",
    telegramChannel: "@Campus_AYTI_academy",
    mapsUrl: "https://maps.app.goo.gl/qNVE2dnvfTCQ53LX6",
    address: "Campus IT Academy",
    footerDescription: "Kelajagingni bugundan yarat!",
    copyrightText: "© 2026 Campus IT Academy",
    updatedAt: now,
  };

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const spoofedAdminDb = adminContext("spoof_uid", ADMIN_EMAIL, false).firestore();
  const visitorDb = adminContext(VISITOR_UID, "student@gmail.com", true).firestore();
  const realAdminDb = adminContext().firestore();

  await assertFails(unauthDb.collection("site_settings").doc("main").set(settingsPayload));
  await assertFails(spoofedAdminDb.collection("site_settings").doc("main").set(settingsPayload));
  await assertFails(visitorDb.collection("site_settings").doc("main").set(settingsPayload));
  await assertSucceeds(realAdminDb.collection("site_settings").doc("main").set(settingsPayload));

  // Public visitor can read main settings, cannot list collection
  await assertSucceeds(unauthDb.collection("site_settings").doc("main").get());
  await assertFails(unauthDb.collection("site_settings").get());
});

test("Courses: public sees only published; admin manages all and cannot inject id", async () => {
  const past = new Date(Date.now() - 5000);
  const adminDb = adminContext().firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const publishedCourse = {
    title: "DASTURLASH",
    shortDescription: "Zamonaviy dasturlash tillari va web texnologiyalarini o'rganing.",
    fullDescription: "To'liq amaliy dasturlash kursi.",
    imageUrl: "",
    priceText: "",
    durationText: "",
    scheduleText: "",
    ageGroupText: "",
    iconKey: "code",
    displayOrder: 1,
    published: true,
    createdAt: past,
    updatedAt: past,
  };

  const draftCourse = {
    ...publishedCourse,
    title: "YASHIRIN KURS",
    displayOrder: 2,
    published: false,
  };

  await assertSucceeds(adminDb.collection("courses").doc("course_prog").set(publishedCourse));
  await assertSucceeds(adminDb.collection("courses").doc("course_draft").set(draftCourse));

  // Reject @DocumentId "id" key in body
  await assertFails(
    adminDb.collection("courses").doc("course_bad").set({ ...publishedCourse, id: "course_bad" })
  );

  // Public filtered query succeeds; unfiltered query fails; draft get fails
  await assertSucceeds(unauthDb.collection("courses").where("published", "==", true).get());
  await assertFails(unauthDb.collection("courses").get());
  await assertFails(unauthDb.collection("courses").doc("course_draft").get());

  // Partial update preserves createdAt
  await assertSucceeds(
    adminDb.collection("courses").doc("course_prog").update({
      title: "DASTURLASH PRO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    adminDb.collection("courses").doc("course_prog").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Gallery: public sees only published posts; admin creates, edits, toggles publish, deletes", async () => {
  const past = new Date(Date.now() - 5000);
  const adminDb = adminContext().firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const photoPost = {
    title: "Robototexnika darsidan lavha",
    description: "O'quvchilar yangi sensorli robot yig'ishmoqda.",
    category: "Robototexnika",
    mediaType: "photo",
    mediaUrl: "https://example.com/photo.jpg",
    publishedDateText: "06.12.2026",
    published: true,
    createdAt: past,
    updatedAt: past,
  };

  const draftVideo = {
    ...photoPost,
    title: "AI loyihalar taqdimoti",
    category: "Sun'iy intellekt",
    mediaType: "video",
    published: false,
  };

  await assertSucceeds(adminDb.collection("gallery").doc("gal_1").set(photoPost));
  await assertSucceeds(adminDb.collection("gallery").doc("gal_2").set(draftVideo));

  await assertSucceeds(unauthDb.collection("gallery").where("published", "==", true).get());
  await assertFails(unauthDb.collection("gallery").get());
  await assertFails(unauthDb.collection("gallery").doc("gal_2").get());
  await assertFails(unauthDb.collection("gallery").doc("gal_1").delete());

  // Admin publishes draft video and deletes post
  await assertSucceeds(
    adminDb.collection("gallery").doc("gal_2").update({
      published: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(unauthDb.collection("gallery").doc("gal_2").get());
  await assertSucceeds(adminDb.collection("gallery").doc("gal_1").delete());
});

test("Advantages: public reads published; admin updates", async () => {
  const past = new Date(Date.now() - 5000);
  const adminDb = adminContext().firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(
    adminDb.collection("advantages").doc("adv_1").set({
      title: "Zamonaviy IT bilimlar",
      description: "Eng so'nggi texnologiyalar asosida o'quv dasturi.",
      iconKey: "school",
      displayOrder: 1,
      published: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(unauthDb.collection("advantages").where("published", "==", true).get());
  await assertFails(unauthDb.collection("advantages").doc("adv_1").update({ title: "Hacked" }));
});

test("Contact messages: public can create unread inquiry, only admin can read/update/delete", async () => {
  const past = new Date(Date.now() - 2000);
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const visitorDb = adminContext(VISITOR_UID, "user@gmail.com", true).firestore();
  const adminDb = adminContext().firestore();

  const validMsg = {
    fullName: "Azizbek Karimov",
    phone: "+998 90 123 45 67",
    courseName: "DASTURLASH",
    message: "Dasturlash kursiga yozilmoqchiman.",
    read: false,
    createdAt: past,
    updatedAt: past,
  };

  await assertSucceeds(unauthDb.collection("contact_messages").doc("msg_1").set(validMsg));
  // Cannot create already-read message or inject ghost field
  await assertFails(
    unauthDb.collection("contact_messages").doc("msg_2").set({ ...validMsg, read: true })
  );
  await assertFails(
    unauthDb.collection("contact_messages").doc("msg_3").set({ ...validMsg, isAdmin: true })
  );

  // Non-admin PII access denied
  await assertFails(unauthDb.collection("contact_messages").doc("msg_1").get());
  await assertFails(visitorDb.collection("contact_messages").get());
  await assertFails(visitorDb.collection("contact_messages").doc("msg_1").get());

  // Admin can list, mark as read, delete
  await assertSucceeds(adminDb.collection("contact_messages").get());
  await assertSucceeds(
    adminDb.collection("contact_messages").doc("msg_1").update({
      read: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(adminDb.collection("contact_messages").doc("msg_1").delete());
});

test("Secondary admin in admin_users gains admin privileges", async () => {
  const past = new Date(Date.now() - 3000);
  const superAdminDb = adminContext().firestore();
  const secondaryDb = adminContext(SECONDARY_ADMIN_UID, "staff@campus.uz", true).firestore();

  // Non-admin cannot self-register as admin
  await assertFails(
    secondaryDb.collection("admin_users").doc(SECONDARY_ADMIN_UID).set({
      email: "staff@campus.uz",
      displayName: "Staff",
      role: "admin",
      createdAt: past,
    })
  );

  // Bootstrapped admin authorizes staff
  await assertSucceeds(
    superAdminDb.collection("admin_users").doc(SECONDARY_ADMIN_UID).set({
      email: "staff@campus.uz",
      displayName: "Staff",
      role: "admin",
      createdAt: past,
    })
  );

  // Now secondary admin can manage courses and read contact messages
  await assertSucceeds(secondaryDb.collection("courses").get());
  await assertSucceeds(secondaryDb.collection("contact_messages").get());
});
