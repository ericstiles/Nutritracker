# Firestore Pub/Sub Layer Alongside Google Sheets — Hexagonal Architecture Design

## Background

Multiple apps currently communicate by reading/writing to a shared Google Sheet. This works as a free, manually-editable shared data layer, but has a key gap: when one app updates the Sheet, other apps have no way to know a change occurred without polling.

## Goal

Add a lightweight, free **change notification layer** using Firebase Firestore, **without removing or replacing** existing Google Sheets read/write logic. Sheets remains the source of truth and the human-editable interface. Firestore acts purely as an event bus for "something changed" notifications between apps.

## Approach

Use a hexagonal (ports and adapters) architecture so the domain/application layer is unaware of both Sheets and Firestore as concrete technologies. Two new ports are introduced:

- `ChangeNotificationPort` (outbound) — publish a change event after a successful Sheets write
- `ChangeEventHandler` (inbound) — domain-side handler invoked when another app's change event arrives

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
       │ Google Sheets│  │  Firestore   │  │  Firestore    │
       │    Adapter   │  │   Publisher  │  │   Subscriber  │
       │  (unchanged) │  │   Adapter    │  │    Adapter    │
       └─────────────┘  └─────────────┘  └───────────────┘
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

        // New: notify other apps via Firestore
        ChangeEvent event = new ChangeEvent(
            itemId, "item", "appA", Instant.now(), fields
        );
        notificationPort.publishChange(event);
    }
}
```

## Firestore Publisher Adapter

```java
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.DocumentReference;

public class FirestoreChangeNotificationAdapter implements ChangeNotificationPort {

    private final Firestore firestore;
    private final String collectionName = "change-events";

    public FirestoreChangeNotificationAdapter(Firestore firestore) {
        this.firestore = firestore;
    }

    @Override
    public void publishChange(ChangeEvent event) {
        DocumentReference doc = firestore.collection(collectionName).document();
        Map<String, Object> data = new HashMap<>();
        data.put("entityId", event.getEntityId());
        data.put("entityType", event.getEntityType());
        data.put("changedBy", event.getChangedBy());
        data.put("occurredAt", event.getOccurredAt().toString());
        data.put("changedFields", event.getChangedFields());

        doc.set(data); // fire-and-forget; or .get() to block
    }
}
```

## Firestore Subscriber Adapter

```java
import com.google.cloud.firestore.*;

public class FirestoreChangeSubscriberAdapter {

    private final Firestore firestore;
    private final ChangeEventHandler handler;
    private final String appId; // e.g. "appA" — used to skip self-originated events

    public FirestoreChangeSubscriberAdapter(Firestore firestore, ChangeEventHandler handler, String appId) {
        this.firestore = firestore;
        this.handler = handler;
        this.appId = appId;
    }

    public void start() {
        firestore.collection("change-events")
            .addSnapshotListener((snapshots, error) -> {
                if (error != null) {
                    // log and consider reconnect/backoff strategy
                    return;
                }
                for (DocumentChange dc : snapshots.getDocumentChanges()) {
                    if (dc.getType() == DocumentChange.Type.ADDED) {
                        Map<String, Object> data = dc.getDocument().getData();

                        // Skip events this app published itself
                        if (appId.equals(data.get("changedBy"))) continue;

                        ChangeEvent event = new ChangeEvent(
                            (String) data.get("entityId"),
                            (String) data.get("entityType"),
                            (String) data.get("changedBy"),
                            Instant.parse((String) data.get("occurredAt")),
                            (Map<String, Object>) data.get("changedFields")
                        );
                        handler.onChange(event);
                    }
                }
            });
    }
}
```

## Composition Root / Wiring

```java
public class AppConfig {
    public static void main(String[] args) throws Exception {
        Firestore firestore = FirestoreOptions.getDefaultInstance().getService();

        SheetsPort sheetsPort = new GoogleSheetsAdapter(/* existing config */);
        ChangeNotificationPort notifier = new FirestoreChangeNotificationAdapter(firestore);

        ItemUpdateService service = new ItemUpdateService(sheetsPort, notifier);

        ChangeEventHandler handler = event -> {
            System.out.println("Received change: " + event);
            // e.g., refresh local cache, re-fetch from Sheets, update UI
        };

        FirestoreChangeSubscriberAdapter subscriber =
            new FirestoreChangeSubscriberAdapter(firestore, handler, "appA");
        subscriber.start();

        // ... rest of app startup
    }
}
```

## Maven Dependency

```xml
<dependency>
    <groupId>com.google.firebase</groupId>
    <artifactId>firebase-admin</artifactId>
    <version>9.2.0</version>
</dependency>
```

## Java Version Notes

- Target Java 11 minimum.
- `record` types are unavailable (Java 16+); `ChangeEvent` is a plain immutable class with getters, or could use Lombok's `@Value`/`@Data` if Lombok is already a project dependency.
- `firebase-admin` SDK supports Java 11 with no known issues for `addSnapshotListener`.

## Open Items / Considerations

- **Self-echo filtering**: handled via `changedBy` field check in subscriber — without it, an app reacts to its own published events.
- **Event log growth**: `change-events` collection grows unbounded over time. Add a scheduled cleanup job (Cloud Function or cron in one app) to purge documents older than N days.
- **Ordering**: Firestore snapshot listeners deliver changes in write order per collection — reasonable ordering guarantees out of the box.
- **Payload size**: keep `changedFields` to the actual delta, not full row dumps.
- **Free tier limits**: Firestore Spark plan — 50k reads/day, 20k writes/day, 1 GB storage. Should be ample for low-volume internal use.

## Suggested Module Structure (if extracted as shared library)

```
shared-change-notification/
├── src/main/java/.../domain/
│   ├── ChangeEvent.java
│   ├── ChangeNotificationPort.java
│   └── ChangeEventHandler.java
├── src/main/java/.../adapter/firestore/
│   ├── FirestoreChangeNotificationAdapter.java
│   └── FirestoreChangeSubscriberAdapter.java
└── pom.xml
```

Each app depends on `shared-change-notification`, implements its own `ChangeEventHandler`, and wires the adapters in its composition root alongside its existing Sheets adapter.

## Next Steps

1. Set up a Firebase project and generate a service account key for server-side (Admin SDK) access.
2. Add `change-events` collection (created automatically on first write).
3. Implement `ChangeEvent`, ports, and adapters per above.
4. Wire `ChangeNotificationPort.publishChange()` calls into existing Sheets-writing code paths, after successful Sheets writes.
5. Implement app-specific `ChangeEventHandler` logic (what each app does when notified — e.g., re-fetch from Sheets, invalidate cache, refresh UI).
6. Add a scheduled cleanup job for old `change-events` documents.
