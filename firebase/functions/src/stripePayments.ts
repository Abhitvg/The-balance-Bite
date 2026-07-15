import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import Stripe from "stripe";

// Initialize Stripe with a placeholder secret key (should be an environment variable in production)
const stripe = new Stripe(process.env.STRIPE_SECRET_KEY || "sk_test_placeholder", {
  apiVersion: "2023-10-16",
});

const MEAL_PRICE_CENTS = 1000; // $10 per meal

export const createPaymentIntent = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError("unauthenticated", "Must be logged in.");
  }
  
  const userId = context.auth.uid;
  const { subscriptionId } = data;

  if (!subscriptionId) {
    throw new functions.https.HttpsError("invalid-argument", "Missing subscriptionId");
  }

  const subDoc = await admin.firestore().collection("subscriptions").doc(subscriptionId).get();
  if (!subDoc.exists) {
    throw new functions.https.HttpsError("not-found", "Subscription not found");
  }
  
  const subData = subDoc.data();
  if (subData?.userId !== userId) {
    throw new functions.https.HttpsError("permission-denied", "Not your subscription");
  }

  const mealCount = subData?.currentMealIds?.length || 0;
  if (mealCount === 0) {
    throw new functions.https.HttpsError("failed-precondition", "No meals in subscription");
  }

  // Calculate amount based on hardcoded pricing ($10/meal)
  const amount = mealCount * MEAL_PRICE_CENTS;

  // Retrieve user to check for stripeCustomerId
  const userRef = admin.firestore().collection("users").doc(userId);
  const userDoc = await userRef.get();
  const userData = userDoc.data();

  let customerId = userData?.stripeCustomerId;

  if (!customerId) {
    // Create new Stripe customer
    const customer = await stripe.customers.create({
      metadata: { firebaseUID: userId },
      name: userData?.name,
    });
    customerId = customer.id;
    await userRef.update({ stripeCustomerId: customerId });
  }

  // Create an Ephemeral Key for the Customer
  const ephemeralKey = await stripe.ephemeralKeys.create(
    { customer: customerId },
    { apiVersion: "2023-10-16" }
  );

  // Create a PaymentIntent
  const paymentIntent = await stripe.paymentIntents.create({
    amount: amount,
    currency: "usd",
    customer: customerId,
    metadata: {
      subscriptionId: subscriptionId,
      userId: userId,
    },
  });

  return {
    paymentIntentClientSecret: paymentIntent.client_secret,
    ephemeralKeySecret: ephemeralKey.secret,
    customer: customerId,
  };
});

export const stripeWebhook = functions.https.onRequest(async (req, res) => {
  const sig = req.headers["stripe-signature"];
  const endpointSecret = process.env.STRIPE_WEBHOOK_SECRET || "whsec_placeholder";

  let event;
  try {
    event = stripe.webhooks.constructEvent(req.rawBody, sig as string, endpointSecret);
  } catch (err: any) {
    console.error(`Webhook Error: ${err.message}`);
    res.status(400).send(`Webhook Error: ${err.message}`);
    return;
  }

  if (event.type === "payment_intent.succeeded") {
    const paymentIntent = event.data.object as Stripe.PaymentIntent;
    const subscriptionId = paymentIntent.metadata.subscriptionId;

    if (subscriptionId) {
      await admin.firestore().collection("subscriptions").doc(subscriptionId).update({
        paymentStatus: "paid",
        status: "active",
      });
      console.log(`Updated subscription ${subscriptionId} to paid/active`);
    }
  }

  res.json({ received: true });
});
