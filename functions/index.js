const { onValueCreated } = require("firebase-functions/v2/database");
const { setGlobalOptions } = require("firebase-functions/v2");
const admin = require("firebase-admin");

admin.initializeApp();
setGlobalOptions({ region: "us-central1" });

exports.sendIntrusionAlert = onValueCreated(
  "/intrusion_alerts/{pushId}",
  async (event) => {

    console.log("🔥 Intrusion trigger fired");

    const intrusion = event.data.val();
    console.log("Intrusion data:", intrusion);

    const snapshot = await admin.database()
      .ref("/devices")
      .once("value");

    const tokens = Object.keys(snapshot.val() || {});
    console.log("📱 Tokens found:", tokens.length);

    if (tokens.length === 0) {
      console.log("❌ No devices found");
      return;
    }

    const response = await admin.messaging().sendEachForMulticast({
      tokens: tokens,
      data: {
        title: "SecureVault Alert",
        body: intrusion.reason || "Unauthorized attempt detected"
      }
    });

    console.log("✅ FCM Response:", response);
  }
);