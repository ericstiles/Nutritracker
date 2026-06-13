# Research: Pub/Sub Subscription Lifecycle Management

## Decision 1: Where to put create/delete logic

**Decision**: Add `createSubscription()` and `deleteSubscription()` methods to `PubSubSubscriberAdapter`.

**Rationale**: `PubSubSubscriberAdapter` already owns the subscription lifecycle (start polling / stop polling). Adding create/delete keeps all subscription-related operations in one class, consistent with Single Responsibility — the class is responsible for the full lifecycle of a device's Pub/Sub subscription.

**Alternatives considered**:
- New `PubSubSubscriptionManager` class — unnecessary abstraction for two methods; would require injecting another dependency into DashboardActivity.
- In `DashboardActivity` directly — violates separation of concerns; puts infrastructure details in a UI class.

---

## Decision 2: Subscription naming convention

**Decision**: Subscription name = `{TOPIC_ID}-{installationId}`, e.g. `Nutritrack-meals-a3f9bc12ef56`.

**Rationale**: Derived entirely from existing runtime values — no new configuration needed. The installation UUID from `InstallationIdProvider` is already stable across restarts and app updates. Prefixing with the topic ID makes it easy to identify subscriptions in the GCP Console.

**Alternatives considered**:
- Keep static `SUBSCRIPTION_ID` from `local.properties` — defeats the purpose of per-device subscriptions.
- Use device model or Android ID — installation UUID is more stable and privacy-preserving.

**Impact**: `PubSubConfig.SUBSCRIPTION_ID` and `local.properties pubsub.subscriptionId` become unused and should be removed.

---

## Decision 3: Error handling for create (409) and delete (404)

**Decision**:
- Create returns HTTP 409 (`ALREADY_EXISTS`) → log info, treat as success, proceed.
- Delete returns HTTP 404 (`NOT_FOUND`) → log info, treat as success, proceed.
- Any other error → log warning, swallow exception, continue.

**Rationale**: Both operations are non-blocking per FR-004 and FR-006. Distinguishing 409/404 from real errors avoids noise in logs while still logging genuinely unexpected errors at WARN level.

**Implementation**: Catch `GoogleJsonResponseException`, check `e.getDetails().getCode()` for 409/404, handle specifically. All other exceptions are caught by an outer `Exception` catch.

---

## Decision 4: Subscription creation timing

**Decision**: Create subscription synchronously on the background thread in `startSubscriber()`, before calling `subscriberAdapter.start()`.

**Rationale**: The subscriber cannot pull from a subscription that doesn't exist yet. Creating it synchronously (on the already-background thread) ensures the subscription exists before the first poll attempt. SC-001 requires readiness within 10 seconds — a single API call typically takes <1 second.

**Alternatives considered**:
- Create in parallel with subscriber start — first poll would 404 on a non-existent subscription, requiring retry logic.
- Fire-and-forget with `executor.submit()` — subscriber could start before subscription exists.

---

## Decision 5: Subscription deletion timing on sign-out

**Decision**: Delete subscription on a background thread during sign-out, before clearing credentials and completing the sign-out sequence. Sign-out completes whether or not deletion succeeds.

**Rationale**: Sign-out must clear local state (credentials, cached data). Deletion is best-effort: if it fails, the subscription auto-expires via GCP's `expirationPolicy` (31 days). The UI must not block on the delete call.

**Implementation**: Submit delete to `ExecutorService`, do not wait for result in the sign-out flow. DashboardActivity's existing executor can be reused.

---

## Decision 6: ExpirationPolicy on subscription creation

**Decision**: Set `expirationPolicy.ttl = "2678400s"` (31 days) on each subscription at creation time.

**Rationale**: This matches GCP's default but makes it explicit. Orphaned subscriptions (from uninstall without sign-out) auto-delete after 31 days of inactivity — the accepted resolution from spec clarification session 2026-06-12.

---

## Decision 7: Pub/Sub scope for credential

**Decision**: No change to credential scopes required. The existing `GoogleAccountCredential` used for Sheets already requests `cloud-platform` scope implicitly via the Pub/Sub client setup in feature 058. Subscription create/delete use the same credential.

**Rationale**: Feature 058 confirmed the credential works for publish and pull. Create/delete require `roles/pubsub.editor` — the same permission level already assumed in feature 058's Assumptions.
