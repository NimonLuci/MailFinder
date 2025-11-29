package com.mailfinder.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FilterManager {
    private static final String PREFS_NAME = "gmail_monitor_prefs";
    private static final String FILTERS_KEY = "email_filters";
    private SharedPreferences sharedPreferences;
    private Gson gson;

    public FilterManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    // Save the entire list of filters to SharedPreferences
    public void saveFilters(List<EmailFilter> filters) {
        String json = gson.toJson(filters);
        sharedPreferences.edit().putString(FILTERS_KEY, json).apply();
    }

    // Load the list of filters from SharedPreferences
    public List<EmailFilter> loadFilters() {
        String json = sharedPreferences.getString(FILTERS_KEY, null);
        if (json == null) {
            return new ArrayList<>(); // Return an empty list if no filters are saved
        }
        Type type = new TypeToken<ArrayList<EmailFilter>>() {}.getType();
        return gson.fromJson(json, type);
    }

    // Add a single new filter and save the updated list
    public void addFilter(EmailFilter filter) {
        List<EmailFilter> filters = loadFilters();
        filters.add(filter);
        saveFilters(filters);
    }

    // Update an existing filter
    public void updateFilter(String filterId, String newToken, String newSender) {
        List<EmailFilter> filters = loadFilters();
        for (EmailFilter f : filters) {
            if (f.getId().equals(filterId)) {
                f.setTokenName(newToken);
                f.setSenderEmail(newSender);
                break;
            }
        }
        saveFilters(filters);
    }

    // Delete a filter by its ID
    public void deleteFilter(String filterId) {
        List<EmailFilter> filters = loadFilters();
        filters.removeIf(filter -> filter.getId().equals(filterId));
        saveFilters(filters);
    }
}
