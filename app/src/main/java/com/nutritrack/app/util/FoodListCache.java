package com.nutritrack.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.nutritrack.app.model.Food;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FoodListCache {

    private static final String PREFS_NAME = "nutritrack_cache";
    private static final String KEY_FOOD_LIST = "food_list_json";
    private static final Gson gson = new Gson();
    private static final Type FOOD_LIST_TYPE = new TypeToken<List<Food>>() {}.getType();

    public static String toJson(List<Food> foods) {
        return gson.toJson(foods);
    }

    public static List<Food> fromJson(String json) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyList();
        }
        List<Food> result = gson.fromJson(json, FOOD_LIST_TYPE);
        return result != null ? result : Collections.emptyList();
    }

    public static void save(Context context, List<Food> foods) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_FOOD_LIST, toJson(foods)).apply();
    }

    public static List<Food> load(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_FOOD_LIST, null);
        return fromJson(json);
    }

    public static void clear(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_FOOD_LIST).apply();
    }
}
