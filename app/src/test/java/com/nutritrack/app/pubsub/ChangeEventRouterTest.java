package com.nutritrack.app.pubsub;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

public class ChangeEventRouterTest {

    @Mock ChangeEventHandler mealHandler;
    @Mock ChangeEventHandler workoutHandler;
    @Mock ChangeEventHandler weightHandler;
    @Mock ChangeEventHandler foodListHandler;

    private ChangeEventRouter router;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        router = new ChangeEventRouter(mealHandler, workoutHandler, weightHandler, foodListHandler);
    }

    @Test
    public void route_dispatchesMealEntryToMealHandler() {
        ChangeEvent event = event(ChangeEntityType.MEAL_ENTRY);
        router.route(event);
        verify(mealHandler).onChange(event);
        verify(workoutHandler, never()).onChange(any());
        verify(weightHandler, never()).onChange(any());
        verify(foodListHandler, never()).onChange(any());
    }

    @Test
    public void route_dispatchesWorkoutEntryToWorkoutHandler() {
        ChangeEvent event = event(ChangeEntityType.WORKOUT_ENTRY);
        router.route(event);
        verify(workoutHandler).onChange(event);
        verify(mealHandler, never()).onChange(any());
    }

    @Test
    public void route_dispatchesWeightEntryToWeightHandler() {
        ChangeEvent event = event(ChangeEntityType.WEIGHT_ENTRY);
        router.route(event);
        verify(weightHandler).onChange(event);
        verify(mealHandler, never()).onChange(any());
    }

    @Test
    public void route_dispatchesFoodListItemToFoodListHandler() {
        ChangeEvent event = event(ChangeEntityType.FOOD_LIST_ITEM);
        router.route(event);
        verify(foodListHandler).onChange(event);
        verify(mealHandler, never()).onChange(any());
    }

    private static ChangeEvent event(ChangeEntityType type) {
        return new ChangeEvent("entity-1", type, "other-device", Instant.now(),
                Collections.singletonMap("key", "value"));
    }
}
