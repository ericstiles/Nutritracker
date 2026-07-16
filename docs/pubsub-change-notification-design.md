# Google Cloud Pub/Sub Layer Alongside Google Sheets — Hexagonal Architecture Design

## Background

Multiple apps currently communicate by reading/writing to a shared Google Sheet. This works as a free, manually-editable shared data layer, but has a key gap: when one app updates the Sheet, other apps have no way to know a change occurred without polling.

## Goal

Add a lightweight, free **change notification layer** using **Google Cloud Pub/Sub**, **without removing or replacing** existing Google Sheets read/write logic. Sheets remains the source of truth and the human-editable interface. Pub/Sub acts purely as the event bus for "something changed" notifications between apps.

## Why Pub/Sub Instead of Firestore

- True publish/subscribe semantics — no need to model an event log as a collection, no manual cleanup of old "documents."
- Each app gets its own **subscription** to a shared **topic**; messages are delivered independently to each subscriber and acknowledged individually.
- Built-in message retention (default 7 days) and replay within that window, without extra infrastructure.
- Free tier: 10 GiB/month of throughput included — comfortably covers low-volume internal use.
- Same Google Cloud project as Sheets API usage if desired — one set of credentials/IAM to manage.

## Approach

Use a hexagonal (ports and adapters) architecture so the domain/application layer is unaware of both Sheets and Pub/Sub as concrete technologies. Two new ports are introduced:

- `ChangeNotificationPort` (outbound) — publish a change event to a topic after a successful Sheets write
- `ChangeEventHandler` (inbound) — domain-side handler invoked when a message arrives on the app's subscription

Existing `SheetsPort` and its adapter remain untouched.

## Architecture Diagram

```
                    ┌─────────────────────────────┐
                    │      Domain / Application    │
                    │   (existing business logic)  │
                    └──────────┬───────────────────┘
                               │
              ┌────────────────┼────────────────┐
              │                │                 │
       ┌──────▼──────┐  ┌──────▼──────┐  ┌──────▼────────┐
       │ SheetsPort  │  │ ChangeNotify │  │ ChangeListener│
       │ (existing)  │  │     Port     │  │     Port      │
       └──────┬──────┘  └──────┬──────┘  └──────┬────────┘
              │                │                 │
       ┌──────▼──────┐  ┌──────▼──────┐  ┌──────▼────────┐
       │ Google Sheets│  │  Pub/Sub    │  │  Pub/Sub      │
       │    Adapter   │  │  Publisher  │  │  Subscriber   │
       │  (unchanged) │  │   Adapter   │  │    Adapter    │
       └─────────────┘  └─────────────┘  └───────────────┘
```

## Topic / Subscription Topology

- One shared topic, e.g. `sheet-change-events`.
- Each app creates its own subscription to that topic, e.g. `sheet-change-events-app-a`, `sheet-change-events-app-b`, `sheet-change-events-app-c`.
- Pub/Sub delivers a copy of every message to every subscription — this is the fan-out mechanism that gives all apps visibility into changes made by any one of them.

```
                 ┌─────────────────────┐
   App A ───────►│                     │
                 │  Topic:             │
   App B ◄───────│  sheet-change-events│────► App B subscription
                 │                     │
   App C ◄───────│                     │────► App C subscription
                 └─────────────────────┘
                          ▲
                          │
                  App A subscription
                  (App A skips its own
                   messages via attribute)
```

## Domain Model

```java
public interface ChangeNotificationPort {
    void publishChange(ChangeEvent event);
}

public interface ChangeEventHandler {
    void onChange(ChangeEvent event);
}

// Java 11: plain immutable class (records require Java 16+)
public final class ChangeEvent {
    private final String entityId;
    private final String entityType;
    private final String changedBy;
    private final Instant occurredAt;
    private final Map<String, Object> changedFields;

    public ChangeEvent(String entityId, String entityType, String changedBy,
                        Instant occurredAt, Map<String, Object> changedFields) {
        this.entityId = entityId;
        this.entityType = entityType;
        this.changedBy = changedBy;
        this.occurredAt = occurredAt;
        this.changedFields = changedFields;
    }

    public String getEntityId() { return entityId; }
    public String getEntityType() { return entityType; }
    public String getChangedBy() { return changedBy; }
    public Instant getOccurredAt() { return occurredAt; }
    public Map<String, Object> getChangedFields() { return changedFields; }
}
```

