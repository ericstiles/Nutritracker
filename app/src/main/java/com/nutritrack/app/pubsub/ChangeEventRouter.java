package com.nutritrack.app.pubsub;

import android.util.Log;

public class ChangeEventRouter {

    private static final String TAG = "ChangeEventRouter";

    private final ChangeEventHandler mealHandler;
    private final ChangeEventHandler workoutHandler;
    private final ChangeEventHandler weightHandler;
    private final ChangeEventHandler foodListHandler;

    public ChangeEventRouter(ChangeEventHandler mealHandler,
                             ChangeEventHandler workoutHandler,
                             ChangeEventHandler weightHandler,
                             ChangeEventHandler foodListHandler) {
        this.mealHandler = mealHandler;
        this.workoutHandler = workoutHandler;
        this.weightHandler = weightHandler;
        this.foodListHandler = foodListHandler;
    }

    public void route(ChangeEvent event) {
        Log.d(TAG, "route: entityType=" + event.getEntityType() + " entityId=" + event.getEntityId());
        switch (event.getEntityType()) {
            case MEAL_ENTRY:
                mealHandler.onChange(event);
                break;
            case WORKOUT_ENTRY:
                workoutHandler.onChange(event);
                break;
            case WEIGHT_ENTRY:
                weightHandler.onChange(event);
                break;
            case FOOD_LIST_ITEM:
                foodListHandler.onChange(event);
                break;
            default:
                Log.w(TAG, "route: unrecognised entity type " + event.getEntityType() + ", discarding");
        }
    }
}
