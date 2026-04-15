package com.example.konfiguratorsesjinauki;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "StudySessionPrefs";
    private static final int DEFAULT_SESSION_MINUTES = 45;

    private Switch switchReminders;
    private Switch switchAdaptiveBreak;
    private SeekBar seekBarSession;
    private TextView tvSessionValue;
    private TextView tvSummary;

    private SessionPreferencesHelper preferencesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        switchReminders = findViewById(R.id.switchReminders);
        switchAdaptiveBreak = findViewById(R.id.switchAdaptiveBreak);
        seekBarSession = findViewById(R.id.seekBarSession);
        tvSessionValue = findViewById(R.id.tvSessionValue);
        tvSummary = findViewById(R.id.tvSummary);

        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        preferencesHelper = new SessionPreferencesHelper(sharedPreferences);

        loadSettings();
        setupListeners();
    }

    private void setupListeners() {
        switchReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferencesHelper.saveRemindersEnabled(isChecked);
            updateSummary();
        });

        switchAdaptiveBreak.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferencesHelper.saveAdaptiveBreakEnabled(isChecked);
            updateSummary();
        });

        seekBarSession.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int minutes = progressToMinutes(progress);
                updateSessionLabel(minutes);
                updateSummary();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int minutes = progressToMinutes(seekBar.getProgress());
                preferencesHelper.saveSessionMinutes(minutes);

                if (minutes > 70 && !switchReminders.isChecked()) {
                    Toast.makeText(MainActivity.this, "To długa sesja", Toast.LENGTH_SHORT).show();
                    switchReminders.setChecked(true);
                    preferencesHelper.saveRemindersEnabled(true);
                }
            }
        });
    }

    private void loadSettings() {
        boolean remindersEnabled = preferencesHelper.loadRemindersEnabled(true);
        boolean adaptiveBreakEnabled = preferencesHelper.loadAdaptiveBreakEnabled(false);
        int sessionMinutes = preferencesHelper.loadSessionMinutes(DEFAULT_SESSION_MINUTES);

        switchReminders.setChecked(remindersEnabled);
        switchAdaptiveBreak.setChecked(adaptiveBreakEnabled);
        seekBarSession.setProgress(minutesToProgress(sessionMinutes));

        updateSessionLabel(sessionMinutes);
        updateSummary();
    }

    private int progressToMinutes(int progress) {
        return 15 + (progress * 5);
    }

    private int minutesToProgress(int minutes) {
        int clamped = Math.max(15, Math.min(90, minutes));
        return (clamped - 15) / 5;
    }

    private int calculateFocusPoints(int minutes, boolean remindersEnabled) {
        int base = minutes / 5;
        return remindersEnabled ? base + 2 : base;
    }

    private String getLoadLevel(int minutes) {

        if (minutes <= 35) return "lekki";
        if (minutes <= 60) return "średni";
        return "intensywny";
    }

    private String getLoadLevelColor(String level) {
        switch (level) {
            case "lekki": return "#4CAF50";
            case "średni": return "#FF9800";
            case "intensywny": return "#F44336";
            default: return "#000000";
        }
    }

    private int calculateRecommendedBreak(int minutes, boolean adaptiveBreakEnabled) {

        if (adaptiveBreakEnabled) {
            return (int) Math.ceil(minutes * 0.2);
        }
        return 0;
    }

    private void updateSessionLabel(int minutes) {
        tvSessionValue.setText(String.format(Locale.getDefault(), "%d min", minutes));
    }

    private void updateSummary() {
        boolean reminders = switchReminders.isChecked();
        boolean adaptiveBreak = switchAdaptiveBreak.isChecked();
        int minutes = progressToMinutes(seekBarSession.getProgress());
        int points = calculateFocusPoints(minutes, reminders);


        String history = preferencesHelper.loadSessionHistory();
        double average = preferencesHelper.calculateAverageFromHistory();

        String reminderText = reminders ? "włączone" : "wyłączone";
        String adaptiveBreakText = adaptiveBreak ? "włączony" : "wyłączony";


        String loadLevel = getLoadLevel(minutes);
        String loadLevelColor = getLoadLevelColor(loadLevel);

        StringBuilder summary = new StringBuilder();
        summary.append("Plan sesji:\n")
                .append("• Czas: ").append(minutes).append(" min\n")
                .append("• Przypomnienia: ").append(reminderText).append("\n")
                .append("• Punkty skupienia: ").append(points).append("\n")
                .append("• Poziom obciążenia: <font color='").append(loadLevelColor).append("'>").append(loadLevel).append("</font>\n");


        if (!history.isEmpty()) {
            summary.append("• Historia (5 ostatnich): ").append(history).append("\n")
                    .append("• Średnia z historii: ").append(String.format(Locale.getDefault(), "%.1f", average)).append(" min\n");
        }


        int recommendedBreak = calculateRecommendedBreak(minutes, adaptiveBreak);
        if (adaptiveBreak && recommendedBreak > 0) {
            summary.append("• Rekomendowana przerwa: ").append(recommendedBreak).append(" min\n");
        }

        summary.append("• Tryb adaptacyjny: ").append(adaptiveBreakText);


        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            tvSummary.setText(android.text.Html.fromHtml(summary.toString(), android.text.Html.FROM_HTML_MODE_LEGACY));
        } else {
            tvSummary.setText(android.text.Html.fromHtml(summary.toString()));
        }
    }
}