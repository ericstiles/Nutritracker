# Quickstart & Test Scenarios: Pub/Sub Subscription Lifecycle Management

## Prerequisites

- App installed with feature 058 (Pub/Sub change notifications) already merged
- GCP project `nutritrack-490120` with topic `Nutritrack-meals` exists
- Signed-in Google account has `roles/pubsub.editor` on the project
- GCP Project ID `nutritrack-490120` entered in Settings

---

## Scenario 1: Fresh install — subscription auto-created on sign-in

1. Install the app on a device or emulator with no existing subscription
2. Enter GCP Project ID in Settings
3. Sign in with a Google account
4. Open GCP Console → Pub/Sub → Subscriptions
5. **Expected**: A new subscription named `Nutritrack-meals-{installationId}` appears

Verify via gcloud:
```bash
gcloud pubsub subscriptions list --project=nutritrack-490120 --filter="topic:Nutritrack-meals"
```

---

## Scenario 2: Reinstall — subscription already exists, sign-in succeeds without error

1. Note the installation ID from a previous install (or Logcat: `InstallationIdProvider`)
2. Reinstall the app (preserves SharedPreferences)
3. Sign in
4. **Expected**: Sign-in completes normally; Logcat shows subscription already exists (INFO, not ERROR)
5. **Expected**: Subscription count in GCP unchanged (no duplicate)

---

## Scenario 3: Sign-out — subscription deleted

1. Sign in (subscription is created)
2. Note the subscription name from GCP Console
3. Sign out
4. **Expected**: Subscription no longer appears in GCP Console within 30 seconds
5. **Expected**: Sign-out completes normally regardless of delete success

Verify:
```bash
gcloud pubsub subscriptions describe Nutritrack-meals-{installationId} --project=nutritrack-490120
# Expected: NOT_FOUND error
```

---

## Scenario 4: Sign-out when subscription already deleted — completes normally

1. Sign in
2. Manually delete the subscription from GCP Console
3. Sign out
4. **Expected**: Sign-out completes normally (no crash, no error dialog)
5. **Expected**: Logcat shows delete returned 404 (treated as success)

---

## Scenario 5: GCP unavailable during sign-in — app still works

1. Disconnect device from network after entering credentials but during sign-in flow  
   *(Or temporarily revoke Pub/Sub permission in IAM)*
2. Sign in
3. **Expected**: Sign-in completes; app is usable for local data entry
4. **Expected**: Logcat shows subscription create warning, not crash

---

## Logcat Tags to Monitor

| Tag | What to watch |
|-----|---------------|
| `PubSubSubscriber` | `createSubscription: created` / `already exists` / `failed` |
| `PubSubSubscriber` | `deleteSubscription: deleted` / `not found` / `failed` |
| `DashboardActivity` | `startSubscriber:` and `stopSubscriber:` lifecycle events |
