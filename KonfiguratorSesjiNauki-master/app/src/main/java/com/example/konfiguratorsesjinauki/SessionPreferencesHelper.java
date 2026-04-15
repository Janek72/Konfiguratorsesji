package com.example.konfiguratorsesjinauki;

import android.content.SharedPreferences;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SessionPreferencesHelper {
    private static final String KEY_REMINDERS = "RemindersEnabled";
    private static final String KEY_SESSION_MINUTES = "SessionMinutes";
    private static final String KEY_SESSION_HISTORY = "SessionHistory";
    private static final String KEY_ADAPTIVE_BREAK = "AdaptiveBreakEnabled";

    private final SharedPreferences sharedPreferences;

    public SessionPreferencesHelper(SharedPreferences sharedPreferences) {
        this.sharedPreferences = sharedPreferences;
    }

    public void saveSessionMinutes(int minutes) {
        sharedPreferences.edit().putInt(KEY_SESSION_MINUTES, minutes).apply();
        addToHistory(minutes);
    }

    public int loadSessionMinutes(int defaultValue) {
        return sharedPreferences.getInt(KEY_SESSION_MINUTES, defaultValue);
    }

    public void saveRemindersEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(KEY_REMINDERS, enabled).apply();
    }

    public boolean loadRemindersEnabled(boolean defaultValue) {
        return sharedPreferences.getBoolean(KEY_REMINDERS, defaultValue);
    }

    public void saveAdaptiveBreakEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(KEY_ADAPTIVE_BREAK, enabled).apply();
    }

    public boolean loadAdaptiveBreakEnabled(boolean defaultValue) {
        return sharedPreferences.getBoolean(KEY_ADAPTIVE_BREAK, defaultValue);
    }

    private void addToHistory(int minutes) {
        String history = sharedPreferences.getString(KEY_SESSION_HISTORY, "");
        List<Integer> historyList = parseHistory(history);

        historyList.add(0, minutes);
        if (historyList.size() > 5) {
            historyList = historyList.subList(0, 5);
        }

        String newHistory = historyList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        sharedPreferences.edit().putString(KEY_SESSION_HISTORY, newHistory).apply();
    }

    public String loadSessionHistory() {
        return sharedPreferences.getString(KEY_SESSION_HISTORY, "");
    }

    public double calculateAverageFromHistory() {
        String history = loadSessionHistory();
        List<Integer> historyList = parseHistory(history);

        if (historyList.isEmpty()) {
            return 0;
        }

        return historyList.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
    }

    private List<Integer> parseHistory(String history) {
        if (history == null || history.isEmpty()) {
            return new java.util.ArrayList<>();
        }

        return Arrays.stream(history.split(","))
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }
}