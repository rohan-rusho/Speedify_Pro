package com.pinxrp.shiba;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

public class MainActivity extends AppCompatActivity {

    private EditText inputSpeed;
    private Spinner spinnerFromUnit, spinnerToUnit;
    private AppCompatButton btnConvertSpeed, btnResetSpeedify, btnCopySpeedify, btnShareSpeedify;
    private CardView resultCardSpeedify;
    private TextView textSpeedResult;

    private String[] speedUnits = {
            "Meters/second (m/s)",
            "Kilometers/hour (km/h)",
            "Miles/hour (mph)",
            "Feet/second (ft/s)"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputSpeed = findViewById(R.id.inputSpeed);
        spinnerFromUnit = findViewById(R.id.spinnerFromUnit);
        spinnerToUnit = findViewById(R.id.spinnerToUnit);
        btnConvertSpeed = findViewById(R.id.btnConvertSpeed);
        btnResetSpeedify = findViewById(R.id.btnResetSpeedify);
        btnCopySpeedify = findViewById(R.id.btnCopySpeedify);
        btnShareSpeedify = findViewById(R.id.btnShareSpeedify);
        resultCardSpeedify = findViewById(R.id.resultCardSpeedify);
        textSpeedResult = findViewById(R.id.textSpeedResult);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, speedUnits);
        spinnerFromUnit.setAdapter(adapter);
        spinnerToUnit.setAdapter(adapter);

        // Hide copy/share buttons initially
        btnCopySpeedify.setVisibility(View.GONE);
        btnShareSpeedify.setVisibility(View.GONE);

        btnConvertSpeed.setOnClickListener(v -> convertSpeed());
        btnResetSpeedify.setOnClickListener(v -> resetAll());
        btnCopySpeedify.setOnClickListener(v -> copySpeedResult());
        btnShareSpeedify.setOnClickListener(v -> shareSpeedResult());
    }

    private void convertSpeed() {
        String speedStr = inputSpeed.getText().toString().trim();
        if (TextUtils.isEmpty(speedStr)) {
            inputSpeed.setError("Please enter a speed value.");
            return;
        }

        double value;
        try {
            value = Double.parseDouble(speedStr);
        } catch (NumberFormatException e) {
            inputSpeed.setError("Invalid number.");
            return;
        }

        if (value < 0) {
            inputSpeed.setError("Speed cannot be negative.");
            return;
        }

        int from = spinnerFromUnit.getSelectedItemPosition();
        int to = spinnerToUnit.getSelectedItemPosition();

        double speedInMs = toMetersPerSecond(value, from);
        double convertedSpeed = fromMetersPerSecond(speedInMs, to);

        String result = String.format("%.3f %s", convertedSpeed, getUnitAbbreviation(to));
        textSpeedResult.setText(result);
        resultCardSpeedify.setVisibility(View.VISIBLE);

        // Show copy/share buttons
        btnCopySpeedify.setVisibility(View.VISIBLE);
        btnShareSpeedify.setVisibility(View.VISIBLE);
    }

    private double toMetersPerSecond(double value, int unitIndex) {
        switch (unitIndex) {
            case 0: return value; // m/s
            case 1: return value / 3.6; // km/h
            case 2: return value * 0.44704; // mph
            case 3: return value * 0.3048; // ft/s
            default: return value;
        }
    }

    private double fromMetersPerSecond(double value, int unitIndex) {
        switch (unitIndex) {
            case 0: return value; // m/s
            case 1: return value * 3.6; // km/h
            case 2: return value / 0.44704; // mph
            case 3: return value / 0.3048; // ft/s
            default: return value;
        }
    }

    private String getUnitAbbreviation(int index) {
        switch (index) {
            case 0: return "m/s";
            case 1: return "km/h";
            case 2: return "mph";
            case 3: return "ft/s";
            default: return "";
        }
    }

    private void copySpeedResult() {
        String speedResult = textSpeedResult.getText().toString();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Speed", speedResult);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void shareSpeedResult() {
        String speedResult = textSpeedResult.getText().toString();
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, speedResult);
        startActivity(Intent.createChooser(shareIntent, "Share Converted Speed"));
    }

    private void resetAll() {
        inputSpeed.setText("");
        spinnerFromUnit.setSelection(0);
        spinnerToUnit.setSelection(0);
        resultCardSpeedify.setVisibility(View.GONE);
        textSpeedResult.setText("");
        inputSpeed.setError(null);

        // Hide copy/share buttons
        btnCopySpeedify.setVisibility(View.GONE);
        btnShareSpeedify.setVisibility(View.GONE);
    }
}