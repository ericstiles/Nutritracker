# NutriTrack User Flow

```mermaid
flowchart TD
    A([App Launch]) --> B{Signed in?}
    B -- No --> C[Sign In]
    C -- Google Sign-In --> D
    B -- Yes --> D[Dashboard]

    D -- Menu → Settings --> E[Settings]
    D -- Add Food button --> F[Food Search]
    D -- Breakfast chip --> F
    D -- Snack 1 chip --> F
    D -- Lunch chip --> F
    D -- Snack 2 chip --> F
    D -- Dinner chip --> F
    D -- Snack 3 chip --> F
    D -- Edit Entries --> G[Edit Entries]
    D -- Add to List --> H[Add Food to List]
    D -- Date back/forward/calendar/Today --> D

    F -- Select food --> I[Food Detail]
    F -- Type name + Enter --> I
    F -- Cancel --> D

    I -- Insert --> D
    I -- Cancel --> F

    G -- Tap entry --> J[Edit Entry]
    G -- Cancel --> D

    J -- Save --> G
    J -- Delete --> G
    J -- Cancel --> G

    E -- Clean Up Old Tabs --> K[Cleanup Confirm]
    E -- Save / Back --> D

    K -- Confirm Delete --> D
    K -- Cancel / Back --> E

    H -- Save entry --> D
    H -- Scan Label --> L[Scan Label]
    H -- Cancel --> D

    L -- Scan success --> H
    L -- Cancel --> H

    D -- Sign Out --> C
```

## Screen Descriptions

| Screen | Description |
|--------|-------------|
| **Dashboard** | Main hub — shows daily/weekly nutrition totals, date navigation, and meal quick-link chips |
| **Sign In** | Google Sign-In; entered on first launch or after sign-out |
| **Food Search** | Search the food list; type + Enter to add a custom food |
| **Food Detail** | Set servings, select meal category, insert entry into the selected date's tab |
| **Edit Entries** | List of entries for the selected date; tap one to edit |
| **Edit Entry** | Modify servings/meal or delete an existing entry |
| **Settings** | Configure spreadsheet ID, protein/fiber goals, and tab cleanup |
| **Cleanup Confirm** | Preview of tabs to be deleted; confirm or cancel |
| **Add Food to List** | Add a new food item to the food list (with optional label scan) |
| **Scan Label** | Camera-based nutrition label scanner; populates Add Food to List on success |