## Application Service

```java
public class ItemUpdateService {

    private final SheetsPort sheetsPort;
    private final ChangeNotificationPort notificationPort;

    public ItemUpdateService(SheetsPort sheetsPort, ChangeNotificationPort notificationPort) {
        this.sheetsPort = sheetsPort;
        this.notificationPort = notificationPort;
    }

    public void updateItem(String itemId, Map<String, Object> fields) {
        // Existing Sheets write — untouched
        sheetsPort.updateRow(itemId, fields);

        // New: notify other apps via Pub/Sub
        ChangeEvent event = new ChangeEvent(
            itemId, "item", "appA", Instant.now(), fields
        );
        notificationPort.publishChange(event);
    }
}
```

## Pub/Sub Publisher Adapter

```java
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.PubsubMessage;
import com.google.pubsub.v1.TopicName;
import com.google.gson.Gson;

public class PubSubChangeNotificationAdapter implements ChangeNotificationPort {

    private final Publisher publisher;
    private final Gson gson = new Gson();

    public PubSubChangeNotificationAdapter(String projectId, String topicId) throws IOException {
        TopicName topicName = TopicName.of(projectId, topicId);
        this.publisher = Publisher.newBuilder(topicName).build();
    }

    @Override
    public void publishChange(ChangeEvent event) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("entityId", event.getEntityId());
        payload.put("entityType", event.getEntityType());
        payload.put("changedBy", event.getChangedBy());
        payload.put("occurredAt", event.getOccurredAt().toString());
        payload.put("changedFields", event.getChangedFields());

        ByteString data = ByteString.copyFromUtf8(gson.toJson(payload));

        PubsubMessage message = PubsubMessage.newBuilder()
            .setData(data)
            .putAttributes("changedBy", event.getChangedBy()) // for self-echo filtering
            .build();

        publisher.publish(message); // returns ApiFuture<String> message ID; can add callback for error handling
    }

    public void shutdown() throws Exception {
        publisher.shutdown();
        publisher.awaitTermination(1, TimeUnit.MINUTES);
    }
}
```

## Pub/Sub Subscriber Adapter

```java
import com.google.cloud.pubsub.v1.AckReplyConsumer;
import com.google.cloud.pubsub.v1.MessageReceiver;
import com.google.cloud.pubsub.v1.Subscriber;
import com.google.pubsub.v1.ProjectSubscriptionName;
import com.google.pubsub.v1.PubsubMessage;
import com.google.gson.Gson;

public class PubSubChangeSubscriberAdapter {

    private final ChangeEventHandler handler;
    private final String appId; // e.g. "appA" — used to skip self-originated events
    private final Subscriber subscriber;
    private final Gson gson = new Gson();

    public PubSubChangeSubscriberAdapter(String projectId, String subscriptionId,
                                          ChangeEventHandler handler, String appId) {
        this.handler = handler;
        this.appId = appId;

        ProjectSubscriptionName subscriptionName =
            ProjectSubscriptionName.of(projectId, subscriptionId);

        MessageReceiver receiver = (PubsubMessage message, AckReplyConsumer consumer) -> {
            try {
                String changedBy = message.getAttributesOrDefault("changedBy", "");

                // Skip events this app published itself
                if (!appId.equals(changedBy)) {
                    Map<String, Object> data = gson.fromJson(
                        message.getData().toStringUtf8(), Map.class
                    );

                    ChangeEvent event = new ChangeEvent(
                        (String) data.get("entityId"),
                        (String) data.get("entityType"),
                        (String) data.get("changedBy"),
                        Instant.parse((String) data.get("occurredAt")),
                        (Map<String, Object>) data.get("changedFields")
                    );
                    handler.onChange(event);
                }

                consumer.ack();
            } catch (Exception e) {
                // log and nack so Pub/Sub redelivers
                consumer.nack();
            }
        };

        this.subscriber = Subscriber.newBuilder(subscriptionName, receiver).build();
    }

    public void start() {
        subscriber.startAsync().awaitRunning();
    }

    public void stop() {
        subscriber.stopAsync();
    }
}
```

## Composition Root / Wiring

