package com.dirtkart.dynamics;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout content;
    private SharedPreferences prefs;
    private static final String KARTS = "karts";
    private static final String RUNS = "runs";
    private static final String[] STAGES = {
        "Practice", "Qualifying", "Heat", "Feature", "Test"
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("dirtkart", MODE_PRIVATE);
        showDashboard();
    }

    private JSONArray getArray(String key) {
        try {
            return new JSONArray(prefs.getString(key, "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private void save(String key, JSONArray value) {
        prefs.edit().putString(key, value.toString()).apply();
    }

    private TextView text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Color.rgb(30, 35, 40));
        view.setPadding(0, 10, 0, 10);
        return view;
    }

    private void page(String title) {
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(28, 48, 28, 48);
        content.setBackgroundColor(Color.rgb(246, 247, 249));
        scroll.setFitsSystemWindows(true);
        scroll.addView(content);
        setContentView(scroll);
        content.addView(text(title, 27));
    }

    private void button(String label, Runnable action) {
        Button view = new Button(this);
inna        view.setText(label);
        view.setAllCaps(false);
        view.setOnClickListener(v -> action.run());
                view.setText(label);
    }

    private EditText field(String label) {
        TextView heading = text(label, 16);
        content.addView(heading);
        EditText input = new EditText(this);
        input.setId(android.view.View.generateViewId());
        heading.setLabelFor(input.getId());
        input.setHint(label);
        content.addView(input);
        return input;
    }

    private void showDashboard() {
        page("DirtKart Dynamics");
        content.addView(text("Offline race-night log", 16));
        content.addView(text(
            "Karts: " + getArray(KARTS).length()
            + "   Logged runs: " + getArray(RUNS).length(), 18));
        button("Kart garage", this::showGarage);
        button("Log a race session", this::showLogRun);
        button("Race-night history", this::showHistory);
        content.addView(text(
            "Data stays on this device. Uninstalling may erase it.", 14));
    }

    private void showGarage() {
        page("Kart garage");
        button("Back to dashboard", this::showDashboard);
        JSONArray karts = getArray(KARTS);
        for (int i = 0; i < karts.length(); i++) {
            JSONObject kart = karts.optJSONObject(i);
            if (kart != null) {
                content.addView(text(
                    kart.optString("name") + " · "
                    + kart.optString("chassis")
                    + "\nDriver: " + kart.optString("driver"), 17));
            }
        }
        content.addView(text("Add a kart", 21));
        EditText name = field("Kart name / number");
        EditText chassis = field("Chassis / model");
        EditText driver = field("Driver");
        button("Save kart", () -> {
            if (name.getText().toString().trim().isEmpty()) {
                name.setError("Enter a kart name");
                return;
            }
            try {
                JSONObject kart = new JSONObject();
                kart.put("name", name.getText().toString().trim());
                kart.put("chassis", chassis.getText().toString().trim());
                kart.put("driver", driver.getText().toString().trim());
                JSONArray list = getArray(KARTS);
                list.put(kart);
                save(KARTS, list);
                showGarage();
            } catch (Exception e) {
                error("Could not save kart");
            }
        });
    }

    private void showLogRun() {
        page("Log race session");
        button("Back to dashboard", this::showDashboard);
        JSONArray karts = getArray(KARTS);
        if (karts.length() == 0) {
            content.addView(text("Add a kart before logging a run.", 17));
            button("Add kart", this::showGarage);
            return;
        }

        String[] names = new String[karts.length()];
        for (int i = 0; i < karts.length(); i++) {
            JSONObject kart = karts.optJSONObject(i);
            names[i] = kart == null
                ? "Kart " + (i + 1) : kart.optString("name");
        }

        content.addView(text("Kart", 16));
        Spinner kartChoice = new Spinner(this);
        kartChoice.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, names));
        content.addView(kartChoice);

        content.addView(text("Stage", 16));
        Spinner stage = new Spinner(this);
        stage.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, STAGES));
        content.addView(stage);

        EditText track = field("Track name");
        EditText lap = field("Best lap in seconds (optional)");
        lap.setInputType(InputType.TYPE_CLASS_NUMBER
            | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText conditions = field("Track / weather conditions");
        EditText setup = field("Setup notes / changes");

        button("Save session", () -> {
            String lapValue = lap.getText().toString().trim();
            if (!lapValue.isEmpty()) {
                try {
                    double value = Double.parseDouble(lapValue);
                    if (!Double.isFinite(value) || value <= 0) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException e) {
                    lap.setError("Enter a positive lap time");
                    return;
                }
            }
            try {
                JSONObject run = new JSONObject();
                run.put("kart", names[kartChoice.getSelectedItemPosition()]);
                run.put("stage", STAGES[stage.getSelectedItemPosition()]);
                run.put("track", track.getText().toString().trim());
                run.put("lap", lapValue);
                run.put("conditions", conditions.getText().toString().trim());
                run.put("setup", setup.getText().toString().trim());
                run.put("date", new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm", Locale.US).format(new Date()));
                JSONArray list = getArray(RUNS);
                list.put(run);
                save(RUNS, list);
                showHistory();
            } catch (Exception e) {
                error("Could not save session");
            }
        });
    }

    private void showHistory() {
        page("Race-night history");
        button("Back to dashboard", this::showDashboard);
        button("Log another session", this::showLogRun);
        JSONArray runs = getArray(RUNS);
        if (runs.length() == 0) {
            content.addView(text("No runs logged yet.", 16));
        }
        for (int i = runs.length() - 1; i >= 0; i--) {
            JSONObject run = runs.optJSONObject(i);
            if (run == null) {
                continue;
            }
            String lap = run.optString("lap");
            content.addView(text(
                run.optString("date") + " · " + run.optString("stage")
                + "\n" + run.optString("kart") + " @ "
                + run.optString("track")
                + (lap.isEmpty() ? "" : "\nBest lap: " + lap + " s")
                + "\nConditions: " + run.optString("conditions")
                + "\nSetup: " + run.optString("setup"), 16));
        }
    }

    private void error(String message) {
        new AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }
}
