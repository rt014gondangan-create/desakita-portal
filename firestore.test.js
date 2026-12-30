const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const VILLAGE_ID = "desa-gondangan";
const ALICE_UID = "alice_uid_01";
const BOB_UID = "bob_uid_02";
const ADMIN_UID = "admin_uid_03";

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

function sampleArticle(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    villageId: VILLAGE_ID,
    authorUid: uid,
    title: "Gotong Royong Pagi Desa Gondangan",
    summary: "Warga bersama-sama membersihkan saluran irigasi desa.",
    content: "Kegiatan gotong royong dimulai pukul 06.30 WIB bersama seluruh warga RT 014.",
    category: "Pembangunan",
    author: "Redaksi Desa",
    authorRole: "Tim Informasi",
    publishedDate: "28 Des 2026",
    readTimeMinutes: 3,
    drawableKey: "gotong_royong",
    featured: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function sampleAnnouncement(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    villageId: VILLAGE_ID,
    authorUid: uid,
    title: "Jadwal Kerja Bakti Akhir Tahun",
    body: "Dimohon seluruh warga RT 014 hadir tepat waktu membawa alat kebersihan.",
    category: "Jadwal",
    priority: "EVENT",
    issuer: "Pengurus RT 014",
    eventDate: "Minggu, 03 Jan 2027",
    location: "Pos Kamling RT 014",
    pinned: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function sampleGalleryItem(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    villageId: VILLAGE_ID,
    authorUid: uid,
    title: "Panen Raya Desa Gondangan",
    caption: "Momen panen raya padi organik bersama kelompok tani.",
    category: "Pertanian",
    photographer: "Tim Dokumentasi",
    dateTaken: "23 Des 2026",
    location: "Sawah Timur",
    drawableKey: "panen_raya",
    aspectRatioHint: 1.25,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test("Public visitors can read village-scoped collections but cannot write or run unfiltered queries", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rt014gondangan@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("news_articles").doc("art_pub").set(sampleArticle(ADMIN_UID)));
  await assertSucceeds(adminDb.collection("announcements").doc("ann_pub").set(sampleAnnouncement(ADMIN_UID)));
  await assertSucceeds(adminDb.collection("gallery_items").doc("gal_pub").set(sampleGalleryItem(ADMIN_UID)));

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  // Aligned filtered reads and direct get succeed publicly
  await assertSucceeds(unauthDb.collection("news_articles").where("villageId", "==", VILLAGE_ID).get());
  await assertSucceeds(unauthDb.collection("news_articles").doc("art_pub").get());
  await assertSucceeds(unauthDb.collection("announcements").where("villageId", "==", VILLAGE_ID).get());
  await assertSucceeds(unauthDb.collection("gallery_items").where("villageId", "==", VILLAGE_ID).get());

  // Unfiltered list queries fail
  await assertFails(unauthDb.collection("news_articles").get());
  await assertFails(unauthDb.collection("announcements").get());
  await assertFails(unauthDb.collection("gallery_items").get());

  // Public visitors cannot write or read private user subcollections
  await assertFails(unauthDb.collection("news_articles").doc("art_x").set(sampleArticle("guest")));
  await assertFails(unauthDb.collection("news_articles").doc("art_pub").update({
    title: "Diubah Pengunjung",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(unauthDb.collection("news_articles").doc("art_pub").delete());
  await assertFails(unauthDb.collection("announcements").doc("ann_x").set(sampleAnnouncement("guest")));
  await assertFails(unauthDb.collection("gallery_items").doc("gal_x").set(sampleGalleryItem("guest")));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
});

test("Only verified admin can create, update, and delete news articles", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rt014gondangan@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "rt014gondangan@gmail.com",
    email_verified: false,
  }).firestore();

  // Regular authenticated user and unverified spoof admin CANNOT create
  await assertFails(bobDb.collection("news_articles").doc("art_bob").set(sampleArticle(BOB_UID)));
  await assertFails(spoofAdminDb.collection("news_articles").doc("art_spoof").set(sampleArticle("spoof_uid")));

  // Verified admin creates valid article
  await assertSucceeds(adminDb.collection("news_articles").doc("art_1").set(sampleArticle(ADMIN_UID)));

  // Reject extra @DocumentId 'id' field, wrong authorUid, non-HTTPS URL, and future timestamp
  await assertFails(adminDb.collection("news_articles").doc("art_2").set(sampleArticle(ADMIN_UID, { id: "art_2" })));
  await assertFails(adminDb.collection("news_articles").doc("art_3").set(sampleArticle(BOB_UID)));
  await assertFails(adminDb.collection("news_articles").doc("art_4").set(sampleArticle(ADMIN_UID, { imageUrl: "http://insecure.example/a.jpg" })));
  await assertFails(adminDb.collection("news_articles").doc("art_5").set(sampleArticle(ADMIN_UID, { createdAt: new Date(Date.now() + 60000) })));

  // Regular user & spoof admin cannot update/delete admin article
  await assertFails(bobDb.collection("news_articles").doc("art_1").update({
    title: "Diubah Orang Lain",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(bobDb.collection("news_articles").doc("art_1").delete());
  await assertFails(spoofAdminDb.collection("news_articles").doc("art_1").delete());

  // Verified admin CAN update & delete
  await assertSucceeds(adminDb.collection("news_articles").doc("art_1").update({
    title: "Gotong Royong Diperbarui",
    featured: false,
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(adminDb.collection("news_articles").doc("art_1").delete());
});

test("Announcements and Gallery items allow public reads and admin-only writes with schema validation", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rt014gondangan@gmail.com",
    email_verified: true,
  }).firestore();

  await assertFails(bobDb.collection("announcements").doc("ann_bob").set(sampleAnnouncement(BOB_UID)));
  await assertSucceeds(adminDb.collection("announcements").doc("ann_1").set(sampleAnnouncement(ADMIN_UID)));
  await assertFails(adminDb.collection("announcements").doc("ann_bad").set(sampleAnnouncement(ADMIN_UID, { priority: "CRITICAL" })));
  await assertSucceeds(bobDb.collection("announcements").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(bobDb.collection("announcements").doc("ann_1").delete());
  await assertSucceeds(adminDb.collection("announcements").doc("ann_1").update({
    pinned: false,
    updatedAt: new Date(Date.now() - 500),
  }));

  await assertFails(bobDb.collection("gallery_items").doc("gal_bob").set(sampleGalleryItem(BOB_UID)));
  await assertSucceeds(adminDb.collection("gallery_items").doc("gal_1").set(sampleGalleryItem(ADMIN_UID, {
    imageUrl: "https://drive.google.com/uc?export=view&id=abc123",
  })));
  await assertFails(adminDb.collection("gallery_items").doc("gal_bad").set(sampleGalleryItem(ADMIN_UID, { aspectRatioHint: 5.0 })));
  await assertSucceeds(bobDb.collection("gallery_items").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(bobDb.collection("gallery_items").doc("gal_1").delete());
  await assertSucceeds(adminDb.collection("gallery_items").doc("gal_1").delete());
});

test("Per-user bookmarks and read announcements remain strictly isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("art_1").set({
    articleId: "art_1",
    createdAt: new Date(Date.now() - 1000),
  }));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("art_1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("art_1").delete());

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("read_announcements").doc("ann_1").set({
    announcementId: "ann_1",
    readAt: new Date(Date.now() - 1000),
  }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("read_announcements").get());
});

test("Officials and RT cash entries allow public reads and strict admin-only writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rt014gondangan@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validOfficial = {
    villageId: VILLAGE_ID,
    authorUid: ADMIN_UID,
    name: "Bpk. Bambang Trihono",
    roleTitle: "Ketua RW",
    scopeLevel: "RW",
    unitLabel: "Tingkat RW",
    notes: "Ketua RW wilayah Gondangan",
    sortOrder: 1,
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(unauthDb.collection("officials").doc("off_x").set(validOfficial));
  await assertFails(bobDb.collection("officials").doc("off_b").set({ ...validOfficial, authorUid: BOB_UID }));
  await assertSucceeds(adminDb.collection("officials").doc("ketua_rw").set(validOfficial));
  await assertFails(adminDb.collection("officials").doc("bad_off").set({ ...validOfficial, scopeLevel: "PROVINSI" }));
  await assertSucceeds(unauthDb.collection("officials").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(unauthDb.collection("officials").get());
  await assertFails(bobDb.collection("officials").doc("ketua_rw").delete());
  await assertSucceeds(adminDb.collection("officials").doc("ketua_rw").update({
    notes: "Diperbarui admin",
    photoUrl: "https://drive.google.com/uc?export=view&id=samplePhoto123",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertFails(adminDb.collection("officials").doc("ketua_rw").update({
    photoUrl: "http://insecure.example/foto.jpg",
    updatedAt: new Date(Date.now() - 400),
  }));

  const validCash = {
    villageId: VILLAGE_ID,
    authorUid: ADMIN_UID,
    title: "Iuran Kas RT Bulan Desember",
    entryType: "INCOME",
    category: "Iuran Warga",
    amount: 500000,
    dateLabel: "28 Des 2026",
    unitLabel: "RT 014",
    note: "Iuran rutin warga",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(unauthDb.collection("rt_cash_entries").doc("kas_x").set(validCash));
  await assertFails(bobDb.collection("rt_cash_entries").doc("kas_b").set({ ...validCash, authorUid: BOB_UID }));
  await assertSucceeds(adminDb.collection("rt_cash_entries").doc("kas_1").set(validCash));
  await assertFails(adminDb.collection("rt_cash_entries").doc("kas_zero").set({ ...validCash, amount: 0 }));
  await assertFails(adminDb.collection("rt_cash_entries").doc("kas_neg").set({ ...validCash, amount: -5000 }));
  await assertFails(adminDb.collection("rt_cash_entries").doc("kas_type").set({ ...validCash, entryType: "TRANSFER" }));
  await assertSucceeds(unauthDb.collection("rt_cash_entries").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(unauthDb.collection("rt_cash_entries").get());
  await assertFails(bobDb.collection("rt_cash_entries").doc("kas_1").delete());
  await assertSucceeds(adminDb.collection("rt_cash_entries").doc("kas_1").update({
    amount: 550000,
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(adminDb.collection("rt_cash_entries").doc("kas_1").delete());
});

test("RW profile and RT units allow public reads and strict admin-only writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rt014gondangan@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validProfile = {
    villageId: VILLAGE_ID,
    authorUid: ADMIN_UID,
    rwTitle: "RW Gondangan",
    chairName: "Bpk. Bambang Trihono",
    vision: "Mewujudkan lingkungan yang rukun, bersih, dan transparan.",
    mission: "Menjaga keamanan lingkungan.\nMemperkuat gotong royong.",
    history: "Berdiri sejak awal perkembangan permukiman Gondangan.",
    areaNote: "Wilayah RW Gondangan",
    mapsUrl: "https://maps.google.com/?q=-7.6,110.6",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(unauthDb.collection("rw_profiles").doc(VILLAGE_ID).set(validProfile));
  await assertFails(bobDb.collection("rw_profiles").doc(VILLAGE_ID).set({ ...validProfile, authorUid: BOB_UID }));
  await assertFails(adminDb.collection("rw_profiles").doc("bad_url").set({ ...validProfile, mapsUrl: "http://maps.google.com" }));
  await assertSucceeds(adminDb.collection("rw_profiles").doc(VILLAGE_ID).set(validProfile));
  await assertSucceeds(unauthDb.collection("rw_profiles").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(unauthDb.collection("rw_profiles").get());
  await assertFails(bobDb.collection("rw_profiles").doc(VILLAGE_ID).delete());
  await assertSucceeds(adminDb.collection("rw_profiles").doc(VILLAGE_ID).update({
    vision: "Lingkungan rukun dan sejahtera.",
    updatedAt: new Date(Date.now() - 500),
  }));

  const validRtUnit = {
    villageId: VILLAGE_ID,
    authorUid: ADMIN_UID,
    unitName: "RT 014",
    locationNote: "Pos Kamling RT 014 Gondangan",
    mapsUrl: "https://maps.app.goo.gl/example123",
    kkCount: 0,
    maleCount: 0,
    femaleCount: 0,
    residentCount: 0,
    sortOrder: 1,
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(unauthDb.collection("rt_units").doc("rt_014").set(validRtUnit));
  await assertFails(bobDb.collection("rt_units").doc("rt_014").set({ ...validRtUnit, authorUid: BOB_UID }));
  await assertFails(adminDb.collection("rt_units").doc("bad_neg").set({ ...validRtUnit, kkCount: -1 }));
  await assertFails(adminDb.collection("rt_units").doc("bad_map").set({ ...validRtUnit, mapsUrl: "javascript:alert(1)" }));
  await assertSucceeds(adminDb.collection("rt_units").doc("rt_014").set(validRtUnit));
  await assertSucceeds(unauthDb.collection("rt_units").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(unauthDb.collection("rt_units").get());
  await assertFails(bobDb.collection("rt_units").doc("rt_014").delete());
  await assertSucceeds(adminDb.collection("rt_units").doc("rt_014").update({
    kkCount: 42,
    maleCount: 70,
    femaleCount: 68,
    residentCount: 138,
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(adminDb.collection("rt_units").doc("rt_014").delete());
});

test("Complaints enforce moderated public reads, signed-in pending creation, and admin-only moderation", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rt014gondangan@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validComplaint = {
    villageId: VILLAGE_ID,
    reporterUid: ALICE_UID,
    reporterName: "Warga RT 014",
    ticketCode: "ADU-1001",
    title: "Lampu jalan depan pos ronda mati",
    description: "Lampu penerangan jalan di dekat pos ronda sudah mati sejak kemarin malam.",
    category: "Infrastruktur",
    unitLabel: "RT 014",
    imageUrl: "https://drive.google.com/uc?export=view&id=sample",
    status: "RECEIVED",
    isPublic: false,
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated cannot submit
  await assertFails(unauthDb.collection("complaints").doc("cmp_u").set(validComplaint));
  // Reporter cannot self-approve or spoof status / reply / reporterUid
  await assertFails(aliceDb.collection("complaints").doc("cmp_pub_spoof").set({ ...validComplaint, isPublic: true }));
  await assertFails(aliceDb.collection("complaints").doc("cmp_stat_spoof").set({ ...validComplaint, status: "RESOLVED" }));
  await assertFails(aliceDb.collection("complaints").doc("cmp_reply_spoof").set({ ...validComplaint, adminReply: "Palsu" }));
  await assertFails(aliceDb.collection("complaints").doc("cmp_uid_spoof").set({ ...validComplaint, reporterUid: BOB_UID }));
  await assertFails(aliceDb.collection("complaints").doc("cmp_http").set({ ...validComplaint, imageUrl: "http://bad.example/a.jpg" }));

  // Valid signed-in citizen submission succeeds (pending moderation)
  await assertSucceeds(aliceDb.collection("complaints").doc("cmp_1").set(validComplaint));

  // Before approval: owner and admin can read; public/bob CANNOT read directly or via unfiltered list
  await assertSucceeds(aliceDb.collection("complaints").where("villageId", "==", VILLAGE_ID).where("reporterUid", "==", ALICE_UID).get());
  await assertSucceeds(adminDb.collection("complaints").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(unauthDb.collection("complaints").doc("cmp_1").get());
  await assertFails(bobDb.collection("complaints").doc("cmp_1").get());
  await assertFails(unauthDb.collection("complaints").where("villageId", "==", VILLAGE_ID).get());

  // Non-admin cannot moderate or change status
  await assertFails(aliceDb.collection("complaints").doc("cmp_1").update({
    isPublic: true,
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertFails(bobDb.collection("complaints").doc("cmp_1").update({
    status: "IN_PROGRESS",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Admin approves & replies
  await assertSucceeds(adminDb.collection("complaints").doc("cmp_1").update({
    status: "IN_PROGRESS",
    isPublic: true,
    adminReply: "Terima kasih laporannya, petugas sedang mengecek lampu.",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Now public guests can read approved complaints via aligned query
  await assertSucceeds(unauthDb.collection("complaints").where("villageId", "==", VILLAGE_ID).where("isPublic", "==", true).get());
  await assertSucceeds(unauthDb.collection("complaints").doc("cmp_1").get());

  // Once public / in progress, reporter cannot delete; admin can
  await assertFails(aliceDb.collection("complaints").doc("cmp_1").delete());
  await assertSucceeds(adminDb.collection("complaints").doc("cmp_1").delete());

  // Pending private complaint CAN be cancelled by its owner
  await assertSucceeds(aliceDb.collection("complaints").doc("cmp_cancel").set({
    ...validComplaint,
    ticketCode: "ADU-1002",
  }));
  await assertSucceeds(aliceDb.collection("complaints").doc("cmp_cancel").delete());
});

test("Letter requests remain strictly private to requester and admin with status workflow validation", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rt014gondangan@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validLetter = {
    villageId: VILLAGE_ID,
    requesterUid: ALICE_UID,
    requesterName: "Siti Aminah",
    ticketCode: "SRT-10294",
    letterType: "Pengantar Berobat",
    purpose: "Memerlukan surat pengantar berobat ke Puskesmas Kecamatan untuk pemeriksaan rutin.",
    unitLabel: "RT 014",
    status: "RECEIVED",
    createdAt: ts,
    updatedAt: ts,
  };

  const validProposal = {
    ...validLetter,
    ticketCode: "SRT-10295",
    letterType: "Proposal Pengajuan Dana",
    purpose: "Pengajuan bantuan dana perbaikan saluran drainase gang timur RT 014.",
    requestedAmount: 2500000,
    attachmentUrl: "https://drive.google.com/file/d/sampleProposal/view",
  };

  // Unauthenticated cannot create or read
  await assertFails(unauthDb.collection("letter_requests").doc("ltr_u").set(validLetter));
  await assertFails(unauthDb.collection("letter_requests").where("villageId", "==", VILLAGE_ID).get());

  // Reject spoofing status, letterNumber, adminNote, uid, type, negative amount, http url
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_stat").set({ ...validLetter, status: "READY" }));
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_num").set({ ...validLetter, letterNumber: "001/RW/2026" }));
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_note").set({ ...validLetter, adminNote: "Disetujui" }));
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_uid").set({ ...validLetter, requesterUid: BOB_UID }));
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_type").set({ ...validLetter, letterType: "Surat Bebas" }));
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_neg").set({ ...validProposal, requestedAmount: -100 }));
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_http").set({ ...validProposal, attachmentUrl: "http://bad.example/file.pdf" }));

  // Valid creations succeed
  await assertSucceeds(aliceDb.collection("letter_requests").doc("ltr_1").set(validLetter));
  await assertSucceeds(aliceDb.collection("letter_requests").doc("ltr_prop").set(validProposal));

  // Strictly private reads: owner & admin succeed; unauth & Bob FAIL
  await assertSucceeds(aliceDb.collection("letter_requests").where("villageId", "==", VILLAGE_ID).where("requesterUid", "==", ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("letter_requests").doc("ltr_1").get());
  await assertSucceeds(adminDb.collection("letter_requests").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(unauthDb.collection("letter_requests").doc("ltr_1").get());
  await assertFails(bobDb.collection("letter_requests").doc("ltr_1").get());
  await assertFails(bobDb.collection("letter_requests").where("villageId", "==", VILLAGE_ID).get());

  // Non-admin cannot update status or issue letter number
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_1").update({
    status: "READY",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertFails(bobDb.collection("letter_requests").doc("ltr_1").update({
    adminNote: "Ilegal",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Admin processes letter request & issues letter number
  await assertSucceeds(adminDb.collection("letter_requests").doc("ltr_1").update({
    status: "READY",
    letterNumber: "014/RW-GDG/XII/2026",
    adminNote: "Surat siap diambil di rumah Ketua RW mulai pukul 19.00 WIB dengan membawa KK/KTP asli.",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Once processed (READY), owner cannot delete; admin can delete
  await assertFails(aliceDb.collection("letter_requests").doc("ltr_1").delete());
  await assertSucceeds(adminDb.collection("letter_requests").doc("ltr_1").delete());

  // Owner CAN cancel pending RECEIVED request
  await assertSucceeds(aliceDb.collection("letter_requests").doc("ltr_prop").delete());
});

test("Lapak Warga enforces moderated public reads, WhatsApp validation, and owner/admin controls", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rt014gondangan@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validItem = {
    villageId: VILLAGE_ID,
    ownerUid: ALICE_UID,
    title: "Nasi Liwet & Gorengan Bu Sari",
    description: "Melayani pesanan nasi liwet kotak, gorengan hangat, dan jajanan pasar untuk acara warga.",
    category: "Kuliner",
    price: 15000,
    unitLabel: "RT 014 Gondangan",
    sellerName: "Bu Sari",
    whatsappNumber: "081234567890",
    imageUrl: "https://drive.google.com/uc?export=view&id=lapakPhoto1",
    drawableKey: "posyandu_warga",
    isAvailable: true,
    isApproved: false,
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauth cannot submit
  await assertFails(unauthDb.collection("lapak_items").doc("lpk_u").set(validItem));
  // Resident cannot self-approve, spoof owner, use invalid phone, negative price, or http URL
  await assertFails(aliceDb.collection("lapak_items").doc("lpk_app").set({ ...validItem, isApproved: true }));
  await assertFails(aliceDb.collection("lapak_items").doc("lpk_uid").set({ ...validItem, ownerUid: BOB_UID }));
  await assertFails(aliceDb.collection("lapak_items").doc("lpk_wa").set({ ...validItem, whatsappNumber: "abc123" }));
  await assertFails(aliceDb.collection("lapak_items").doc("lpk_neg").set({ ...validItem, price: -500 }));
  await assertFails(aliceDb.collection("lapak_items").doc("lpk_http").set({ ...validItem, imageUrl: "http://bad.example/a.jpg" }));

  // Valid resident submission succeeds (pending approval)
  await assertSucceeds(aliceDb.collection("lapak_items").doc("lpk_1").set(validItem));

  // Pending item is private to owner & admin; public/bob cannot read
  await assertSucceeds(aliceDb.collection("lapak_items").where("villageId", "==", VILLAGE_ID).where("ownerUid", "==", ALICE_UID).get());
  await assertSucceeds(adminDb.collection("lapak_items").where("villageId", "==", VILLAGE_ID).get());
  await assertFails(unauthDb.collection("lapak_items").doc("lpk_1").get());
  await assertFails(bobDb.collection("lapak_items").doc("lpk_1").get());

  // Owner cannot self-approve, but CAN toggle availability/price
  await assertFails(aliceDb.collection("lapak_items").doc("lpk_1").update({
    isApproved: true,
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(aliceDb.collection("lapak_items").doc("lpk_1").update({
    price: 16000,
    isAvailable: false,
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertFails(bobDb.collection("lapak_items").doc("lpk_1").update({
    price: 1000,
    updatedAt: new Date(Date.now() - 500),
  }));

  // Admin approves listing -> public visitors can browse via aligned query
  await assertSucceeds(adminDb.collection("lapak_items").doc("lpk_1").update({
    isApproved: true,
    isAvailable: true,
    updatedAt: new Date(Date.now() - 400),
  }));
  await assertSucceeds(unauthDb.collection("lapak_items").where("villageId", "==", VILLAGE_ID).where("isApproved", "==", true).get());
  await assertSucceeds(unauthDb.collection("lapak_items").doc("lpk_1").get());

  // Admin can directly publish an approved listing
  await assertSucceeds(adminDb.collection("lapak_items").doc("lpk_admin").set({
    ...validItem,
    ownerUid: ADMIN_UID,
    isApproved: true,
    whatsappNumber: "+6281234567891",
  }));

  // Bob cannot delete Alice's listing; Alice & Admin can delete
  await assertFails(bobDb.collection("lapak_items").doc("lpk_1").delete());
  await assertSucceeds(aliceDb.collection("lapak_items").doc("lpk_1").delete());
  await assertSucceeds(adminDb.collection("lapak_items").doc("lpk_admin").delete());
});