```java
public class AppConfig {
    public static void main(String[] args) throws Exception {
        String projectId = "your-gcp-project-id";

        SheetsPort sheetsPort = new GoogleSheetsAdapter(/* existing config */);
        PubSubChangeNotificationAdapter notifier =
            new PubSubChangeNotificationAdapter(projectId, "sheet-change-events");

        ItemUpdateService service = new ItemUpdateService(sheetsPort, notifier);

        ChangeEventHandler handler = event -> {
            System.out.println("Received change: " + event);
            // e.g., refresh local cache, re-fetch from Sheets, update UI
        };

        PubSubChangeSubscriberAdapter subscriber = new PubSubChangeSubscriberAdapter(
            projectId, "sheet-change-events-app-a", handler, "appA"
        );
        subscriber.start();

        // ... rest of app startup

        // On shutdown:
        // notifier.shutdown();
        // subscriber.stop();
    }
}
```

## Maven Dependencies

```xml
<dependency>
    <groupId>com.google.cloud</groupId>
    <artifactId>google-cloud-pubsub</artifactId>
    <version>1.123.15</version>
</dependency>
<dependency>
    <groupId>com.google.code.gson</groupId>
    <artifactId>gson</artifactId>
    <version>2.10.1</version>
</dependency>
```

## Java Version Notes

- Target Java 11 minimum.
- `record` types are unavailable (Java 16+); `ChangeEvent` is a plain immutable class with getters, or could use Lombok's `@Value`/`@Data` if Lombok is already a project dependency.
- `google-cloud-pubsub` client library supports Java 11 with no known issues.

## Setup Steps (GCP Console or `gcloud` CLI)

```bash
# Create the topic
gcloud pubsub topics create sheet-change-events

# Create one subscription per app
gcloud pubsub subscriptions create sheet-change-events-app-a \
  --topic=sheet-change-events

gcloud pubsub subscriptions create sheet-change-events-app-b \
  --topic=sheet-change-events

gcloud pubsub subscriptions create sheet-change-events-app-c \
  --topic=sheet-change-events
```

Each app authenticates via a service account with `roles/pubsub.publisher` and `roles/pubsub.subscriber` (or a combined custom role) on the project/topic.

## Open Items / Considerations

- **Self-echo filtering**: handled via the `changedBy` message attribute — without it, an app reacts to its own published events.
- **Message retention**: default 7-day retention covers an app being offline briefly; if an app is down longer than that, it will miss messages and should reconcile against Sheets on restart.
- **Ordering**: Pub/Sub does not guarantee ordering by default. If ordering matters for a given entity, use an **ordering key** (e.g. `entityId`) when publishing and enable message ordering on the subscription.
- **At-least-once delivery**: handlers should be idempotent — the same message may be delivered more than once.
- **Payload size**: keep `changedFields` to the actual delta, not full row dumps. Pub/Sub messages are capped at 10 MB, but small payloads keep costs and latency minimal.
- **Free tier limits**: 10 GiB/month throughput free — ample for low-volume internal use; beyond that it's roughly $40/TiB.

## Suggested Module Structure (if extracted as shared library)

```
shared-change-notification/
├── src/main/java/.../domain/
│   ├── ChangeEvent.java
│   ├── ChangeNotificationPort.java
│   └── ChangeEventHandler.java
├── src/main/java/.../adapter/pubsub/
│   ├── PubSubChangeNotificationAdapter.java
│   └── PubSubChangeSubscriberAdapter.java
└── pom.xml
```

Each app depends on `shared-change-notification`, implements its own `ChangeEventHandler`, and wires the adapters in its composition root alongside its existing Sheets adapter.

## Next Steps

1. Set up (or reuse) a Google Cloud project and enable the Pub/Sub API.
2. Create the shared topic `sheet-change-events` and one subscription per app.
3. Create/configure a service account with publisher + subscriber roles, and distribute credentials to each app.
4. Implement `ChangeEvent`, ports, and adapters per above.
5. Wire `ChangeNotificationPort.publishChange()` calls into existing Sheets-writing code paths, after successful Sheets writes.
6. Implement app-specific `ChangeEventHandler` logic (what each app does when notified — e.g., re-fetch from Sheets, invalidate cache, refresh UI).
7. Decide whether ordering keys are needed for any entity types.
