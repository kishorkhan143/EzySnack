const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_rmn_101";
const BOB_UID = "bob_rmn_202";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = (offsetMs = 5000) => new Date(Date.now() - offsetMs);
const futureDate = () => new Date(Date.now() + 60000);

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

test("Unauthenticated user cannot read or write private collections or orders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("catalog_products").where("active", "==", true).get());
});

test("User profile: owner create, partial update, and cross-user/ghost-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Meenakshi",
      email: "meenakshi@example.com",
      phone: "9842100123",
      preferredTheme: "NATURAL_GREEN",
      preferredLanguage: "en",
      followSeasonalTheme: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredTheme: "LUXE_GOLD",
      preferredLanguage: "ta",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read/write blocked (PII isolation)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: pastDate(500),
    })
  );

  // Ghost field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "FutureUser",
      updatedAt: futureDate(),
    })
  );
});

test("User subcollections: addresses, cart_items, wishlist, notifications, support_tickets", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  // Address
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      userId: ALICE_UID,
      label: "Home",
      recipientName: "Karthik",
      phone: "9842112233",
      streetLine: "14 Bharathi Nagar, Kenikarai",
      landmark: "Near Palace Road",
      city: "Ramanathapuram",
      pincode: "623501",
      latitude: 9.3639,
      longitude: 78.8395,
      defaultAddress: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );

  // Cart item (paise integer check, no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart_items").doc("ghee_500ml").set({
      userId: ALICE_UID,
      productId: "prod_cow_ghee",
      variantSku: "ghee_500ml",
      variantLabel: "500 ml",
      productNameEn: "Pure Cow Ghee",
      productNameTa: "சுத்தமான பசு நெய்",
      imageKey: "cow_ghee",
      quantity: 2,
      unitPricePaise: 42500,
      mrpPaise: 50000,
      gstPercent: 12,
      hsnCode: "04059020",
      discountPercent: 15,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart_items").doc("ghee_500ml").update({
      quantity: 3,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart_items").doc("bad_item").set({
      id: "bad_item",
      userId: ALICE_UID,
      productId: "prod_cow_ghee",
      variantSku: "ghee_500ml",
      variantLabel: "500 ml",
      productNameEn: "Pure Cow Ghee",
      productNameTa: "சுத்தமான பசு நெய்",
      imageKey: "cow_ghee",
      quantity: 1,
      unitPricePaise: 42500,
      mrpPaise: 50000,
      gstPercent: 12,
      hsnCode: "04059020",
      discountPercent: 15,
      updatedAt: ts,
    })
  );

  // Wishlist
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("prod_palkova").set({
      userId: ALICE_UID,
      productId: "prod_palkova",
      addedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").get()
  );

  // Notifications
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      userId: ALICE_UID,
      title: "Order Placed",
      body: "Your Sweety order is confirmed.",
      category: "ORDER",
      readFlag: false,
      orderId: "ord_101",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({
      readFlag: true,
    })
  );

  // Support ticket
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_tickets").doc("tkt_1").set({
      userId: ALICE_UID,
      subject: "Delivery slot change",
      message: "Please deliver before 9 AM tomorrow.",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Orders: filtered query, COD cap enforcement, cancellation, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  const validOrder = {
    userId: ALICE_UID,
    idempotencyKey: "idem-rmn-12345678",
    orderNumber: "SWT-2026-0001",
    items: [
      {
        productId: "prod_cow_ghee",
        variantSku: "ghee_500ml",
        variantLabel: "500 ml",
        nameEn: "Pure Cow Ghee",
        nameTa: "சுத்தமான பசு நெய்",
        quantity: 1,
        unitPricePaise: 42500,
        mrpPaise: 50000,
        gstPercent: 12,
        hsnCode: "04059020",
        imageKey: "cow_ghee",
      },
    ],
    subtotalPaise: 42500,
    discountPaise: 6375,
    couponCode: "RAMNAD15",
    gstPaise: 4335,
    deliveryFeePaise: 0,
    totalPaise: 40460,
    deliverySlot: "Today, 5:00 PM - 8:00 PM",
    addressSummary: "14 Bharathi Nagar, Ramanathapuram - 623501",
    pincode: "623501",
    paymentMethod: "UPI",
    paymentStatus: "PAID",
    orderStatus: "PLACED",
    refundStatus: "NONE",
    createdAt: ts,
    updatedAt: ts,
  };

  // Idempotency existence check on non-existent order doc succeeds before creation
  await assertSucceeds(aliceDb.collection("orders").doc("ord_101").get());
  await assertSucceeds(aliceDb.collection("orders").doc("ord_101").set(validOrder));

  // COD cap (> ₹2,000 = 200000 paise) rejected
  await assertFails(
    aliceDb.collection("orders").doc("ord_cod_over").set({
      ...validOrder,
      idempotencyKey: "idem-cod-99999999",
      paymentMethod: "COD",
      paymentStatus: "COD_PENDING",
      totalPaise: 250000,
    })
  );

  // Scoped query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("orders").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("orders").get());
  await assertFails(bobDb.collection("orders").doc("ord_101").get());

  // Cannot tamper with financial totals
  await assertFails(
    aliceDb.collection("orders").doc("ord_101").update({
      totalPaise: 100,
      updatedAt: pastDate(1000),
    })
  );

  // Owner can cancel an early-stage order
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_101").update({
      orderStatus: "CANCELLED",
      refundStatus: "INITIATED",
      paymentStatus: "REFUND_INITIATED",
      cancellationReason: "Changed delivery plan",
      updatedAt: pastDate(1000),
    })
  );

  // Terminal state lock: once CANCELLED, no further updates allowed
  await assertFails(
    aliceDb.collection("orders").doc("ord_101").update({
      orderStatus: "PLACED",
      updatedAt: pastDate(500),
    })
  );
});

test("Product reviews & read-only storefront collections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("product_reviews").doc("rev_1").set({
      userId: ALICE_UID,
      productId: "prod_palkova",
      authorName: "Meenakshi",
      rating: 5,
      comment: "Rich authentic Ramanathapuram taste!",
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bobDb
      .collection("product_reviews")
      .where("published", "==", true)
      .where("productId", "==", "prod_palkova")
      .get()
  );
  await assertFails(
    bobDb.collection("product_reviews").doc("rev_1").update({
      rating: 1,
      comment: "Tampered",
      updatedAt: pastDate(500),
    })
  );

  // Storefront config & catalog read-only for customers
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("app_config").doc("seasonal_theme").set({
      enabled: true,
      activeSeasonalTheme: "LUXE_GOLD",
      festivalLabelEn: "Diwali Gold Edition",
      festivalLabelTa: "தீபாவளி தங்க பதிப்பு",
    });
  });

  await assertSucceeds(aliceDb.collection("app_config").doc("seasonal_theme").get());
  await assertFails(
    aliceDb.collection("app_config").doc("seasonal_theme").update({ enabled: false })
  );
});
