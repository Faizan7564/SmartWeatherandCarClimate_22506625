package com.example.smartcarclimate;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.util.Random;

public class MainActivity extends Activity {

    private TextView driverTempText, passengerTempText, outsideWeatherText;
    private TextView cabinTempText, humidityText, fanText, statusText, alertText;
    private TextView modeText;

    private Button driverPlus, driverMinus, passengerPlus, passengerMinus;
    private Button acButton, autoButton, recircButton, frontDefrostButton, rearDefrostButton;
    private SeekBar fanSeekBar;
 /// here we define all the parameters
    private double TempDriver = 20.0;
    private double TempPassenger = 22.0;
    private double cabinT = 25.0;
    private int humidity = 48;
    private int outsideTemp = 14;

    private boolean acOn = true;
    private boolean autoMode = false;
    private boolean recircOn = false;
    private boolean frontDefrost = false;
    private boolean rearDefrost = false;

    private final Handler handler = new Handler();
    private final Random random = new Random();
    private final DecimalFormat df = new DecimalFormat("0.0");

    private final String[] weatherModes = {
            "☀ Sunny", "🌧 Rain", "🌫 Fog", "❄ Cold", "🌙 Night"
    };

    private final Runnable sensorSimulator = new Runnable() {
        @Override
        public void run() {
            simulateCabinSensorData();
            updateUI();
            handler.postDelayed(this, 3000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        connectViews();
        setupButtons();
        updateUI();

        handler.postDelayed(sensorSimulator, 3000);
    }

    private void connectViews() {
        driverTempText = findViewById(R.id.driverTempText);
        passengerTempText = findViewById(R.id.passengerTempText);
        outsideWeatherText = findViewById(R.id.outsideWeatherText);

        cabinTempText = findViewById(R.id.cabinTempText);
        humidityText = findViewById(R.id.humidityText);
        fanText = findViewById(R.id.fanText);
        statusText = findViewById(R.id.statusText);
        alertText = findViewById(R.id.alertText);
        modeText = findViewById(R.id.modeText);

        driverPlus = findViewById(R.id.driverPlus);
        driverMinus = findViewById(R.id.driverMinus);
        passengerPlus = findViewById(R.id.passengerPlus);
        passengerMinus = findViewById(R.id.passengerMinus);

        acButton = findViewById(R.id.acButton);
        autoButton = findViewById(R.id.autoButton);
        recircButton = findViewById(R.id.recircButton);
        frontDefrostButton = findViewById(R.id.frontDefrostButton);
        rearDefrostButton = findViewById(R.id.rearDefrostButton);

        fanSeekBar = findViewById(R.id.fanSeekBar);
    }

    private void setupButtons() {
        driverPlus.setOnClickListener(v -> {
            TempDriver += 0.5;
            updateUI();
        });

        driverMinus.setOnClickListener(v -> {
            TempDriver -= 0.5;
            updateUI();
        });

        passengerPlus.setOnClickListener(v -> {
            TempPassenger += 0.5;
            updateUI();
        });

        passengerMinus.setOnClickListener(v -> {
            TempPassenger -= 0.5;
            updateUI();
        });

        acButton.setOnClickListener(v -> {
            acOn = !acOn;
            updateUI();
        });

        autoButton.setOnClickListener(v -> {
            autoMode = !autoMode;
            updateUI();
        });

        recircButton.setOnClickListener(v -> {
            recircOn = !recircOn;
            updateUI();
        });

        frontDefrostButton.setOnClickListener(v -> {
            frontDefrost = !frontDefrost;
            updateUI();
        });

        rearDefrostButton.setOnClickListener(v -> {
            rearDefrost = !rearDefrost;
            updateUI();
        });

        fanSeekBar.setMax(5);
        fanSeekBar.setProgress(2);

        fanSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                fanText.setText("Fan Speed: " + progress + "/5");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void simulateCabinSensorData() {
        double change = (random.nextDouble() - 0.5);

        if (acOn && cabinT > TempDriver) {
            cabinT -= 0.4;
        } else if (!acOn) {
            cabinT += 0.2;
        } else {
            cabinT += change;
        }

        if (frontDefrost || rearDefrost) {
            humidity -= 2;
        } else {
            humidity += random.nextInt(5) - 2;
        }

        if (humidity < 30) humidity = 30;
        if (humidity > 90) humidity = 90;

        outsideTemp += random.nextInt(3) - 1;
        if (outsideTemp < -5) outsideTemp = -5;
        if (outsideTemp > 35) outsideTemp = 35;
    }

    private void updateUI() {
        limitTemperatureValues();

        driverTempText.setText(df.format(TempDriver) + "°C");
        passengerTempText.setText(df.format(TempPassenger) + "°C");
        cabinTempText.setText("Cabin: " + df.format(cabinT) + "°C");
        humidityText.setText("Humidity: " + humidity + "%");
        fanText.setText("Fan Speed: " + fanSeekBar.getProgress() + "/5");

        int weatherIndex = Math.abs(outsideTemp + humidity) % weatherModes.length;
        outsideWeatherText.setText(weatherModes[weatherIndex] + "  |  Outside " + outsideTemp + "°C");

        acButton.setText(acOn ? "AC ON" : "AC OFF");
        autoButton.setText(autoMode ? "AUTO ON" : "AUTO OFF");
        recircButton.setText(recircOn ? "RECIRC ON" : "FRESH AIR");
        frontDefrostButton.setText(frontDefrost ? "FRONT DEFROST ON" : "FRONT DEFROST");
        rearDefrostButton.setText(rearDefrost ? "REAR DEFROST ON" : "REAR DEFROST");

        setButtonStateColor(acButton, acOn);
        setButtonStateColor(autoButton, autoMode);
        setButtonStateColor(recircButton, recircOn);
        setButtonStateColor(frontDefrostButton, frontDefrost);
        setButtonStateColor(rearDefrostButton, rearDefrost);

        updateClimateStatus();
        updateModeText();
    }

    private void updateClimateStatus() {
        if (cabinT > 30) {
            statusText.setText("Status: Cabin Too Hot");
            statusText.setTextColor(Color.parseColor("#FF6B6B"));
            alertText.setText("⚠ Cooling recommended. Turn AC ON or increase fan speed.");
        } else if (cabinT < 16) {
            statusText.setText("Status: Cabin Too Cold");
            statusText.setTextColor(Color.parseColor("#74C0FC"));
            alertText.setText("⚠ Heating recommended. Increase cabin temperature.");
        } else if (humidity > 75) {
            statusText.setText("Status: High Humidity");
            statusText.setTextColor(Color.parseColor("#FFD43B"));
            alertText.setText("⚠ Fog risk detected. Use front defrost.");
        } else {
            statusText.setText("Status: Comfortable");
            statusText.setTextColor(Color.parseColor("#69DB7C"));
            alertText.setText("Cabin climate is stable and comfortable.");
        }
    }

    private void updateModeText() {
        String mode = "Mode: ";

        if (autoMode) {
            mode += "Automatic climate control";
        } else if (acOn) {
            mode += "Manual cooling";
        } else {
            mode += "Ventilation only";
        }

        if (recircOn) {
            mode += " • Recirculation";
        } else {
            mode += " • Fresh air";
        }

        modeText.setText(mode);
    }

    private void setButtonStateColor(Button button, boolean active) {
        if (active) {
            button.setBackgroundColor(Color.parseColor("#2F80ED"));
            button.setTextColor(Color.WHITE);
        } else {
            button.setBackgroundColor(Color.parseColor("#2D3446"));
            button.setTextColor(Color.parseColor("#DDE6F2"));
        }
    }

    private void limitTemperatureValues() {
        if (TempDriver < 16) TempDriver = 16;
        if (TempDriver > 32) TempDriver = 32;

        if (TempPassenger < 16) TempPassenger = 16;
        if (TempPassenger > 32) TempPassenger = 32;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(sensorSimulator);
    }
}